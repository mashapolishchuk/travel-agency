package com.epam.finaltask.dto.review;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class ReviewRequestDto {

    @NotNull
    private UUID tourId;

    @NotNull
    @Min(1)
    @Max(5)
    private Integer amountOfStars;

    @NotBlank(message = "Коментар не може бути порожнім")
    private String text;
}
