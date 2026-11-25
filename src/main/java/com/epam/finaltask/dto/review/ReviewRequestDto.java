package com.epam.finaltask.dto.review;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class ReviewRequestDto {

    @NotNull(message = "{validation.review.tour.required}")
    private UUID tourId;

    @NotNull(message = "{validation.review.stars.required}")
    @Min(value = 1, message = "{validation.review.stars.min}")
    @Max(value = 5, message = "{validation.review.stars.max}")
    private Integer amountOfStars;

    @NotBlank(message = "{validation.review.text.required}")
    private String text;
}
