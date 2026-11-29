package com.epam.finaltask.controller;

import com.epam.finaltask.config.LanguageSwitcher;
import com.epam.finaltask.config.MessageResolver;
import com.epam.finaltask.dto.voucher.BookVoucherDto;
import com.epam.finaltask.dto.voucher.VoucherResponseDto;
import com.epam.finaltask.exception.ErrorMessages;
import com.epam.finaltask.service.VoucherService;
import org.junit.jupiter.api.BeforeEach;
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

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(
        controllers = VoucherWebController.class,
        excludeAutoConfiguration = OAuth2ClientWebSecurityAutoConfiguration.class,
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = OncePerRequestFilter.class
        )
)
@Import(LanguageSwitcher.class)
@AutoConfigureMockMvc(addFilters = false)
class VoucherWebControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private VoucherService voucherService;

    @MockitoBean
    private FormErrorFlash formErrorFlash;

    @MockitoBean
    private MessageResolver messages;

    @MockitoBean
    private ErrorMessages errorMessages;

    private UUID tourId;
    private UUID voucherId;
    private LocalDate validArrival;
    private LocalDate validEviction;

    @BeforeEach
    void setUp() {
        tourId = UUID.randomUUID();
        voucherId = UUID.randomUUID();
        validArrival = LocalDate.now().plusDays(5);
        validEviction = LocalDate.now().plusDays(10);
    }

    // ==================== POST /vouchers/book ====================

    @Test
    @DisplayName("POST /vouchers/book: binds form params, creates voucher and redirects to /my-vouchers")
    void bookTour_whenFormDataIsValid_createsVoucherAndRedirectsToMyVouchers() throws Exception {
        when(voucherService.createVoucher(any(BookVoucherDto.class))).thenReturn(new VoucherResponseDto());

        mockMvc.perform(post("/vouchers/book")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("tourId", tourId.toString())
                        .param("amountOfPeople", "2")
                        .param("arrivalDate", validArrival.toString())
                        .param("evictionDate", validEviction.toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/my-vouchers"));

        ArgumentCaptor<BookVoucherDto> dtoCaptor = ArgumentCaptor.forClass(BookVoucherDto.class);
        verify(voucherService).createVoucher(dtoCaptor.capture());

        BookVoucherDto boundDto = dtoCaptor.getValue();
        assertThat(boundDto.getTourId()).isEqualTo(tourId);
        assertThat(boundDto.getAmountOfPeople()).isEqualTo(2);
        assertThat(boundDto.getArrivalDate()).isEqualTo(validArrival);
        assertThat(boundDto.getEvictionDate()).isEqualTo(validEviction);
        verifyNoInteractions(formErrorFlash);
    }

    @Test
    @DisplayName("POST /vouchers/book: fails Bean Validation for min people and past arrival, delegates to FormErrorFlash")
    void bookTour_whenFieldConstraintsFail_delegatesErrorsToFormErrorFlashAndRedirectsToTour() throws Exception {
        LocalDate pastArrival = LocalDate.now().minusDays(1);

        mockMvc.perform(post("/vouchers/book")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("tourId", tourId.toString())
                        .param("amountOfPeople", "0")
                        .param("arrivalDate", pastArrival.toString())
                        .param("evictionDate", validEviction.toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/tours/" + tourId));

        ArgumentCaptor<BindingResult> bindingCaptor = ArgumentCaptor.captor();

        verify(formErrorFlash).add(
                any(RedirectAttributes.class),
                bindingCaptor.capture(),
                argThat(map -> tourId.toString().equals(map.get("tourId"))),
                eq("bookingForm")
        );

        BindingResult capturedBinding = bindingCaptor.getValue();
        assertThat(capturedBinding.hasFieldErrors("amountOfPeople")).isTrue();
        assertThat(capturedBinding.hasFieldErrors("arrivalDate")).isTrue();
        verifyNoInteractions(voucherService);
    }

    @Test
    @DisplayName("POST /vouchers/book: fails @AssertTrue datesValid when evictionDate is not after arrivalDate")
    void bookTour_whenEvictionBeforeArrival_failsDatesValidConstraintAndRedirectsToTour() throws Exception {
        LocalDate evictionBeforeArrival = validArrival.minusDays(1);

        mockMvc.perform(post("/vouchers/book")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("tourId", tourId.toString())
                        .param("amountOfPeople", "2")
                        .param("arrivalDate", validArrival.toString())
                        .param("evictionDate", evictionBeforeArrival.toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/tours/" + tourId));

        ArgumentCaptor<BindingResult> bindingCaptor = ArgumentCaptor.forClass(BindingResult.class);
        verify(formErrorFlash).add(
                any(RedirectAttributes.class),
                bindingCaptor.capture(),
                any(),
                eq("bookingForm")
        );

        assertThat(bindingCaptor.getValue().hasFieldErrors("datesValid")).isTrue();
        verifyNoInteractions(voucherService);
    }

    // ==================== PATCH /vouchers/{id}/pay ====================

    @Test
    @DisplayName("PATCH /vouchers/{id}/pay: pays voucher, sets successMessage flash attribute and redirects")
    void payForVoucher_whenValidRequest_paysVoucherSetsFlashAndRedirectsToMyVouchers() throws Exception {
        when(voucherService.payVoucher(voucherId)).thenReturn(new VoucherResponseDto());
        when(messages.get("flash.voucher.paid")).thenReturn("Путівку успішно оплачено");

        mockMvc.perform(patch("/vouchers/{id}/pay", voucherId))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/my-vouchers"))
                .andExpect(flash().attribute("successMessage", "Путівку успішно оплачено"));

        verify(voucherService).payVoucher(voucherId);
        verify(messages).get("flash.voucher.paid");
    }

    @Test
    @DisplayName("PATCH /vouchers/{id}/pay: returns 400 Bad Request when path variable is not a valid UUID")
    void payForVoucher_whenInvalidUuidPathVariable_returnsBadRequest() throws Exception {
        mockMvc.perform(patch("/vouchers/{id}/pay", "not-a-valid-uuid"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(voucherService);
        verify(messages).get("error.http.400.params");
        verify(errorMessages).forStatus(400);
    }

    @Test
    @DisplayName("GET /vouchers/{id}/pay: returns 405 Method Not Allowed for unsupported HTTP method")
    void payForVoucher_whenUnsupportedHttpMethod_returnsMethodNotAllowed() throws Exception {
        mockMvc.perform(get("/vouchers/{id}/pay", voucherId))
                .andExpect(status().isMethodNotAllowed());

        verifyNoInteractions(voucherService, messages);
    }
}