package com.epam.finaltask.controller;

import com.epam.finaltask.config.LanguageSwitcher;
import com.epam.finaltask.config.MessageResolver;
import com.epam.finaltask.dto.voucher.VoucherResponseDto;
import com.epam.finaltask.exception.ErrorMessages;
import com.epam.finaltask.model.enums.VoucherStatus;
import com.epam.finaltask.service.UserService;
import com.epam.finaltask.service.VoucherService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.security.oauth2.client.autoconfigure.servlet.OAuth2ClientWebSecurityAutoConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.filter.OncePerRequestFilter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(
        controllers = UserWebController.class,
        excludeAutoConfiguration = OAuth2ClientWebSecurityAutoConfiguration.class,
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = OncePerRequestFilter.class
        )
)
@Import(LanguageSwitcher.class)
@AutoConfigureMockMvc(addFilters = false)
class UserWebControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private VoucherService voucherService;

    @MockitoBean
    private MessageResolver messages;

    @MockitoBean
    private ErrorMessages errorMessages;

    @Test
    @DisplayName("GET /my-vouchers: returns my-vouchers view with the current user's vouchers")
    void showMyVouchersPage_returnsViewWithVouchers() throws Exception {
        VoucherResponseDto voucher = VoucherResponseDto.builder()
                .id(UUID.randomUUID())
                .tourId(UUID.randomUUID())
                .createdAt(LocalDateTime.now())
                .tourTitle("Carpathian Escape")
                .tourImageUrl("carpathians.jpg")
                .status(VoucherStatus.PENDING)
                .amountOfPeople(2)
                .finalPrice(new BigDecimal("240.00"))
                .arrivalDate(LocalDate.now().plusDays(1))
                .evictionDate(LocalDate.now().plusDays(5))
                .build();
        List<VoucherResponseDto> vouchers = List.of(voucher);
        when(voucherService.getUserVouchers()).thenReturn(vouchers);

        mockMvc.perform(get("/my-vouchers"))
                .andExpect(status().isOk())
                .andExpect(view().name("vouchers/my-vouchers"))
                .andExpect(model().attribute("vouchers", vouchers));

        verify(voucherService).getUserVouchers();
        verifyNoInteractions(userService);
    }

    @Test
    @DisplayName("GET /my-vouchers: returns empty view when the user has no vouchers")
    void showMyVouchersPage_whenNoVouchers_returnsEmptyView() throws Exception {
        when(voucherService.getUserVouchers()).thenReturn(List.of());

        mockMvc.perform(get("/my-vouchers"))
                .andExpect(status().isOk())
                .andExpect(view().name("vouchers/my-vouchers"))
                .andExpect(model().attribute("vouchers", List.of()));

        verify(voucherService).getUserVouchers();
    }
}
