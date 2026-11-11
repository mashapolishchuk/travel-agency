package com.epam.finaltask.dto;

import com.epam.finaltask.model.enums.CountryType;
import com.epam.finaltask.model.enums.HotelMealPlan;
import com.epam.finaltask.model.enums.HotelRating;
import com.epam.finaltask.model.enums.TourType;
import com.epam.finaltask.model.enums.TransferType;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class TourFilterDto {
    private CountryType country;
    private TourType tourType;
    private HotelMealPlan hotelMealPlan;
    private HotelRating hotelRating;
    private TransferType transferType;
    private BigDecimal maxPrice;
    private String sort = "pricePerNight,asc"; // дефолтне сортування
}
