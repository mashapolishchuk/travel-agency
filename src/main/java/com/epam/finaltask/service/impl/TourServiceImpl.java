package com.epam.finaltask.service.impl;

import com.epam.finaltask.config.MessageResolver;
import com.epam.finaltask.config.WktParser;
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
import com.epam.finaltask.model.enums.CountryType;
import com.epam.finaltask.repository.TourRepository;
import com.epam.finaltask.repository.specification.TourSearchSpecification;
import com.epam.finaltask.repository.specification.TourSpecification;
import com.epam.finaltask.service.TourService;
import com.epam.finaltask.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.locationtech.jts.geom.Geometry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TourServiceImpl implements TourService {

    private final TourRepository tourRepository;
    private final TourMapper tourMapper;
    private final ReviewMapper reviewMapper;
    private final UserService userService;
    private final WktParser wktParser;
    private final MessageResolver messages;

    @Value("${tour.sorting.properties}")
    private Set<String> allowedSortProperties;

    @Override
    @PreAuthorize("hasAuthority('tour:read')")
    @Transactional(readOnly = true)
    public TourDetailsDto getTourDetails(UUID id) {
        Tour tour = tourRepository.findWithReviewsById(id)
                .orElseThrow(() -> new TourNotFoundException("error.business.tour.notFound"));
        TourDetailsDto dto = tourMapper.toDetailsDto(tour);

        List<Review> reviews = tour.getReviews();
        dto.setReviews(reviews.stream().map(reviewMapper::toDto).toList());
        dto.setAverageRating(reviews.stream()
                .mapToInt(Review::getAmountOfStars)
                .average()
                .stream()
                .map(avg -> Math.round(avg * 10) / 10.0)
                .boxed()
                .findFirst()
                .orElse(null));
        return dto;
    }

    @Override
    public Tour getTourById(UUID id) {
        return tourRepository.findById(id)
                .orElseThrow(() -> new TourNotFoundException("error.business.tour.notFound"));
    }

    @Override
    @PreAuthorize("hasAuthority('tour:update')")
    @Transactional
    public TourManagementDto updateTourInfo(TourManagementRequestDto tourRequestDto) {
        User user = userService.getCurrentUser();
        if (!user.isActive()) {
            throw new UserBlockedException("error.business.tour.userBlocked");
        }
        Tour tour = tourRepository.getTourById(tourRequestDto.getId())
                .orElseThrow(() -> new TourNotFoundException("error.business.tour.notFound"));

        boolean hasVouchers = !tour.getVouchers().isEmpty();
        if (hasVouchers && hasRestrictedChanges(tourRequestDto, tour)) {
            throw new TourUpdateNotAllowedException("error.business.tour.updateRestricted");
        }

        tourMapper.updateBasicInfo(tourRequestDto, tour);
        if (!hasVouchers) {
            tourMapper.updateDetails(tourRequestDto, tour);
        }
        log.info("Tour updated: tourId={}, userId={}, fullUpdate={}", tour.getId(), user.getId(), !hasVouchers);
        return tourMapper.toManagementDto(tour);
    }

    /**
     * Additional check in case user managed to manually update restricted field by enabling input fields
     */
    private boolean hasRestrictedChanges(TourManagementRequestDto d, Tour t) {
        return !Objects.equals(d.getDescription(), t.getDescription())
                || differentAmount(d.getPricePerNight(), t.getPricePerNight())
                || !Objects.equals(d.getDefaultDurationDays(), t.getDefaultDurationDays())
                || !Objects.equals(d.getMaxAmountOfPeople(), t.getMaxAmountOfPeople())
                || d.getCountry() != t.getCountry()
                || d.getTypeOfTour() != t.getTypeOfTour()
                || d.getTypeOfTransfer() != t.getTypeOfTransfer()
                || d.getTypeOfMealPlan() != t.getTypeOfMealPlan()
                || d.getHotelRating() != t.getHotelRating()
                || Boolean.TRUE.equals(d.getHot()) != t.isHot()
                || !Objects.equals(d.getFixedStartDate(), t.getFixedStartDate())
                || !Objects.equals(d.getFixedEndDate(), t.getFixedEndDate())
                || differentAmount(d.getHotDiscountPercentage(), t.getHotDiscountPercentage());
    }

    private boolean differentAmount(BigDecimal a, BigDecimal b) {
        if (a == null || b == null) {
            return a != b;
        }
        return a.compareTo(b) != 0;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TourResponseDto> getToursCatalog(TourFilterDto filter, Pageable pageable) {
        Pageable prioritized = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                hotFirst(pageable.getSort()));
        return tourRepository
                .findAll(TourSpecification.availableWithFilter(filter), prioritized)
                .map(tourMapper::toDto);
    }

    private Sort hotFirst(Sort requested) {
        Sort userSort = Sort.by(requested.stream()
                .filter(order -> allowedSortProperties.contains(order.getProperty()))
                .toList());
        return Sort.by(Sort.Order.desc("isHot")).and(userSort);
    }

    @Override
    @PreAuthorize("hasAuthority('voucher:create')")
    @Transactional
    public Tour reserveSeats(UUID tourId, UUID userId, int amountOfPeople) {
        Tour tour = tourRepository.findWithLockById(tourId)
                .orElseThrow(() -> new TourNotFoundException("error.business.tour.notFound"));
        if (!tour.isAvailable()) {
            throw new TourNotAvailableException("error.business.tour.notAvailable");
        }
        if (amountOfPeople > tour.getMaxAmountOfPeople()) {
            throw new TourCapacityExceededException("error.business.tour.capacityExceeded");
        }
        tour.setMaxAmountOfPeople(tour.getMaxAmountOfPeople() - amountOfPeople);
        log.info("Reserved {} seats for tourId={} by userId={} (remaining seats={})",
                amountOfPeople, tourId, userId, tour.getMaxAmountOfPeople());
        return tour;
    }

    @Override
    @PreAuthorize("hasAuthority('tour:hot_status_update')")
    @Transactional(readOnly = true)
    public Page<TourManagementDto> getToursForManagement(String search, Pageable pageable) {
        Page<Tour> toursPage = tourRepository.findAll(TourSearchSpecification.withFilter(search, matchCountries(search)), pageable);
        List<UUID> tourIds = toursPage.stream()
                .map(Tour::getId)
                .collect(Collectors.toList());
        Set<UUID> tourIdsWithVouchers = tourIds.isEmpty() ? Set.of() : tourRepository.tourIdsWithVouchers(tourIds);
        return toursPage.map(tour ->
                tourMapper.toManagementDto(tour, tourIdsWithVouchers.contains(tour.getId()))
        );
    }


    private List<CountryType> matchCountries(String search) {
        if (search == null || search.isBlank()) {
            return List.of();
        }
        String term = search.trim().toLowerCase(LocaleContextHolder.getLocale());
        return Arrays.stream(CountryType.values())
                .filter(c -> messages.get("enum.country." + c.name())
                        .toLowerCase(LocaleContextHolder.getLocale()).contains(term))
                .toList();
    }

    @Override
    @PreAuthorize("hasAuthority('tour:hot_status_update')")
    @Transactional
    public TourManagementDto updateHotStatus(UUID tourId, TourUpdateHotDto tourUpdateHotDto) {
        Tour tour = tourRepository.getTourById(tourId)
                .orElseThrow(() -> new TourNotFoundException("error.business.tour.notFound"));
        if (!tour.getVouchers().isEmpty()){
            throw new TourUpdateNotAllowedException("error.business.tour.updateHotRestricted");
        }
        if (tourUpdateHotDto.isHot()){
            tour.setHot(true);
            tour.setFixedStartDate(tourUpdateHotDto.getFixedStartDate());
            tour.setFixedEndDate(tourUpdateHotDto.getFixedEndDate());
            tour.setHotDiscountPercentage(tourUpdateHotDto.getHotDiscountPercentage());
        }else {
            tour.setFixedStartDate(null);
            tour.setFixedEndDate(null);
            tour.setHotDiscountPercentage(null);
            tour.setHot(false);
        }
        log.info("Tour hot status updated: tourId={}, hot={}, discountPercentage={}",
                tourId, tour.isHot(), tour.getHotDiscountPercentage());
        return tourMapper.toManagementDto(tour);
    }

    @Override
    @PreAuthorize("hasAuthority('tour:availability_update')")
    @Transactional
    public TourManagementDto updateAvailabilityStatus(UUID tourId, Boolean status) {
        Tour tour = tourRepository.getTourById(tourId)
                .orElseThrow(() -> new TourNotFoundException("error.business.tour.notFound"));
        tour.setAvailable(status);
        log.info("Tour availability changed: tourId={}, available={}", tourId, status);
        return tourMapper.toManagementDto(tour);
    }

    @Override
    @PreAuthorize("hasAuthority('tour:create')")
    @Transactional
    public TourManagementDto createTour(TourCreateDto dto) {
        Tour tour = tourMapper.toEntity(dto);
        if (dto.getRoutePath() != null && !dto.getRoutePath().isBlank()) {
            Geometry geometryRoute = wktParser.parseWkt(dto.getRoutePath());
            tour.setRoutePath(geometryRoute);
        }
        Tour savedTour = tourRepository.save(tour);
        log.info("Tour created: tourId={}, pricePerNight={}, maxAmountOfPeople={}",
                savedTour.getId(), savedTour.getPricePerNight(), savedTour.getMaxAmountOfPeople());
        return tourMapper.toManagementDto(savedTour);
    }
}
