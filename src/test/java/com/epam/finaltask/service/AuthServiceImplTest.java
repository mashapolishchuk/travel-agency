package com.epam.finaltask.service;

import com.epam.finaltask.dto.user.RegisterRequestDto;
import com.epam.finaltask.exception.business.EmailAlreadyExistsException;
import com.epam.finaltask.mapper.UserMapper;
import com.epam.finaltask.model.User;
import com.epam.finaltask.model.enums.UserRole;
import com.epam.finaltask.repository.UserRepository;
import com.epam.finaltask.security.JwtService;
import com.epam.finaltask.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    private static final String USER_EMAIL = "maria@example.com";
    private static final String RAW_PASSWORD = "Password1!";
    private static final String ENCODED_PASSWORD = "$2a$10$encodedPasswordHash";

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthServiceImpl authService;

    private RegisterRequestDto registerDto;
    private User testUser;

    @BeforeEach
    void setUp() {
        registerDto = RegisterRequestDto.builder()
                .firstName("Maria")
                .lastName("Polishchuk")
                .email(USER_EMAIL)
                .password(RAW_PASSWORD)
                .confirmPassword(RAW_PASSWORD)
                .phoneNumber("+380501234567")
                .build();

        testUser = new User();
        testUser.setId(UUID.randomUUID());
        testUser.setFirstName("Maria");
        testUser.setLastName("Polishchuk");
        testUser.setEmail(USER_EMAIL);
        testUser.setPassword(ENCODED_PASSWORD);
        testUser.setRole(UserRole.USER);
        testUser.setActive(true);
        testUser.setBalance(BigDecimal.ZERO);
    }


    @Test
    @DisplayName("register: encodes password, sets default role/balance/active flags and saves user")
    void register_whenEmailIsAvailable_encodesPasswordSetsDefaultsAndSavesUser() {
        User mappedUser = new User();
        mappedUser.setFirstName("Maria");
        mappedUser.setLastName("Polishchuk");
        mappedUser.setEmail(USER_EMAIL);

        when(userRepository.existsByEmail(USER_EMAIL)).thenReturn(false);
        when(userMapper.toEntity(registerDto)).thenReturn(mappedUser);
        when(passwordEncoder.encode(RAW_PASSWORD)).thenReturn(ENCODED_PASSWORD);
        when(userRepository.save(mappedUser)).thenReturn(testUser);

        authService.register(registerDto);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());

        User savedCandidate = userCaptor.getValue();
        assertThat(savedCandidate.getPassword()).isEqualTo(ENCODED_PASSWORD);
        assertThat(savedCandidate.isActive()).isTrue();
        assertThat(savedCandidate.getBalance()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(savedCandidate.getRole()).isEqualTo(UserRole.USER);
    }

    @Test
    @DisplayName("register: overrides any non-default role, balance or active state returned by mapper")
    void register_whenMapperReturnsPrepopulatedUser_enforcesSecurityDefaults() {
        User prepopulatedUser = new User();
        prepopulatedUser.setEmail(USER_EMAIL);
        prepopulatedUser.setRole(UserRole.ADMIN);
        prepopulatedUser.setBalance(new BigDecimal("999.99"));
        prepopulatedUser.setActive(false);

        when(userRepository.existsByEmail(USER_EMAIL)).thenReturn(false);
        when(userMapper.toEntity(registerDto)).thenReturn(prepopulatedUser);
        when(passwordEncoder.encode(RAW_PASSWORD)).thenReturn(ENCODED_PASSWORD);
        when(userRepository.save(prepopulatedUser)).thenReturn(testUser);

        authService.register(registerDto);

        assertThat(prepopulatedUser.getRole()).isEqualTo(UserRole.USER);
        assertThat(prepopulatedUser.getBalance()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(prepopulatedUser.isActive()).isTrue();
        verify(userRepository).save(prepopulatedUser);
    }

    @Test
    @DisplayName("register: throws EmailAlreadyExistsException when email is already registered")
    void register_whenEmailAlreadyExists_throwsEmailAlreadyExistsException() {
        when(userRepository.existsByEmail(USER_EMAIL)).thenReturn(true);

        assertThatThrownBy(() -> authService.register(registerDto))
                .isInstanceOf(EmailAlreadyExistsException.class)
                .hasMessage("error.business.email.exists");

        verify(userRepository, never()).save(any());
        verifyNoInteractions(userMapper, passwordEncoder);
    }


    @Test
    @DisplayName("login: authenticates credentials via AuthenticationManager and returns generated JWT")
    void login_whenCredentialsAreValid_authenticatesAndReturnsJwtToken() {
        String expectedToken = "eyJhbGciOiJIUzI1NiJ9.mocked.token";
        Authentication authentication = mock(Authentication.class);

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(testUser);
        when(jwtService.generateToken(testUser)).thenReturn(expectedToken);

        String actualToken = authService.login(USER_EMAIL, RAW_PASSWORD);

        assertThat(actualToken).isEqualTo(expectedToken);

        ArgumentCaptor<UsernamePasswordAuthenticationToken> authTokenCaptor =
                ArgumentCaptor.forClass(UsernamePasswordAuthenticationToken.class);
        verify(authenticationManager).authenticate(authTokenCaptor.capture());

        UsernamePasswordAuthenticationToken passedToken = authTokenCaptor.getValue();
        assertThat(passedToken.getPrincipal()).isEqualTo(USER_EMAIL);
        assertThat(passedToken.getCredentials()).isEqualTo(RAW_PASSWORD);
        verify(jwtService).generateToken(testUser);
    }

    @Test
    @DisplayName("login: propagates BadCredentialsException and skips JWT generation on invalid password")
    void login_whenCredentialsAreInvalid_throwsBadCredentialsException() {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        assertThatThrownBy(() -> authService.login(USER_EMAIL, "WrongPassword!"))
                .isInstanceOf(BadCredentialsException.class);

        verifyNoInteractions(jwtService);
    }

    @Test
    @DisplayName("login: propagates DisabledException and skips JWT generation when account is blocked")
    void login_whenUserAccountIsDisabled_throwsDisabledException() {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new DisabledException("User is disabled"));

        assertThatThrownBy(() -> authService.login(USER_EMAIL, RAW_PASSWORD))
                .isInstanceOf(DisabledException.class);

        verifyNoInteractions(jwtService);
    }
}