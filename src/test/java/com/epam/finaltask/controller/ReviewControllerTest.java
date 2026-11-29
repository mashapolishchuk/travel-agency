package com.epam.finaltask.controller;

import com.epam.finaltask.config.LanguageSwitcher;
import com.epam.finaltask.config.MessageResolver;
import com.epam.finaltask.dto.review.ReviewRequestDto;
import com.epam.finaltask.exception.ErrorMessages;
import com.epam.finaltask.service.ReviewService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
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
import org.springframework.validation.BindingResult;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = ReviewController.class,
        excludeAutoConfiguration = OAuth2ClientWebSecurityAutoConfiguration.class,
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = OncePerRequestFilter.class
        )
)
@Import(LanguageSwitcher.class)
@AutoConfigureMockMvc(addFilters = false)
class ReviewControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ReviewService reviewService;

    @MockitoBean
    private FormErrorFlash formErrorFlash;

    @MockitoBean
    private MessageResolver messages;

    @MockitoBean
    private ErrorMessages errorMessages;

    @Test
    @DisplayName("POST /reviews: binds form data, creates review and redirects to the tour with flash")
    void leaveReview_whenFormDataIsValid_createsReviewAndRedirects() throws Exception {
        UUID tourId = UUID.randomUUID();
        when(messages.get("flash.review.added"))
                .thenReturn("Thank you! Your review has been added.");

        mockMvc.perform(post("/reviews")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("tourId", tourId.toString())
                        .param("amountOfStars", "5")
                        .param("text", "Amazing trip, highly recommend!"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/tours/" + tourId))
                .andExpect(flash().attribute("successMessage",
                        "Thank you! Your review has been added."));

        ArgumentCaptor<ReviewRequestDto> dtoCaptor = ArgumentCaptor.forClass(ReviewRequestDto.class);
        verify(reviewService).createReview(dtoCaptor.capture());
        ReviewRequestDto boundDto = dtoCaptor.getValue();
        assertThat(boundDto.getTourId()).isEqualTo(tourId);
        assertThat(boundDto.getAmountOfStars()).isEqualTo(5);
        assertThat(boundDto.getText()).isEqualTo("Amazing trip, highly recommend!");
        verifyNoInteractions(formErrorFlash);
    }

    @Test
    @DisplayName("POST /reviews: delegates field errors to FormErrorFlash and redirects to the tour")
    void leaveReview_whenValidationFails_delegatesToFormErrorFlash() throws Exception {
        UUID tourId = UUID.randomUUID();

        mockMvc.perform(post("/reviews")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("tourId", tourId.toString())
                        .param("amountOfStars", "6")
                        .param("text", ""))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/tours/" + tourId));

        ArgumentCaptor<BindingResult> bindingCaptor = ArgumentCaptor.forClass(BindingResult.class);
        verify(formErrorFlash).add(
                any(RedirectAttributes.class),
                bindingCaptor.capture(),
                anyMap(),
                eq("reviewForm")
        );
        assertThat(bindingCaptor.getValue().hasFieldErrors("amountOfStars")).isTrue();
        assertThat(bindingCaptor.getValue().hasFieldErrors("text")).isTrue();
        verifyNoInteractions(reviewService);
    }
}
