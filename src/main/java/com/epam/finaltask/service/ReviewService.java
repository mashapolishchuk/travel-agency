package com.epam.finaltask.service;

import com.epam.finaltask.dto.review.ReviewRequestDto;
import com.epam.finaltask.dto.review.ReviewResponseDto;

public interface ReviewService {
    ReviewResponseDto createReview(ReviewRequestDto reviewDto);
}
