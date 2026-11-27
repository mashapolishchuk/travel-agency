package com.epam.finaltask.dto.tour;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Future;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TourUpdateHotDto {
    private boolean hot;
    private BigDecimal hotDiscountPercentage;
    private LocalDate fixedStartDate;
    private LocalDate fixedEndDate;


    @AssertTrue(message = "{validation.tour.hot.invalid}")
    public boolean isHotDataValid(){
        if (!hot) return true;
        return fixedStartDate != null
                && fixedEndDate != null
                && hotDiscountPercentage != null
                && fixedStartDate.isAfter(LocalDate.now())
                && fixedEndDate.isAfter(fixedStartDate);
    }
}
