package com.epam.finaltask.service;

import com.epam.finaltask.dto.ReviewRequestDto;
import com.epam.finaltask.dto.ReviewResponseDto;

public interface ReviewService {
    ReviewResponseDto createReview(ReviewRequestDto reviewDto);
}
