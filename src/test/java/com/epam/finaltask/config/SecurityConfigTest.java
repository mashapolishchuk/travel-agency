package com.epam.finaltask.config;

import com.epam.finaltask.controller.AuthWebController;
import com.epam.finaltask.model.User;
import com.epam.finaltask.model.enums.UserRole;
import com.epam.finaltask.security.JwtService;
import com.epam.finaltask.service.AuthService;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.support.PropertySourcesPlaceholderConfigurer;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.web.SpringJUnitWebConfig;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringJUnitWebConfig(SecurityConfigTest.TestContext.class)
@TestPropertySource(properties = {
        "application.security.jwt.secret-key=404E635263336A586E3272357538782F413F4428472B4B6250645367566B5970",
        "application.security.jwt.expiration=86400000"
})
class SecurityConfigTest {

    @Configuration
    @EnableWebMvc
    @EnableWebSecurity
    @Import({SecurityConfig.class, JwtService.class, AuthWebController.class})
    static class TestContext {
        @Bean
        static PropertySourcesPlaceholderConfigurer placeholderConfigurer() {
            return new PropertySourcesPlaceholderConfigurer();
        }

        @Bean
        AuthService authService() {
            return Mockito.mock(AuthService.class);
        }

        @Bean
        UserDetailsService userDetailsService() {
            return Mockito.mock(UserDetailsService.class);
        }
    }

    @Autowired
    private WebApplicationContext context;
    @Autowired
    private JwtService jwtService;
    @Autowired
    private AuthService authService;
    @Autowired
    private UserDetailsService userDetailsService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test
    void anonymousIsRedirectedToLoginFromProtectedPage() throws Exception {
        mockMvc.perform(get("/profile"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void loginWithoutCsrfTokenIsForbidden() throws Exception {
        mockMvc.perform(post("/login").param("email", "a@b.c").param("password", "x"))
                .andExpect(status().isForbidden());
    }

    @Test
    void successfulLoginSetsHttpOnlyLaxCookie() throws Exception {
        when(authService.login(eq("a@b.c"), anyString())).thenReturn("token-value");

        mockMvc.perform(post("/login").with(csrf()).param("email", "a@b.c").param("password", "x"))
                .andExpect(redirectedUrl("/"))
                .andExpect(header().string("Set-Cookie", allOf(
                        containsString("access_token=token-value"),
                        containsString("HttpOnly"),
                        containsString("SameSite=Lax"),
                        containsString("Max-Age=86400"))));
    }

    @Test
    void logoutClearsCookie() throws Exception {
        mockMvc.perform(post("/logout").with(csrf()))
                .andExpect(redirectedUrl("/login?logout"))
                .andExpect(header().string("Set-Cookie", containsString("Max-Age=0")));
    }

    @Test
    void jwtCookieAuthenticatesUserAndRolesAreEnforced() throws Exception {
        User user = new User();
        user.setEmail("user@test.com");
        user.setPassword("pw");
        user.setRole(UserRole.USER);
        when(userDetailsService.loadUserByUsername("user@test.com")).thenReturn(user);
        Cookie cookie = new Cookie("access_token", jwtService.generateToken(user));

        // USER автентифікований, але /management/** йому заборонено
        mockMvc.perform(get("/management/users").cookie(cookie))
                .andExpect(status().isForbidden());

        // MANAGER проходить авторизацію; контролера /management у тестовому контексті немає, тож 404
        user.setRole(UserRole.MANAGER);
        mockMvc.perform(get("/management/users").cookie(cookie))
                .andExpect(status().isNotFound());
    }

    @Test
    void blockedUserTokenIsIgnored() throws Exception {
        User user = new User();
        user.setEmail("blocked@test.com");
        user.setRole(UserRole.MANAGER);
        user.setActive(false);
        when(userDetailsService.loadUserByUsername("blocked@test.com")).thenReturn(user);
        Cookie cookie = new Cookie("access_token", jwtService.generateToken(user));

        mockMvc.perform(get("/management/users").cookie(cookie))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }
}
