package com.epam.finaltask.dto.tour;

import com.epam.finaltask.model.enums.CountryType;
import com.epam.finaltask.model.enums.HotelMealPlan;
import com.epam.finaltask.model.enums.HotelRating;
import com.epam.finaltask.model.enums.TourType;
import com.epam.finaltask.model.enums.TransferType;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Future;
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
import java.util.UUID;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TourManagementRequestDto {

    @NotNull(message = "{tour.id.required}")
    private UUID id;

    @NotBlank(message = "{tour.title.required}")
    @Size(max = 255, message = "{tour.title.size}")
    private String title;

    @NotBlank
    private String description;

    @DecimalMin(value = "0.01", message = "{tour.price.min}")
    @Digits(integer = 8, fraction = 2, message = "{tour.price.digits}")
    @NotNull(message = "{tour.price.required}")
    private BigDecimal pricePerNight;

    @Min(value = 1, message = "{tour.duration.min}")
    @NotNull(message = "{tour.duration.required}")
    private Integer defaultDurationDays;

    @Min(value = 1, message = "{tour.people.min}")
    @NotNull(message = "{tour.people.required}")
    private Integer maxAmountOfPeople;

    @NotNull(message = "{tour.country.required}")
    private CountryType country;
    @NotNull(message = "{tour.type.required}")
    private TourType typeOfTour;
    @NotNull(message = "{tour.transfer.required}")
    private TransferType typeOfTransfer;
    @NotNull(message = "{tour.meal.required}")
    private HotelMealPlan typeOfMealPlan;
    @NotNull(message = "{tour.rating.required}")
    private HotelRating hotelRating;

    @Size(max = 255, message = "{tour.photo.size}")
    private String photoName;

    private Boolean hot;

    @DecimalMin(value = "0.01", message = "{tour.discount.min}")
    @DecimalMax(value = "100", message = "{tour.discount.max}")
    @Digits(integer = 3, fraction = 2, message = "{tour.discount.digits}")
    private BigDecimal hotDiscountPercentage;

    @Future(message = "{tour.startDate.future}")
    private LocalDate fixedStartDate;
    private LocalDate fixedEndDate;

    @AssertTrue(message = "{tour.hot.invalid}")
    public boolean isHotDataValid() {
        if (!Boolean.TRUE.equals(hot)) {
            return true;
        }
        return hotDiscountPercentage != null
                && fixedStartDate != null
                && fixedEndDate != null
                && fixedEndDate.isAfter(fixedStartDate);
    }

}
