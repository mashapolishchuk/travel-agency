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
    @NotNull(message = "{voucher.tour.required}")
    private UUID tourId;
    @NotNull(message = "{voucher.people.required}")
    @Min(value = 1, message = "{voucher.people.min}")
    private Integer amountOfPeople;
    @Future(message = "{voucher.arrival.future}")
    @NotNull(message = "{voucher.arrival.required}")
    private LocalDate arrivalDate;
    @NotNull(message = "{voucher.eviction.required}")
    private LocalDate evictionDate;



    @AssertTrue(message = "{voucher.dates.invalid}")
    public boolean isDatesValid(){
        if (arrivalDate == null || evictionDate == null) {
            return true;
        }
        return evictionDate.isAfter(arrivalDate);
    }

}
