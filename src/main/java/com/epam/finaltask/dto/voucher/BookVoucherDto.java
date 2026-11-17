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
    @NotNull
    private UUID tourId;
    @NotNull
    @Min(1)
    private Integer amountOfPeople;
    @Future
    @NotNull
    private LocalDate arrivalDate;
    @NotNull
    private LocalDate evictionDate;



    @AssertTrue(message = "Дата виїзду повинна бути пізнішою за дату заїзду")
    public boolean isDatesValid(){
        if (arrivalDate == null || evictionDate == null) {
            return true;
        }
        return evictionDate.isAfter(arrivalDate);
    }

}
