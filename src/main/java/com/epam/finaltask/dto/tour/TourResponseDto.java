package com.epam.finaltask.dto.tour;
import com.epam.finaltask.model.enums.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TourResponseDto {
    private UUID id;
    private String title;
    private String description;
    private BigDecimal pricePerNight;
    private Boolean isHot;
    private String imageUrl;

    private CountryType country;
    private TourType tourType;
    private HotelMealPlan hotelMealPlan;
    private HotelRating hotelRating;
    private TransferType transferType;
    private String pathRoute;
}
