package com.epam.finaltask.dto.voucher;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookVoucherDto {
    @NotNull(message = "{validation.voucher.tour.required}")
    private UUID tourId;
    @NotNull(message = "{validation.voucher.people.required}")
    @Min(value = 1, message = "{validation.voucher.people.min}")
    private Integer amountOfPeople;
    @Future(message = "{validation.voucher.arrival.future}")
    @NotNull(message = "{validation.voucher.arrival.required}")
    private LocalDate arrivalDate;
    @NotNull(message = "{validation.voucher.eviction.required}")
    private LocalDate evictionDate;



    @AssertTrue(message = "{validation.voucher.dates.invalid}")
    public boolean isDatesValid(){
        if (arrivalDate == null || evictionDate == null) {
            return true;
        }
        return evictionDate.isAfter(arrivalDate);
    }

}
