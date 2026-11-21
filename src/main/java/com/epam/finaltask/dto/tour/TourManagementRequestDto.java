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

    @NotNull(message = "Id туру обов'язковий")
    private UUID id;

    @NotBlank(message = "Назва туру обов'язкова")
    @Size(max = 255, message = "Назва не довша за 255 символів")
    private String title;

    @NotBlank
    private String description;

    @DecimalMin(value = "0.01", message = "Ціна має бути більшою за 0")
    @Digits(integer = 8, fraction = 2, message = "Ціна: до 8 цифр і 2 знаки після коми")
    @NotNull(message = "Ціна обов'язкова")
    private BigDecimal pricePerNight;

    @Min(value = 1, message = "Тривалість щонайменше 1 день")
    @NotNull(message = "Тривалість обов'язкова")
    private Integer defaultDurationDays;

    @Min(value = 1, message = "Щонайменше 1 особа")
    @NotNull(message = "Кількість людей обов'язкова")
    private Integer maxAmountOfPeople;

    @NotNull(message = "Країна обов'язкова")
    private CountryType country;
    @NotNull(message = "Тип туру обов'язковий")
    private TourType typeOfTour;
    @NotNull(message = "Трансфер обов'язковий")
    private TransferType typeOfTransfer;
    @NotNull(message = "Харчування обов'язкове")
    private HotelMealPlan typeOfMealPlan;
    @NotNull(message = "Рейтинг готелю обов'язковий")
    private HotelRating hotelRating;

    @Size(max = 255, message = "Назва фото не довша за 255 символів")
    private String photoName;

    private Boolean hot;

    @DecimalMin(value = "0.01", message = "Знижка має бути більшою за 0")
    @DecimalMax(value = "100", message = "Знижка не більша за 100")
    @Digits(integer = 3, fraction = 2, message = "Знижка: до 2 знаків після коми")
    private BigDecimal hotDiscountPercentage;

    @Future
    private LocalDate fixedStartDate;
    private LocalDate fixedEndDate;

    @AssertTrue(message = "Для гарячого туру потрібні знижка та обидві дати, початок не пізніше завершення")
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
