package com.epam.finaltask.dto.review;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewResponseDto {
    private String authorName;
    private Integer amountOfStars;
    private String text;
    private LocalDateTime createdAt;
}
