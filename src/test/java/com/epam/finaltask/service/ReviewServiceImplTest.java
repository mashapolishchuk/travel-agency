package com.epam.finaltask.service;

import com.epam.finaltask.dto.review.ReviewRequestDto;
import com.epam.finaltask.dto.review.ReviewResponseDto;
import com.epam.finaltask.exception.ReviewAlreadyExistsException;
import com.epam.finaltask.exception.ReviewNotAllowedException;
import com.epam.finaltask.mapper.ReviewMapper;
import com.epam.finaltask.model.Review;
import com.epam.finaltask.model.Tour;
import com.epam.finaltask.model.User;
import com.epam.finaltask.model.enums.UserRole;
import com.epam.finaltask.repository.ReviewRepository;
import com.epam.finaltask.security.SecurityUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReviewServiceImplTest {

    private static final String USER_EMAIL = "reviewer@example.com";

    @Mock
    private UserService userService;

    @Mock
    private VoucherService voucherService;

    @Mock
    private TourService tourService;

    @Mock
    private ReviewRepository reviewRepository;

    @Mock
    private ReviewMapper reviewMapper;

    @InjectMocks
    private ReviewServiceImpl reviewService;

    private MockedStatic<SecurityUtil> securityUtilMock;
    private UUID userId;
    private UUID tourId;
    private User testUser;
    private Tour testTour;
    private ReviewRequestDto requestDto;

    @BeforeEach
    void setUp() {
        securityUtilMock = mockStatic(SecurityUtil.class);

        userId = UUID.randomUUID();
        tourId = UUID.randomUUID();

        testUser = new User();
        testUser.setId(userId);
        testUser.setFirstName("Maria");
        testUser.setLastName("Polishchuk");
        testUser.setEmail(USER_EMAIL);
        testUser.setRole(UserRole.USER);
        testUser.setActive(true);

        testTour = new Tour();
        testTour.setId(tourId);
        testTour.setTitle("Carpathian Escape");

        requestDto = ReviewRequestDto.builder()
                .tourId(tourId)
                .amountOfStars(5)
                .text("Чудовий тур, усе сподобалось!")
                .build();
    }

    @AfterEach
    void tearDown() {
        securityUtilMock.close();
    }

    // ==================== createReview ====================

    @Test
    @DisplayName("createReview: creates, saves and returns mapped DTO when user is eligible and has no prior review")
    void createReview_whenValidAndEligible_savesReviewAndReturnsDto() {
        Review savedReview = new Review();
        savedReview.setId(UUID.randomUUID());
        savedReview.setText(requestDto.getText());
        savedReview.setAmountOfStars(5);
        savedReview.setUser(testUser);
        savedReview.setTour(testTour);

        ReviewResponseDto expectedDto = ReviewResponseDto.builder()
                .authorName("Maria Polishchuk")
                .amountOfStars(5)
                .text(requestDto.getText())
                .createdAt(LocalDateTime.now())
                .build();

        securityUtilMock.when(SecurityUtil::getCurrentUserEmail).thenReturn(USER_EMAIL);
        when(userService.getUserByEmail()).thenReturn(testUser);
        when(reviewRepository.existsByUserIdAndTourId(userId, tourId)).thenReturn(false);
        when(voucherService.hasCompletedPaidVoucher(USER_EMAIL, tourId)).thenReturn(true);
        when(tourService.getTourById(tourId)).thenReturn(testTour);
        when(reviewRepository.save(any(Review.class))).thenReturn(savedReview);
        when(reviewMapper.toDto(savedReview)).thenReturn(expectedDto);

        ReviewResponseDto result = reviewService.createReview(requestDto);

        assertThat(result).isEqualTo(expectedDto);

        ArgumentCaptor<Review> reviewCaptor = ArgumentCaptor.forClass(Review.class);
        verify(reviewRepository).save(reviewCaptor.capture());

        Review capturedReview = reviewCaptor.getValue();
        assertThat(capturedReview.getText()).isEqualTo(requestDto.getText());
        assertThat(capturedReview.getAmountOfStars()).isEqualTo(5);
        assertThat(capturedReview.getUser()).isSameAs(testUser);
        assertThat(capturedReview.getTour()).isSameAs(testTour);
        verify(reviewMapper).toDto(savedReview);
    }

    @Test
    @DisplayName("createReview: throws ReviewAlreadyExistsException when user already reviewed the tour")
    void createReview_whenReviewAlreadyExists_throwsReviewAlreadyExistsException() {
        securityUtilMock.when(SecurityUtil::getCurrentUserEmail).thenReturn(USER_EMAIL);
        when(userService.getUserByEmail()).thenReturn(testUser);
        when(reviewRepository.existsByUserIdAndTourId(userId, tourId)).thenReturn(true);

        assertThatThrownBy(() -> reviewService.createReview(requestDto))
                .isInstanceOf(ReviewAlreadyExistsException.class)
                .hasMessage("error.business.review.exists");

        verify(reviewRepository, never()).save(any());
        verifyNoInteractions(voucherService, tourService, reviewMapper);
    }

    @Test
    @DisplayName("createReview: throws ReviewNotAllowedException when user has no completed paid voucher")
    void createReview_whenNoCompletedPaidVoucher_throwsReviewNotAllowedException() {
        securityUtilMock.when(SecurityUtil::getCurrentUserEmail).thenReturn(USER_EMAIL);
        when(userService.getUserByEmail()).thenReturn(testUser);
        when(reviewRepository.existsByUserIdAndTourId(userId, tourId)).thenReturn(false);
        when(voucherService.hasCompletedPaidVoucher(USER_EMAIL, tourId)).thenReturn(false);

        assertThatThrownBy(() -> reviewService.createReview(requestDto))
                .isInstanceOf(ReviewNotAllowedException.class)
                .hasMessage("error.business.review.notAllowed");

        verify(reviewRepository, never()).save(any());
        verifyNoInteractions(tourService, reviewMapper);
    }
}