package com.epam.finaltask.service;

import com.epam.finaltask.config.MessageResolver;
import com.epam.finaltask.config.WktParser;
import com.epam.finaltask.dto.review.ReviewResponseDto;
import com.epam.finaltask.dto.tour.TourCreateDto;
import com.epam.finaltask.dto.tour.TourDetailsDto;
import com.epam.finaltask.dto.tour.TourFilterDto;
import com.epam.finaltask.dto.tour.TourManagementDto;
import com.epam.finaltask.dto.tour.TourManagementRequestDto;
import com.epam.finaltask.dto.tour.TourResponseDto;
import com.epam.finaltask.dto.tour.TourUpdateHotDto;
import com.epam.finaltask.exception.business.TourCapacityExceededException;
import com.epam.finaltask.exception.business.TourNotAvailableException;
import com.epam.finaltask.exception.business.TourNotFoundException;
import com.epam.finaltask.exception.business.TourUpdateNotAllowedException;
import com.epam.finaltask.exception.business.UserBlockedException;
import com.epam.finaltask.mapper.ReviewMapper;
import com.epam.finaltask.mapper.TourMapper;
import com.epam.finaltask.model.Review;
import com.epam.finaltask.model.Tour;
import com.epam.finaltask.model.User;
import com.epam.finaltask.model.Voucher;
import com.epam.finaltask.model.enums.CountryType;
import com.epam.finaltask.model.enums.HotelMealPlan;
import com.epam.finaltask.model.enums.HotelRating;
import com.epam.finaltask.model.enums.TourType;
import com.epam.finaltask.model.enums.TransferType;
import com.epam.finaltask.model.enums.UserRole;
import com.epam.finaltask.repository.TourRepository;
import com.epam.finaltask.service.impl.TourServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.locationtech.jts.geom.Geometry;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TourServiceImplTest {

    @Mock
    private TourRepository tourRepository;

    @Mock
    private TourMapper tourMapper;

    @Mock
    private ReviewMapper reviewMapper;

    @Mock
    private UserService userService;

    @Mock
    private WktParser wktParser;

    @Mock
    private MessageResolver messages;

    @InjectMocks
    private TourServiceImpl tourService;

    private UUID tourId;
    private UUID userId;
    private Tour testTour;
    private User activeUser;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(tourService, "allowedSortProperties", Set.of("pricePerNight","country","typeOfTour","typeOfMealPlan","hotelRating","typeOfTransfer"));
        tourId = UUID.randomUUID();
        userId = UUID.randomUUID();

        activeUser = new User();
        activeUser.setId(userId);
        activeUser.setEmail("manager@example.com");
        activeUser.setRole(UserRole.MANAGER);
        activeUser.setActive(true);

        testTour = Tour.builder()
                .id(tourId)
                .title("Carpathian Escape")
                .description("Mountain retreat with guided hikes")
                .pricePerNight(new BigDecimal("120.00"))
                .defaultDurationDays(5)
                .country(CountryType.values()[0])
                .typeOfTour(TourType.values()[0])
                .typeOfTransfer(TransferType.values()[0])
                .typeOfMealPlan(HotelMealPlan.values()[0])
                .hotelRating(HotelRating.values()[0])
                .photoName("carpathians.jpg")
                .vouchers(new ArrayList<>())
                .reviews(new ArrayList<>())
                .maxAmountOfPeople(10)
                .isAvailable(true)
                .isHot(false)
                .hotDiscountPercentage(null)
                .fixedStartDate(null)
                .fixedEndDate(null)
                .build();
    }

    // ==================== getTourDetails ====================

    @Test
    @DisplayName("getTourDetails: returns DTO with mapped reviews and rounded average rating")
    void getTourDetails_whenTourAndReviewsExist_returnsDetailsWithAverageRating() {
        TourDetailsDto detailsDto = TourDetailsDto.builder()
                .id(tourId)
                .title("Carpathian Escape")
                .build();

        Review review1 = mock(Review.class);
        Review review2 = mock(Review.class);
        Review review3 = mock(Review.class);
        when(review1.getAmountOfStars()).thenReturn(5);
        when(review2.getAmountOfStars()).thenReturn(4);
        when(review3.getAmountOfStars()).thenReturn(4);

        ReviewResponseDto reviewDto1 = new ReviewResponseDto();
        ReviewResponseDto reviewDto2 = new ReviewResponseDto();
        ReviewResponseDto reviewDto3 = new ReviewResponseDto();

        testTour.setReviews(List.of(review1, review2, review3));
        when(tourRepository.findWithReviewsById(tourId)).thenReturn(Optional.of(testTour));
        when(tourMapper.toDetailsDto(testTour)).thenReturn(detailsDto);
        when(reviewMapper.toDto(review1)).thenReturn(reviewDto1);
        when(reviewMapper.toDto(review2)).thenReturn(reviewDto2);
        when(reviewMapper.toDto(review3)).thenReturn(reviewDto3);

        TourDetailsDto result = tourService.getTourDetails(tourId);

        assertThat(result).isSameAs(detailsDto);
        assertThat(result.getReviews()).containsExactly(reviewDto1, reviewDto2, reviewDto3);
        assertThat(result.getAverageRating()).isEqualTo(4.3);
    }

    @Test
    @DisplayName("getTourDetails: sets null average rating and empty list when tour has no reviews")
    void getTourDetails_whenTourHasNoReviews_setsNullAverageRating() {
        TourDetailsDto detailsDto = TourDetailsDto.builder()
                .id(tourId)
                .build();

        testTour.setReviews(List.of());
        when(tourRepository.findWithReviewsById(tourId)).thenReturn(Optional.of(testTour));
        when(tourMapper.toDetailsDto(testTour)).thenReturn(detailsDto);

        TourDetailsDto result = tourService.getTourDetails(tourId);

        assertThat(result.getReviews()).isEmpty();
        assertThat(result.getAverageRating()).isNull();
        verifyNoInteractions(reviewMapper);
    }

    @Test
    @DisplayName("getTourDetails: throws TourNotFoundException when tour ID does not exist")
    void getTourDetails_whenTourNotFound_throwsTourNotFoundException() {
        when(tourRepository.findWithReviewsById(tourId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> tourService.getTourDetails(tourId))
                .isInstanceOf(TourNotFoundException.class)
                .hasMessage("error.business.tour.notFound");

        verifyNoInteractions(tourMapper, reviewMapper);
    }

    // ==================== getTourById ====================

    @Test
    @DisplayName("getTourById: returns tour entity when ID exists")
    void getTourById_whenTourExists_returnsTour() {
        when(tourRepository.findById(tourId)).thenReturn(Optional.of(testTour));

        Tour result = tourService.getTourById(tourId);

        assertThat(result).isSameAs(testTour);
    }

    @Test
    @DisplayName("getTourById: throws TourNotFoundException when tour does not exist")
    void getTourById_whenTourNotFound_throwsTourNotFoundException() {
        when(tourRepository.findById(tourId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> tourService.getTourById(tourId))
                .isInstanceOf(TourNotFoundException.class)
                .hasMessage("error.business.tour.notFound");
    }

    // ==================== updateTourInfo ====================

    @Test
    @DisplayName("updateTourInfo: updates basic info and details when tour has no vouchers")
    void updateTourInfo_whenTourHasNoVouchers_performsFullUpdate() {
        TourManagementRequestDto requestDto = buildMatchingRequestDto(testTour);
        requestDto.setTitle("Updated Title");
        requestDto.setPricePerNight(new BigDecimal("150.00"));

        TourManagementDto expectedDto = TourManagementDto.builder()
                .id(tourId)
                .title("Updated Title")
                .build();

        when(userService.getCurrentUser()).thenReturn(activeUser);
        when(tourRepository.getTourById(tourId)).thenReturn(Optional.of(testTour));
        when(tourMapper.toManagementDto(testTour)).thenReturn(expectedDto);

        TourManagementDto result = tourService.updateTourInfo(requestDto);

        assertThat(result).isEqualTo(expectedDto);
        verify(tourMapper).updateBasicInfo(requestDto, testTour);
        verify(tourMapper).updateDetails(requestDto, testTour);
        verify(tourMapper).toManagementDto(testTour);
    }

    @Test
    @DisplayName("updateTourInfo: updates only basic info when tour has vouchers and no restricted fields changed")
    void updateTourInfo_whenTourHasVouchersAndOnlyUnrestrictedChanged_updatesBasicInfoOnly() {
        testTour.setVouchers(List.of(new Voucher()));
        TourManagementRequestDto requestDto = buildMatchingRequestDto(testTour);
        requestDto.setTitle("New Title Only");
        requestDto.setPhotoName("new_photo.jpg");

        TourManagementDto expectedDto = TourManagementDto.builder()
                .id(tourId)
                .title("New Title Only")
                .build();

        when(userService.getCurrentUser()).thenReturn(activeUser);
        when(tourRepository.getTourById(tourId)).thenReturn(Optional.of(testTour));
        when(tourMapper.toManagementDto(testTour)).thenReturn(expectedDto);

        TourManagementDto result = tourService.updateTourInfo(requestDto);

        assertThat(result).isEqualTo(expectedDto);
        verify(tourMapper).updateBasicInfo(requestDto, testTour);
        verify(tourMapper, never()).updateDetails(any(), any());
    }

    @Test
    @DisplayName("updateTourInfo: throws TourUpdateNotAllowedException when tour has vouchers and restricted field changed")
    void updateTourInfo_whenTourHasVouchersAndRestrictedFieldChanged_throwsException() {
        testTour.setVouchers(List.of(new Voucher()));
        TourManagementRequestDto requestDto = buildMatchingRequestDto(testTour);
        requestDto.setPricePerNight(new BigDecimal("999.00"));

        when(userService.getCurrentUser()).thenReturn(activeUser);
        when(tourRepository.getTourById(tourId)).thenReturn(Optional.of(testTour));

        assertThatThrownBy(() -> tourService.updateTourInfo(requestDto))
                .isInstanceOf(TourUpdateNotAllowedException.class)
                .hasMessage("error.business.tour.updateRestricted");

        verify(tourMapper, never()).updateBasicInfo(any(), any());
        verify(tourMapper, never()).updateDetails(any(), any());
    }

    @Test
    @DisplayName("updateTourInfo: throws UserBlockedException when authenticated user is inactive")
    void updateTourInfo_whenUserIsBlocked_throwsUserBlockedException() {
        activeUser.setActive(false);
        TourManagementRequestDto requestDto = buildMatchingRequestDto(testTour);

        when(userService.getCurrentUser()).thenReturn(activeUser);

        assertThatThrownBy(() -> tourService.updateTourInfo(requestDto))
                .isInstanceOf(UserBlockedException.class)
                .hasMessage("error.business.tour.userBlocked");

        verifyNoInteractions(tourRepository, tourMapper);
    }

    // ==================== getToursCatalog ====================

    @Test
    @DisplayName("getToursCatalog: prepends isHot DESC before allowed user sort property and maps results")
    void getToursCatalog_whenAllowedSortProvided_prioritizesHotAndPreservesUserSort() {
        TourFilterDto filter = new TourFilterDto();
        Pageable inputPageable = PageRequest.of(0, 6, Sort.by(Sort.Direction.ASC, "pricePerNight"));
        TourResponseDto responseDto = TourResponseDto.builder()
                .id(tourId)
                .title("Carpathian Escape")
                .build();

        when(tourRepository.findAll(ArgumentMatchers.<Specification<Tour>>any(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(testTour)));
        when(tourMapper.toDto(testTour)).thenReturn(responseDto);

        Page<TourResponseDto> result = tourService.getToursCatalog(filter, inputPageable);

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(tourRepository).findAll(ArgumentMatchers.<Specification<Tour>>any(), pageableCaptor.capture());

        List<Sort.Order> orders = pageableCaptor.getValue().getSort().toList();
        assertThat(orders).containsExactly(
                Sort.Order.desc("isHot"),
                Sort.Order.asc("pricePerNight")
        );
        assertThat(result.getContent()).containsExactly(responseDto);
    }

    @Test
    @DisplayName("getToursCatalog: ignores unsupported sort properties while keeping isHot DESC")
    void getToursCatalog_whenUnsupportedSortProvided_filtersOutInvalidSortOrders() {
        TourFilterDto filter = new TourFilterDto();
        Pageable inputPageable = PageRequest.of(1, 12, Sort.by(Sort.Direction.DESC, "title"));

        when(tourRepository.findAll(ArgumentMatchers.<Specification<Tour>>any(), any(Pageable.class)))
                .thenReturn(Page.empty());

        Page<TourResponseDto> result = tourService.getToursCatalog(filter, inputPageable);

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(tourRepository).findAll(ArgumentMatchers.<Specification<Tour>>any(), pageableCaptor.capture());

        Pageable usedPageable = pageableCaptor.getValue();
        assertThat(usedPageable.getPageNumber()).isEqualTo(1);
        assertThat(usedPageable.getPageSize()).isEqualTo(12);
        assertThat(usedPageable.getSort().toList()).containsExactly(Sort.Order.desc("isHot"));
        assertThat(result).isEmpty();
        verifyNoInteractions(tourMapper);
    }

    // ==================== reserveSeats ====================

    @Test
    @DisplayName("reserveSeats: decrements maxAmountOfPeople and returns updated tour")
    void reserveSeats_whenAvailableAndCapacitySufficient_decrementsSeats() {
        testTour.setAvailable(true);
        testTour.setMaxAmountOfPeople(10);
        when(tourRepository.findWithLockById(tourId)).thenReturn(Optional.of(testTour));

        Tour result = tourService.reserveSeats(tourId, userId, 4);

        assertThat(result).isSameAs(testTour);
        assertThat(result.getMaxAmountOfPeople()).isEqualTo(6);
    }

    @Test
    @DisplayName("reserveSeats: throws TourNotAvailableException when tour is unavailable")
    void reserveSeats_whenTourNotAvailable_throwsTourNotAvailableException() {
        testTour.setAvailable(false);
        when(tourRepository.findWithLockById(tourId)).thenReturn(Optional.of(testTour));

        assertThatThrownBy(() -> tourService.reserveSeats(tourId, userId, 2))
                .isInstanceOf(TourNotAvailableException.class)
                .hasMessage("error.business.tour.notAvailable");

        assertThat(testTour.getMaxAmountOfPeople()).isEqualTo(10);
    }

    @Test
    @DisplayName("reserveSeats: throws TourCapacityExceededException when requested seats exceed capacity")
    void reserveSeats_whenAmountExceedsMaxPeople_throwsTourCapacityExceededException() {
        testTour.setAvailable(true);
        testTour.setMaxAmountOfPeople(3);
        when(tourRepository.findWithLockById(tourId)).thenReturn(Optional.of(testTour));

        assertThatThrownBy(() -> tourService.reserveSeats(tourId, userId, 4))
                .isInstanceOf(TourCapacityExceededException.class)
                .hasMessage("error.business.tour.capacityExceeded");

        assertThat(testTour.getMaxAmountOfPeople()).isEqualTo(3);
    }

    @Test
    @DisplayName("reserveSeats: throws TourNotFoundException when tour does not exist")
    void reserveSeats_whenTourNotFound_throwsTourNotFoundException() {
        when(tourRepository.findWithLockById(tourId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> tourService.reserveSeats(tourId, userId, 2))
                .isInstanceOf(TourNotFoundException.class)
                .hasMessage("error.business.tour.notFound");
    }

    // ==================== getToursForManagement ====================

    @Test
    @DisplayName("getToursForManagement: resolves localized country names for non-blank search and maps page")
    void getToursForManagement_whenSearchProvided_resolvesCountriesAndReturnsPage() {
        Pageable pageable = PageRequest.of(0, 10);
        TourManagementDto managementDto = TourManagementDto.builder()
                .id(tourId)
                .title("Carpathian Escape")
                .hasVouchers(true)
                .build();

        when(messages.get(anyString())).thenReturn("Ukraine");
        when(tourRepository.findAll(ArgumentMatchers.<Specification<Tour>>any(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(testTour)));
        when(tourRepository.tourIdsWithVouchers(List.of(tourId))).thenReturn(Set.of(tourId));
        when(tourMapper.toManagementDto(testTour, true)).thenReturn(managementDto);

        Page<TourManagementDto> result = tourService.getToursForManagement("ukr", pageable);

        assertThat(result.getContent()).containsExactly(managementDto);
        verify(messages).get("enum.country." + CountryType.values()[0].name());
        verify(tourRepository).findAll(ArgumentMatchers.<Specification<Tour>>any(), ArgumentMatchers.eq(pageable));
        verify(tourRepository).tourIdsWithVouchers(List.of(tourId));
        verify(tourMapper).toManagementDto(testTour, true);
    }

    @Test
    @DisplayName("getToursForManagement: skips country localization lookup when search is blank")
    void getToursForManagement_whenSearchIsBlank_skipsMessageResolution() {
        Pageable pageable = PageRequest.of(0, 10);
        when(tourRepository.findAll(ArgumentMatchers.<Specification<Tour>>any(), any(Pageable.class)))
                .thenReturn(Page.empty());

        Page<TourManagementDto> result = tourService.getToursForManagement("   ", pageable);

        assertThat(result).isEmpty();
        verifyNoInteractions(messages, tourMapper);
        verify(tourRepository, never()).tourIdsWithVouchers(any());
    }

    // ==================== updateHotStatus ====================

    @Test
    @DisplayName("updateHotStatus: sets hot flag, dates, and discount when hot is true")
    void updateHotStatus_whenSettingHotTrueAndNoVouchers_updatesHotFields() {
        LocalDate start = LocalDate.now().plusDays(5);
        LocalDate end = LocalDate.now().plusDays(12);
        BigDecimal discount = new BigDecimal("20.00");

        TourUpdateHotDto hotDto = TourUpdateHotDto.builder()
                .hot(true)
                .fixedStartDate(start)
                .fixedEndDate(end)
                .hotDiscountPercentage(discount)
                .build();
        TourManagementDto expectedDto = TourManagementDto.builder()
                .id(tourId)
                .hot(true)
                .build();

        when(tourRepository.getTourById(tourId)).thenReturn(Optional.of(testTour));
        when(tourMapper.toManagementDto(testTour)).thenReturn(expectedDto);

        TourManagementDto result = tourService.updateHotStatus(tourId, hotDto);

        assertThat(result).isEqualTo(expectedDto);
        assertThat(testTour.isHot()).isTrue();
        assertThat(testTour.getFixedStartDate()).isEqualTo(start);
        assertThat(testTour.getFixedEndDate()).isEqualTo(end);
        assertThat(testTour.getHotDiscountPercentage()).isEqualByComparingTo("20.00");
    }

    @Test
    @DisplayName("updateHotStatus: clears hot fields when hot is false")
    void updateHotStatus_whenSettingHotFalseAndNoVouchers_clearsHotFields() {
        testTour.setHot(true);
        testTour.setFixedStartDate(LocalDate.now().plusDays(3));
        testTour.setFixedEndDate(LocalDate.now().plusDays(10));
        testTour.setHotDiscountPercentage(new BigDecimal("15.00"));

        TourUpdateHotDto hotDto = TourUpdateHotDto.builder()
                .hot(false)
                .build();
        TourManagementDto expectedDto = TourManagementDto.builder()
                .id(tourId)
                .hot(false)
                .build();

        when(tourRepository.getTourById(tourId)).thenReturn(Optional.of(testTour));
        when(tourMapper.toManagementDto(testTour)).thenReturn(expectedDto);

        TourManagementDto result = tourService.updateHotStatus(tourId, hotDto);

        assertThat(result).isEqualTo(expectedDto);
        assertThat(testTour.isHot()).isFalse();
        assertThat(testTour.getFixedStartDate()).isNull();
        assertThat(testTour.getFixedEndDate()).isNull();
        assertThat(testTour.getHotDiscountPercentage()).isNull();
    }

    @Test
    @DisplayName("updateHotStatus: throws TourUpdateNotAllowedException when tour has existing vouchers")
    void updateHotStatus_whenTourHasVouchers_throwsTourUpdateNotAllowedException() {
        testTour.setVouchers(List.of(new Voucher()));
        TourUpdateHotDto hotDto = TourUpdateHotDto.builder().hot(true).build();

        when(tourRepository.getTourById(tourId)).thenReturn(Optional.of(testTour));

        assertThatThrownBy(() -> tourService.updateHotStatus(tourId, hotDto))
                .isInstanceOf(TourUpdateNotAllowedException.class)
                .hasMessage("error.business.tour.updateHotRestricted");

        verifyNoInteractions(tourMapper);
    }

    // ==================== updateAvailabilityStatus ====================

    @Test
    @DisplayName("updateAvailabilityStatus: updates availability flag and returns mapped DTO")
    void updateAvailabilityStatus_whenTourExists_updatesAvailability() {
        testTour.setAvailable(true);
        TourManagementDto expectedDto = TourManagementDto.builder()
                .id(tourId)
                .isAvailable(false)
                .build();

        when(tourRepository.getTourById(tourId)).thenReturn(Optional.of(testTour));
        when(tourMapper.toManagementDto(testTour)).thenReturn(expectedDto);

        TourManagementDto result = tourService.updateAvailabilityStatus(tourId, false);

        assertThat(result).isEqualTo(expectedDto);
        assertThat(testTour.isAvailable()).isFalse();
    }

    @Test
    @DisplayName("updateAvailabilityStatus: throws TourNotFoundException when tour does not exist")
    void updateAvailabilityStatus_whenTourNotFound_throwsTourNotFoundException() {
        when(tourRepository.getTourById(tourId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> tourService.updateAvailabilityStatus(tourId, false))
                .isInstanceOf(TourNotFoundException.class)
                .hasMessage("error.business.tour.notFound");

        verifyNoInteractions(tourMapper);
    }

    // ==================== createTour ====================

    @Test
    @DisplayName("createTour: parses WKT routePath, sets geometry, saves tour and returns DTO")
    void createTour_whenRoutePathProvided_parsesGeometryAndSavesTour() {
        String wkt = "LINESTRING (24.0 48.0, 24.5 48.5)";
        TourCreateDto createDto = TourCreateDto.builder()
                .title("New Tour")
                .routePath(wkt)
                .build();
        Tour mappedTour = new Tour();
        Geometry parsedGeometry = mock(Geometry.class);
        TourManagementDto expectedDto = TourManagementDto.builder()
                .id(tourId)
                .title("New Tour")
                .build();

        when(tourMapper.toEntity(createDto)).thenReturn(mappedTour);
        when(wktParser.parseWkt(wkt)).thenReturn(parsedGeometry);
        when(tourRepository.save(mappedTour)).thenReturn(mappedTour);
        when(tourMapper.toManagementDto(mappedTour)).thenReturn(expectedDto);

        TourManagementDto result = tourService.createTour(createDto);

        assertThat(result).isEqualTo(expectedDto);
        assertThat(mappedTour.getRoutePath()).isSameAs(parsedGeometry);
        verify(wktParser).parseWkt(wkt);
        verify(tourRepository).save(mappedTour);
    }

    @Test
    @DisplayName("createTour: skips WKT parsing when routePath is null or blank")
    void createTour_whenRoutePathIsBlank_skipsWktParserAndSavesTour() {
        TourCreateDto createDto = TourCreateDto.builder()
                .title("Tour Without Route")
                .routePath("   ")
                .build();
        Tour mappedTour = new Tour();
        TourManagementDto expectedDto = TourManagementDto.builder()
                .id(tourId)
                .title("Tour Without Route")
                .build();

        when(tourMapper.toEntity(createDto)).thenReturn(mappedTour);
        when(tourRepository.save(mappedTour)).thenReturn(mappedTour);
        when(tourMapper.toManagementDto(mappedTour)).thenReturn(expectedDto);

        TourManagementDto result = tourService.createTour(createDto);

        assertThat(result).isEqualTo(expectedDto);
        assertThat(mappedTour.getRoutePath()).isNull();
        verifyNoInteractions(wktParser);
        verify(tourRepository).save(mappedTour);
    }

    // ==================== Helper ====================

    private TourManagementRequestDto buildMatchingRequestDto(Tour tour) {
        return TourManagementRequestDto.builder()
                .id(tour.getId())
                .title(tour.getTitle())
                .description(tour.getDescription())
                .pricePerNight(tour.getPricePerNight())
                .defaultDurationDays(tour.getDefaultDurationDays())
                .maxAmountOfPeople(tour.getMaxAmountOfPeople())
                .country(tour.getCountry())
                .typeOfTour(tour.getTypeOfTour())
                .typeOfTransfer(tour.getTypeOfTransfer())
                .typeOfMealPlan(tour.getTypeOfMealPlan())
                .hotelRating(tour.getHotelRating())
                .photoName(tour.getPhotoName())
                .hot(tour.isHot())
                .fixedStartDate(tour.getFixedStartDate())
                .fixedEndDate(tour.getFixedEndDate())
                .hotDiscountPercentage(tour.getHotDiscountPercentage())
                .build();
    }
}