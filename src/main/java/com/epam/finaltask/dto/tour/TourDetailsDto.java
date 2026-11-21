package com.epam.finaltask.dto.tour;

import com.epam.finaltask.dto.review.ReviewResponseDto;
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
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TourDetailsDto {
    private UUID id;
    private String title;
    private String description;
    private BigDecimal pricePerNight;
    private String imageUrl;
    private Integer defaultDurationDays;
    private boolean isAvailable;

    private CountryType country;
    private TourType tourType;
    private HotelMealPlan hotelMealPlan;
    private HotelRating hotelRating;
    private TransferType transferType;
    private Integer maxAmountOfPeople;
    private Boolean isHot;
    private BigDecimal hotDiscountPercentage;
    private LocalDate fixedStartDate;
    private LocalDate fixedEndDate;


    private Double averageRating;
    private List<ReviewResponseDto> reviews;
    private String routePath;
}
