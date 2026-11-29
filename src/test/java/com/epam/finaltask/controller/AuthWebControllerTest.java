package com.epam.finaltask.controller;

import com.epam.finaltask.config.LanguageSwitcher;
import com.epam.finaltask.config.MessageResolver;
import com.epam.finaltask.dto.user.LoginRequestDto;
import com.epam.finaltask.dto.user.RegisterRequestDto;
import com.epam.finaltask.exception.business.EmailAlreadyExistsException;
import com.epam.finaltask.exception.ErrorMessages;
import com.epam.finaltask.security.CustomUserDetailsService;
import com.epam.finaltask.security.JwtService;
import com.epam.finaltask.security.SecurityUtil;
import com.epam.finaltask.service.impl.AuthServiceImpl;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.security.oauth2.client.autoconfigure.servlet.OAuth2ClientWebSecurityAutoConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.filter.OncePerRequestFilter;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(
        controllers = AuthWebController.class,
        excludeAutoConfiguration = OAuth2ClientWebSecurityAutoConfiguration.class,
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = OncePerRequestFilter.class
        )
)
@AutoConfigureMockMvc(addFilters = false)
@Import({MessageResolver.class, ErrorMessages.class, LanguageSwitcher.class})
class AuthWebControllerTest {

    private static final String USER_EMAIL = "maria@example.com";
    private static final String RAW_PASSWORD = "Password1!";
    private static final String JWT_TOKEN = "eyJhbGciOiJIUzI1NiJ9.mocked.jwt";
    private static final long EXPIRATION_MS = 3_600_000L;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthServiceImpl authService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService userDetailsService;

    private MockedStatic<SecurityUtil> securityUtilMock;

    @BeforeEach
    void setUp() {
        securityUtilMock = mockStatic(SecurityUtil.class);
    }

    @AfterEach
    void tearDown() {
        securityUtilMock.close();
    }


    @Test
    @DisplayName("GET /login: returns 200 OK, login view and empty loginForm model attribute")
    void showLoginPage_returnsLoginViewWithEmptyForm() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/login"))
                .andExpect(model().attributeExists("loginForm"))
                .andExpect(model().attribute("loginForm", new LoginRequestDto()));

        verifyNoInteractions(authService, jwtService);
    }


    @Test
    @DisplayName("POST /login: returns login view with field errors when validation contract fails")
    void login_whenInvalidFormParams_returnsLoginViewWithFieldErrors() throws Exception {
        mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("email", "invalid-email-format")
                        .param("password", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/login"))
                .andExpect(model().attributeHasFieldErrors("loginForm", "email", "password"));

        verifyNoInteractions(authService, jwtService);
        securityUtilMock.verifyNoInteractions();
    }

    @Test
    @DisplayName("POST /login: authenticates user, sets access token cookie and redirects to /")
    void login_whenCredentialsAreValid_setsCookieAndRedirectsToHome() throws Exception {
        when(authService.login(USER_EMAIL, RAW_PASSWORD)).thenReturn(JWT_TOKEN);
        when(jwtService.getExpirationMs()).thenReturn(EXPIRATION_MS);

        mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("email", USER_EMAIL)
                        .param("password", RAW_PASSWORD))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        securityUtilMock.verify(() ->
                SecurityUtil.addAccessTokenCookie(
                        any(HttpServletResponse.class),
                        eq(JWT_TOKEN),
                        eq(Duration.ofMillis(EXPIRATION_MS))
                ));
    }

    @Test
    @DisplayName("POST /login: redirects to /login?blocked when DisabledException is thrown")
    void login_whenAccountDisabled_redirectsToLoginBlocked() throws Exception {
        when(authService.login(USER_EMAIL, RAW_PASSWORD))
                .thenThrow(new DisabledException("Account is disabled"));

        mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("email", USER_EMAIL)
                        .param("password", RAW_PASSWORD))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?blocked"));

        verifyNoInteractions(jwtService);
        securityUtilMock.verifyNoInteractions();
    }

    @Test
    @DisplayName("POST /login: redirects to /login?error when AuthenticationException is thrown")
    void login_whenBadCredentials_redirectsToLoginError() throws Exception {
        when(authService.login(USER_EMAIL, RAW_PASSWORD))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("email", USER_EMAIL)
                        .param("password", RAW_PASSWORD))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error"));

        verifyNoInteractions(jwtService);
        securityUtilMock.verifyNoInteractions();
    }


    @Test
    @DisplayName("POST /logout: clears access token cookie and redirects to /login?logout")
    void logout_clearsCookieAndRedirectsToLoginLogout() throws Exception {
        mockMvc.perform(post("/logout"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout"));

        securityUtilMock.verify(() ->
                SecurityUtil.addAccessTokenCookie(
                        any(HttpServletResponse.class),
                        eq(""),
                        eq(Duration.ZERO)
                ));
        verifyNoInteractions(authService, jwtService);
    }


    @Test
    @DisplayName("GET /register: returns 200 OK, register view and empty user model attribute")
    void showRegisterPage_returnsRegisterViewWithEmptyUserDto() throws Exception {
        mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/register"))
                .andExpect(model().attributeExists("user"))
                .andExpect(model().attribute("user", new RegisterRequestDto()));

        verifyNoInteractions(authService);
    }


    @Test
    @DisplayName("POST /register: returns register view with field errors when Bean Validation fails")
    void registerNewUser_whenValidationContractFails_returnsRegisterViewWithFieldErrors() throws Exception {
        mockMvc.perform(post("/register")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("firstName", "Ma")
                        .param("lastName", "Polishchuk")
                        .param("email", "not-an-email")
                        .param("password", "weak")
                        .param("confirmPassword", "different")
                        .param("phoneNumber", "0501234567"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/register"))
                .andExpect(model().attributeHasFieldErrors(
                        "user", "firstName", "email", "password", "phoneNumber", "passwordsMatch"
                ));

        verifyNoInteractions(authService);
    }

    @Test
    @DisplayName("POST /register: binds form data, registers user and redirects to /login?registered=true")
    void registerNewUser_whenFormDataIsValid_registersUserAndRedirectsToLogin() throws Exception {
        mockMvc.perform(post("/register")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("firstName", "Maria")
                        .param("lastName", "Polishchuk")
                        .param("email", USER_EMAIL)
                        .param("password", RAW_PASSWORD)
                        .param("confirmPassword", RAW_PASSWORD)
                        .param("phoneNumber", "+380501234567"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?registered=true"));

        ArgumentCaptor<RegisterRequestDto> dtoCaptor = ArgumentCaptor.forClass(RegisterRequestDto.class);
        verify(authService).register(dtoCaptor.capture());

        RegisterRequestDto boundDto = dtoCaptor.getValue();
        assertThat(boundDto.getFirstName()).isEqualTo("Maria");
        assertThat(boundDto.getLastName()).isEqualTo("Polishchuk");
        assertThat(boundDto.getEmail()).isEqualTo(USER_EMAIL);
        assertThat(boundDto.getPhoneNumber()).isEqualTo("+380501234567");
    }

    @Test
    @DisplayName("POST /register: rejects email field with business error code when EmailAlreadyExistsException is thrown")
    void registerNewUser_whenEmailAlreadyExists_returnsRegisterViewWithEmailFieldError() throws Exception {
        doThrow(new EmailAlreadyExistsException("error.business.email.exists"))
                .when(authService).register(any(RegisterRequestDto.class));

        mockMvc.perform(post("/register")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("firstName", "Maria")
                        .param("lastName", "Polishchuk")
                        .param("email", USER_EMAIL)
                        .param("password", RAW_PASSWORD)
                        .param("confirmPassword", RAW_PASSWORD)
                        .param("phoneNumber", "+380501234567"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/register"))
                .andExpect(model().attributeHasFieldErrorCode("user", "email", "error.business.email.exists"));
    }
}