package com.epam.finaltask.dto.tour;

import com.epam.finaltask.model.enums.CountryType;
import com.epam.finaltask.model.enums.HotelMealPlan;
import com.epam.finaltask.model.enums.HotelRating;
import com.epam.finaltask.model.enums.TourType;
import com.epam.finaltask.model.enums.TransferType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class TourFilterDto {
    private CountryType country;
    private TourType tourType;
    private HotelMealPlan hotelMealPlan;
    private HotelRating hotelRating;
    private TransferType transferType;

    @DecimalMin(value = "0.01", message = "{validation.tour.maxPrice.min}")
    @Digits(integer = 8, fraction = 2, message = "{validation.tour.maxPrice.digits}")
    private BigDecimal maxPrice;
}
