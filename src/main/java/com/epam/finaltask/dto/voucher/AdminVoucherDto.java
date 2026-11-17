package com.epam.finaltask.dto.voucher;

import com.epam.finaltask.model.enums.VoucherStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminVoucherDto {
    private UUID id;
    private LocalDateTime createdAt;

    private String userFullName;
    private String userEmail;

    private UUID tourId;
    private String tourTitle;

    private LocalDate arrivalDate;
    private LocalDate evictionDate;
    private Integer amountOfPeople;
    private BigDecimal finalPrice;
    private VoucherStatus status;
}
