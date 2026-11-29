package com.epam.finaltask.service.impl;


import com.epam.finaltask.dto.review.ReviewRequestDto;
import com.epam.finaltask.dto.review.ReviewResponseDto;
import com.epam.finaltask.exception.business.ReviewAlreadyExistsException;
import com.epam.finaltask.exception.business.ReviewNotAllowedException;
import com.epam.finaltask.mapper.ReviewMapper;
import com.epam.finaltask.model.Review;
import com.epam.finaltask.model.User;
import com.epam.finaltask.repository.ReviewRepository;
import com.epam.finaltask.service.ReviewService;
import com.epam.finaltask.service.TourService;
import com.epam.finaltask.service.UserService;
import com.epam.finaltask.service.VoucherService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final UserService userService;
    private final VoucherService voucherService;
    private final TourService tourService;

    private final ReviewRepository reviewRepository;
    private final ReviewMapper reviewMapper;


    @Override
    @PreAuthorize("hasAuthority('voucher:create')")
    @Transactional
    public ReviewResponseDto createReview(ReviewRequestDto reviewDto) {
        User user = userService.getCurrentUser();

        if (reviewRepository.existsByUserIdAndTourId(user.getId(), reviewDto.getTourId())) {
            throw new ReviewAlreadyExistsException("error.business.review.exists");
        }
        if (!voucherService.hasCompletedPaidVoucher(user.getEmail(), reviewDto.getTourId())) {
            throw new ReviewNotAllowedException("error.business.review.notAllowed");
        }

        Review review = new Review();
        review.setText(reviewDto.getText());
        review.setAmountOfStars(reviewDto.getAmountOfStars());
        review.setUser(user);
        review.setTour(tourService.getTourById(reviewDto.getTourId()));

        Review savedReview = reviewRepository.save(review);
        log.info("Review created: reviewId={}, tourId={}, userId={}, stars={}",
                savedReview.getId(), reviewDto.getTourId(), user.getId(), savedReview.getAmountOfStars());
        return reviewMapper.toDto(savedReview);
    }
}
