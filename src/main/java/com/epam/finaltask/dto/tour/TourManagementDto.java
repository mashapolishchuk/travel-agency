package com.epam.finaltask.dto.tour;

import com.epam.finaltask.model.enums.CountryType;
import com.epam.finaltask.model.enums.HotelMealPlan;
import com.epam.finaltask.model.enums.HotelRating;
import com.epam.finaltask.model.enums.TourType;
import com.epam.finaltask.model.enums.TransferType;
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
public class TourManagementDto {
    private UUID id;
    private String title;
    private String description;
    private BigDecimal pricePerNight;
    private Integer defaultDurationDays;
    private Integer maxAmountOfPeople;
    private boolean isAvailable;

    private CountryType country;
    private TourType typeOfTour;
    private TransferType typeOfTransfer;
    private HotelMealPlan typeOfMealPlan;
    private HotelRating hotelRating;

    private String photoName;
    private boolean hot;
    private BigDecimal hotDiscountPercentage;
    private LocalDate fixedStartDate;
    private LocalDate fixedEndDate;

    private boolean hasVouchers;
    private LocalDateTime createdAt;

}
