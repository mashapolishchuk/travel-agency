package com.epam.finaltask.dto.tour;

import com.epam.finaltask.dto.RoutePathConstraint;
import com.epam.finaltask.model.enums.CountryType;
import com.epam.finaltask.model.enums.HotelMealPlan;
import com.epam.finaltask.model.enums.HotelRating;
import com.epam.finaltask.model.enums.TourType;
import com.epam.finaltask.model.enums.TransferType;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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
public class TourCreateDto {

    @NotBlank(message = "{validation.tour.title.required}")
    @Size(max = 255, message = "{validation.tour.title.size}")
    private String title;

    @NotBlank(message = "{validation.tour.description.required}")
    private String description;

    @NotNull(message = "{validation.tour.price.required}")
    @DecimalMin(value = "0.01", message = "{validation.tour.price.min}")
    @Digits(integer = 8, fraction = 2, message = "{validation.tour.price.digits}")
    private BigDecimal pricePerNight;

    @NotNull(message = "{validation.tour.duration.required}")
    @Min(value = 1, message = "{validation.tour.duration.min}")
    private Integer defaultDurationDays;

    @NotNull(message = "{validation.tour.people.required}")
    @Min(value = 1, message = "{validation.tour.people.min}")
    private Integer maxAmountOfPeople;

    @NotNull(message = "{validation.tour.country.required}")
    private CountryType country;

    @NotNull(message = "{validation.tour.type.required}")
    private TourType typeOfTour;

    @NotNull(message = "{validation.tour.transfer.required}")
    private TransferType typeOfTransfer;

    @NotNull(message = "{validation.tour.meal.required}")
    private HotelMealPlan typeOfMealPlan;

    @NotNull(message = "{validation.tour.rating.required}")
    private HotelRating hotelRating;

    @Size(max = 255, message = "{validation.tour.photo.size}")
    private String photoName;

    @RoutePathConstraint
    private String routePath;

    private Boolean isHot = false;

    @DecimalMin(value = "0.01", message = "{validation.tour.discount.min}")
    @DecimalMax(value = "100", message = "{validation.tour.discount.max}")
    @Digits(integer = 3, fraction = 2, message = "{validation.tour.discount.digits}")
    private BigDecimal hotDiscountPercentage;

    private LocalDate fixedStartDate;
    private LocalDate fixedEndDate;

    @AssertTrue(message = "{validation.tour.hot.invalid}")
    public boolean isHotDataValid() {
        if (!Boolean.TRUE.equals(isHot)) {
            return true;
        }
        return hotDiscountPercentage != null
                && fixedStartDate != null
                && fixedEndDate != null
                && fixedStartDate.isAfter(LocalDate.now())
                && fixedEndDate.isAfter(fixedStartDate);
    }
}
