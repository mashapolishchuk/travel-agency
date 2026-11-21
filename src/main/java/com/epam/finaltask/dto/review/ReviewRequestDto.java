package com.epam.finaltask.dto.review;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class ReviewRequestDto {

    @NotNull(message = "{review.tour.required}")
    private UUID tourId;

    @NotNull(message = "{review.stars.required}")
    @Min(value = 1, message = "{review.stars.min}")
    @Max(value = 5, message = "{review.stars.max}")
    private Integer amountOfStars;

    @NotBlank(message = "{review.text.required}")
    private String text;
}
