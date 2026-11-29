package com.epam.finaltask.service;


import com.epam.finaltask.dto.user.UserProfileDto;
import com.epam.finaltask.dto.user.UserResponseDto;
import com.epam.finaltask.exception.business.InvalidAmountException;
import com.epam.finaltask.exception.business.UserNotFoundException;
import com.epam.finaltask.exception.business.UserStatusChangeNotAllowedException;
import com.epam.finaltask.mapper.UserMapper;
import com.epam.finaltask.model.User;
import com.epam.finaltask.model.enums.UserRole;
import com.epam.finaltask.repository.UserRepository;
import com.epam.finaltask.security.SecurityUtil;
import com.epam.finaltask.service.impl.UserServiceImpl;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    private static final String USER_EMAIL = "user@example.com";
    private static final String ADMIN_EMAIL = "admin@example.com";

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserServiceImpl userService;

    private MockedStatic<SecurityUtil> securityUtilMock;
    private User testUser;
    private UUID testUserId;

    @BeforeEach
    void setUp() {
        securityUtilMock = mockStatic(SecurityUtil.class);

        testUserId = UUID.randomUUID();
        testUser = new User();
        testUser.setId(testUserId);
        testUser.setFirstName("Olena");
        testUser.setLastName("Kovalenko");
        testUser.setEmail(USER_EMAIL);
        testUser.setPassword("encodedPassword");
        testUser.setRole(UserRole.USER);
        testUser.setActive(true);
        testUser.setPhoneNumber("+380501234567");
        testUser.setBalance(new BigDecimal("100.00"));
    }

    @AfterEach
    void tearDown() {
        securityUtilMock.close();
    }

    // ==================== getUserByEmail ====================

    @Test
    @DisplayName("getUserByEmail: returns user when authenticated email exists")
    void getUserByEmail_whenUserExists_returnsUser() {
        securityUtilMock.when(SecurityUtil::getCurrentUserEmail).thenReturn(USER_EMAIL);
        when(userRepository.findByEmail(USER_EMAIL)).thenReturn(Optional.of(testUser));

        User result = userService.getCurrentUser();

        assertThat(result).isSameAs(testUser);
        assertThat(result.getEmail()).isEqualTo(USER_EMAIL);
        verify(userRepository).findByEmail(USER_EMAIL);
    }

    @Test
    @DisplayName("getUserByEmail: throws UserNotFoundException when user does not exist")
    void getUserByEmail_whenUserNotFound_throwsUserNotFoundException() {
        securityUtilMock.when(SecurityUtil::getCurrentUserEmail).thenReturn(USER_EMAIL);
        when(userRepository.findByEmail(USER_EMAIL)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getCurrentUser())
                .isInstanceOf(UserNotFoundException.class)
                .hasMessage("error.business.user.notFound");
    }

    // ==================== getUserProfileByEmail ====================

    @Test
    @DisplayName("getUserProfileByEmail: returns mapped profile DTO when user exists")
    void getUserProfileByEmail_whenUserExists_returnsUserProfileDto() {
        UserProfileDto expectedDto = UserProfileDto.builder()
                .id(testUserId)
                .firstName("Olena")
                .lastName("Kovalenko")
                .email(USER_EMAIL)
                .phoneNumber("+380501234567")
                .role(UserRole.USER)
                .active(true)
                .balance(new BigDecimal("100.00"))
                .createdAt(LocalDateTime.now())
                .build();

        securityUtilMock.when(SecurityUtil::getCurrentUserEmail).thenReturn(USER_EMAIL);
        when(userRepository.findByEmail(USER_EMAIL)).thenReturn(Optional.of(testUser));
        when(userMapper.toProfileDto(testUser)).thenReturn(expectedDto);

        UserProfileDto result = userService.getCurrentUserProfile();

        assertThat(result).isEqualTo(expectedDto);
        verify(userMapper).toProfileDto(testUser);
    }

    @Test
    @DisplayName("getUserProfileByEmail: throws UserNotFoundException and skips mapping when user missing")
    void getUserProfileByEmail_whenUserNotFound_throwsUserNotFoundException() {
        securityUtilMock.when(SecurityUtil::getCurrentUserEmail).thenReturn(USER_EMAIL);
        when(userRepository.findByEmail(USER_EMAIL)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getCurrentUserProfile())
                .isInstanceOf(UserNotFoundException.class)
                .hasMessage("error.business.user.notFound");

        verify(userMapper, never()).toProfileDto(any());
    }

    // ==================== topUpBalance ====================

    @Test
    @DisplayName("topUpBalance: adds positive amount to balance and returns updated total")
    void topUpBalance_whenAmountIsPositive_updatesAndReturnsNewBalance() {
        securityUtilMock.when(SecurityUtil::getCurrentUserEmail).thenReturn(USER_EMAIL);
        when(userRepository.findByEmail(USER_EMAIL)).thenReturn(Optional.of(testUser));

        BigDecimal newBalance = userService.topUpBalance(new BigDecimal("50.50"));

        assertThat(newBalance).isEqualByComparingTo("150.50");
        assertThat(testUser.getBalance()).isEqualByComparingTo("150.50");
    }

    @Test
    @DisplayName("topUpBalance: throws InvalidAmountException when amount is zero or negative")
    void topUpBalance_whenAmountIsZeroOrNegative_throwsInvalidAmountException() {
        securityUtilMock.when(SecurityUtil::getCurrentUserEmail).thenReturn(USER_EMAIL);
        when(userRepository.findByEmail(USER_EMAIL)).thenReturn(Optional.of(testUser));

        assertThatThrownBy(() -> userService.topUpBalance(BigDecimal.ZERO))
                .isInstanceOf(InvalidAmountException.class)
                .hasMessage("error.business.user.invalidAmount");

        assertThatThrownBy(() -> userService.topUpBalance(new BigDecimal("-10.00")))
                .isInstanceOf(InvalidAmountException.class)
                .hasMessage("error.business.user.invalidAmount");

        assertThat(testUser.getBalance()).isEqualByComparingTo("100.00");
    }

    @Test
    @DisplayName("topUpBalance: throws UserNotFoundException when authenticated user not found")
    void topUpBalance_whenUserNotFound_throwsUserNotFoundException() {
        securityUtilMock.when(SecurityUtil::getCurrentUserEmail).thenReturn(USER_EMAIL);
        when(userRepository.findByEmail(USER_EMAIL)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.topUpBalance(new BigDecimal("25.00")))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessage("error.business.user.notFound");
    }

    // ==================== isBlocked ====================

    @Test
    @DisplayName("isBlocked: returns false when user is active")
    void isBlocked_whenUserIsActive_returnsFalse() {
        testUser.setActive(true);
        when(userRepository.findByEmail(USER_EMAIL)).thenReturn(Optional.of(testUser));

        Boolean blocked = userService.isBlocked(USER_EMAIL);

        assertThat(blocked).isFalse();
    }

    @Test
    @DisplayName("isBlocked: returns true when user is inactive")
    void isBlocked_whenUserIsInactive_returnsTrue() {
        testUser.setActive(false);
        when(userRepository.findByEmail(USER_EMAIL)).thenReturn(Optional.of(testUser));

        Boolean blocked = userService.isBlocked(USER_EMAIL);

        assertThat(blocked).isTrue();
    }

    @Test
    @DisplayName("isBlocked: throws UserNotFoundException when email does not exist")
    void isBlocked_whenUserNotFound_throwsUserNotFoundException() {
        when(userRepository.findByEmail(USER_EMAIL)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.isBlocked(USER_EMAIL))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessage("error.business.user.notFound");
    }

    // ==================== findUsersBySearchAndRole ====================

    @Test
    @DisplayName("findUsersBySearchAndRole: remaps 'active' sort property to 'isActive' and maps page")
    void findUsersBySearchAndRole_whenSortedByActive_remapsSortToIsActive() {
        Pageable inputPageable = PageRequest.of(0, 10, Sort.by(Sort.Direction.ASC, "active"));
        Page<User> userPage = new PageImpl<>(List.of(testUser));
        UserResponseDto responseDto = UserResponseDto.builder()
                .id(testUserId)
                .email(USER_EMAIL)
                .role(UserRole.USER)
                .active(true)
                .build();

        when(userRepository.findAll(ArgumentMatchers.<Specification<User>>any(), any(Pageable.class)))
                .thenReturn(userPage);
        when(userMapper.toResponseDto(testUser)).thenReturn(responseDto);

        Page<UserResponseDto> result = userService.findUsersBySearchAndRole("Olena", UserRole.USER, inputPageable);

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(userRepository).findAll(ArgumentMatchers.<Specification<User>>any(), pageableCaptor.capture());

        Pageable usedPageable = pageableCaptor.getValue();
        assertThat(usedPageable.getSort().getOrderFor("isActive")).isNotNull();
        assertThat(usedPageable.getSort().getOrderFor("isActive").getDirection()).isEqualTo(Sort.Direction.ASC);
        assertThat(usedPageable.getSort().getOrderFor("active")).isNull();
        assertThat(result.getContent()).containsExactly(responseDto);
    }

    @Test
    @DisplayName("findUsersBySearchAndRole: falls back to DESC createdAt sort for unsupported fields")
    void findUsersBySearchAndRole_whenSortFieldUnsupported_defaultsToCreatedAtDesc() {
        Pageable inputPageable = PageRequest.of(1, 5, Sort.by(Sort.Direction.ASC, "firstName"));
        when(userRepository.findAll(ArgumentMatchers.<Specification<User>>any(), any(Pageable.class)))
                .thenReturn(Page.empty());

        Page<UserResponseDto> result = userService.findUsersBySearchAndRole(null, null, inputPageable);

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(userRepository).findAll(ArgumentMatchers.<Specification<User>>any(), pageableCaptor.capture());

        Pageable usedPageable = pageableCaptor.getValue();
        assertThat(usedPageable.getPageNumber()).isEqualTo(1);
        assertThat(usedPageable.getPageSize()).isEqualTo(5);
        assertThat(usedPageable.getSort().getOrderFor("createdAt")).isNotNull();
        assertThat(usedPageable.getSort().getOrderFor("createdAt").getDirection()).isEqualTo(Sort.Direction.DESC);
        assertThat(result).isEmpty();
        verify(userMapper, never()).toResponseDto(any());
    }

    // ==================== changeUserStatus ====================

    @Test
    @DisplayName("changeUserStatus: updates active flag and returns mapped DTO for valid target user")
    void changeUserStatus_whenValidTargetUser_updatesStatusAndReturnsDto() {
        UserResponseDto expectedDto = UserResponseDto.builder()
                .id(testUserId)
                .email(USER_EMAIL)
                .role(UserRole.USER)
                .active(false)
                .build();

        securityUtilMock.when(SecurityUtil::getCurrentUserEmail).thenReturn(ADMIN_EMAIL);
        when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));
        when(userMapper.toResponseDto(testUser)).thenReturn(expectedDto);

        UserResponseDto result = userService.changeUserStatus(testUserId, false);

        assertThat(testUser.isActive()).isFalse();
        assertThat(result).isEqualTo(expectedDto);
        verify(userMapper).toResponseDto(testUser);
    }

    @Test
    @DisplayName("changeUserStatus: throws UserStatusChangeNotAllowedException when admin tries to block self")
    void changeUserStatus_whenTargetingSelf_throwsUserStatusChangeNotAllowedException() {
        securityUtilMock.when(SecurityUtil::getCurrentUserEmail).thenReturn(USER_EMAIL);
        when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));

        assertThatThrownBy(() -> userService.changeUserStatus(testUserId, false))
                .isInstanceOf(UserStatusChangeNotAllowedException.class)
                .hasMessage("error.business.user.cannotBlockSelf");

        assertThat(testUser.isActive()).isTrue();
        verify(userMapper, never()).toResponseDto(any());
    }

    @Test
    @DisplayName("changeUserStatus: throws UserStatusChangeNotAllowedException when target user is ADMIN")
    void changeUserStatus_whenTargetIsAdmin_throwsUserStatusChangeNotAllowedException() {
        testUser.setRole(UserRole.ADMIN);
        securityUtilMock.when(SecurityUtil::getCurrentUserEmail).thenReturn(ADMIN_EMAIL);
        when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));

        assertThatThrownBy(() -> userService.changeUserStatus(testUserId, false))
                .isInstanceOf(UserStatusChangeNotAllowedException.class)
                .hasMessage("error.business.user.cannotBlockAdmin");

        assertThat(testUser.isActive()).isTrue();
        verify(userMapper, never()).toResponseDto(any());
    }

    @Test
    @DisplayName("changeUserStatus: throws UserNotFoundException when target user ID does not exist")
    void changeUserStatus_whenUserNotFound_throwsUserNotFoundException() {
        securityUtilMock.when(SecurityUtil::getCurrentUserEmail).thenReturn(ADMIN_EMAIL);
        when(userRepository.findById(testUserId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.changeUserStatus(testUserId, false))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessage("error.business.user.notFound");
    }
}
