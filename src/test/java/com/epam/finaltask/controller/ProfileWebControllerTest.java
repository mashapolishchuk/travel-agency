package com.epam.finaltask.controller;

import com.epam.finaltask.config.LanguageSwitcher;
import com.epam.finaltask.config.MessageResolver;
import com.epam.finaltask.dto.user.UserProfileDto;
import com.epam.finaltask.exception.ErrorMessages;
import com.epam.finaltask.model.enums.UserRole;
import com.epam.finaltask.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.security.oauth2.client.autoconfigure.servlet.OAuth2ClientWebSecurityAutoConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.filter.OncePerRequestFilter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(
        controllers = ProfileWebController.class,
        excludeAutoConfiguration = OAuth2ClientWebSecurityAutoConfiguration.class,
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = OncePerRequestFilter.class
        )
)
@Import(LanguageSwitcher.class)
@AutoConfigureMockMvc(addFilters = false)
class ProfileWebControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private MessageResolver messages;

    @MockitoBean
    private ErrorMessages errorMessages;

    private UserProfileDto profile;

    @BeforeEach
    void setUp() {
        profile = UserProfileDto.builder()
                .id(UUID.randomUUID())
                .firstName("Maria")
                .lastName("Polishchuk")
                .email("maria@example.com")
                .phoneNumber("+380501234567")
                .role(UserRole.USER)
                .active(true)
                .balance(new BigDecimal("1000.00"))
                .createdAt(LocalDateTime.now())
                .build();
        when(userService.getCurrentUserProfile()).thenReturn(profile);
    }

    @Test
    @DisplayName("GET /profile: returns profile view with the current user populated")
    void getProfilePage_returnsProfileViewWithCurrentUser() throws Exception {
        mockMvc.perform(get("/profile"))
                .andExpect(status().isOk())
                .andExpect(view().name("user/profile"))
                .andExpect(model().attribute("user", profile));

        verify(userService).getCurrentUserProfile();
    }

    @Test
    @DisplayName("POST /profile/top-up: tops up balance and redirects with localized flash")
    void topUpBalance_topsUpAndRedirectsWithFlash() throws Exception {
        when(messages.get(eq("flash.balance.toppedUp"), anyString()))
                .thenReturn("Balance topped up by 500.00");

        mockMvc.perform(post("/profile/top-up")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("amount", "500.00"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile"))
                .andExpect(flash().attribute("successMessage", "Balance topped up by 500.00"));

        verify(userService).topUpBalance(new BigDecimal("500.00"));
        verify(messages).get(eq("flash.balance.toppedUp"), anyString());
    }
}
