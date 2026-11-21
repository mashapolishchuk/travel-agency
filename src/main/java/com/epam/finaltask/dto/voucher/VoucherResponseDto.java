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
public class VoucherResponseDto {
    private UUID id;
    private UUID tourId;
    private LocalDateTime createdAt;
    private String tourTitle;
    private String tourImageUrl;
    private VoucherStatus status;
    private Integer amountOfPeople;
    private BigDecimal finalPrice;
    private LocalDate arrivalDate;
    private LocalDate evictionDate;
}