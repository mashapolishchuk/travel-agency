package com.epam.finaltask.service;

import com.epam.finaltask.config.WktParser;
import com.epam.finaltask.dto.TourCreateDto;
import com.epam.finaltask.dto.TourDetailsDto;
import com.epam.finaltask.dto.TourFilterDto;
import com.epam.finaltask.dto.TourManagementDto;
import com.epam.finaltask.dto.TourManagementRequestDto;
import com.epam.finaltask.dto.TourResponseDto;
import com.epam.finaltask.dto.TourUpdateHotDto;
import com.epam.finaltask.exception.TourNotFoundException;
import com.epam.finaltask.exception.TourUpdateNotAllowedException;
import com.epam.finaltask.exception.UserBlockedException;
import com.epam.finaltask.mapper.ReviewMapper;
import com.epam.finaltask.mapper.TourMapper;
import com.epam.finaltask.model.Review;
import com.epam.finaltask.model.Tour;
import com.epam.finaltask.model.User;
import com.epam.finaltask.repository.ReviewRepository;
import com.epam.finaltask.repository.TourRepository;
import com.epam.finaltask.repository.specification.TourSpecification;
import com.epam.finaltask.security.SecurityUtil;
import com.fasterxml.jackson.module.paramnames.ParameterNamesModule;
import lombok.RequiredArgsConstructor;
import org.locationtech.jts.geom.Geometry;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static java.util.Objects.isNull;

@Service
@RequiredArgsConstructor
public class TourServiceImpl implements TourService {

    private static final Set<String> ALLOWED_SORT_PROPERTIES = Set.of(
            "pricePerNight", "country", "typeOfTour", "typeOfMealPlan", "hotelRating", "typeOfTransfer");

    private final TourRepository tourRepository;
    private final ReviewRepository reviewRepository;
    private final TourMapper tourMapper;
    private final ReviewMapper reviewMapper;
    private final UserService userService;
    private final WktParser wktParser;
    private final ParameterNamesModule parameterNamesModule;

    @Override
    @Transactional(readOnly = true)
    public TourDetailsDto getTourDetails(UUID id) {
        TourDetailsDto dto = tourRepository.findById(id)
                .map(tourMapper::toDetailsDto)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tour not found"));

        List<Review> reviews = reviewRepository.findAllByTourIdOrderByCreatedAtDesc(id);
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
                .orElseThrow(() -> new RuntimeException("didnt find tour"));
    }

    @Override
    @Transactional
    public TourManagementDto updateTourInfo(TourManagementRequestDto tourRequestDto) {
        User user = userService.getUserByEmail();
        if (!user.isActive()) {
            throw new RuntimeException("You are blocked so dont have a privilege to update info about tour");
        }
        Tour tour = tourRepository.getTourById(tourRequestDto.getId())
                .orElseThrow(() -> new RuntimeException("dont have this tour in bd"));

        boolean hasVouchers = !tour.getVouchers().isEmpty();

         if (hasVouchers && hasRestrictedChanges(tourRequestDto)) {
            throw new TourUpdateNotAllowedException("Such data cannot be changed");
         }
        tour.setTitle(tourRequestDto.getTitle());
        tour.setPhotoName(tourRequestDto.getPhotoName());
        if (!hasVouchers) {
            tour.setDescription(tourRequestDto.getDescription());
            tour.setPricePerNight(tourRequestDto.getPricePerNight());
            tour.setDefaultDurationDays(tourRequestDto.getDefaultDurationDays());
            tour.setMaxAmountOfPeople(tourRequestDto.getMaxAmountOfPeople());
            tour.setCountry(tourRequestDto.getCountry());
            tour.setTypeOfTour(tourRequestDto.getTypeOfTour());
            tour.setTypeOfTransfer(tourRequestDto.getTypeOfTransfer());
            tour.setTypeOfMealPlan(tourRequestDto.getTypeOfMealPlan());
            tour.setHotelRating(tourRequestDto.getHotelRating());
            tour.setHot(tourRequestDto.getHot());
            if (tour.isHot()) {
                tour.setHotDiscountPercentage(tourRequestDto.getHotDiscountPercentage());
                tour.setFixedStartDate(tourRequestDto.getFixedStartDate());
                tour.setFixedEndDate(tourRequestDto.getFixedEndDate());
            }else {
                tour.setHotDiscountPercentage(null);
                tour.setFixedStartDate(null);
                tour.setFixedEndDate(null);
            }
        }
        return tourMapper.toManagementDto(tour);
    }

    /**
     * Additional check in case user managed to manually update restricted field by enabling input fields
     */
    private boolean hasRestrictedChanges(TourManagementRequestDto d) {
        return !isNull(d.getDescription())
                || !isNull(d.getPricePerNight())
                || !isNull(d.getDefaultDurationDays())
                || !isNull(d.getMaxAmountOfPeople())
                || !isNull(d.getCountry())
                || !isNull(d.getTypeOfTour())
                || !isNull(d.getTypeOfTransfer())
                || !isNull(d.getTypeOfMealPlan())
                || !isNull(d.getHotelRating())
                || !isNull(d.getHot())
                || !isNull(d.getHotDiscountPercentage())
                || !isNull(d.getFixedStartDate())
                || !isNull(d.getFixedEndDate());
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
                .filter(order -> ALLOWED_SORT_PROPERTIES.contains(order.getProperty()))
                .toList());
        return Sort.by(Sort.Order.desc("isHot")).and(userSort);
    }

    @Override
    @Transactional
    public Tour reserveSeats(UUID tourId, int amountOfPeople) {
        Tour tour = tourRepository.findWithLockById(tourId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tour not found"));
        if (!tour.isAvailable()) {
            throw new IllegalArgumentException("This tour is not available");
        }
        if (amountOfPeople > tour.getMaxAmountOfPeople()) {
            throw new IllegalArgumentException("Amount of people exceeds the max amount for this tour");
        }
        tour.setMaxAmountOfPeople(tour.getMaxAmountOfPeople() - amountOfPeople);
        return tour;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TourManagementDto> getToursForManagement(Pageable pageable) {
        return tourRepository.findAllToursWithAllData(pageable)
                .map(tourMapper::toManagementDto);
    }

    @Override
    @Transactional
    public TourManagementDto updateHotStatus(UUID tourId, TourUpdateHotDto tourUpdateHotDto) {
        Tour tour = tourRepository.getTourById(tourId)
                .orElseThrow(() -> new RuntimeException("dont have such tour in db"));
        if (!tour.getVouchers().isEmpty()){
            throw new TourUpdateNotAllowedException("The tour already has vouchers - you cannot change sensible data");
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
        return tourMapper.toManagementDto(tour);
    }

    @Override
    @Transactional
    public TourManagementDto updateAvailabilityStatus(UUID tourId, Boolean status) {
        Tour tour = tourRepository.getTourById(tourId)
                .orElseThrow(() -> new TourNotFoundException("Tour is not in db"));
        tour.setAvailable(status);
        return tourMapper.toManagementDto(tour);
    }

    @Override
    @Transactional
    public TourManagementDto createTour(TourCreateDto dto) {
        String currentUserEmail = SecurityUtil.getCurrentUserEmail();
        if (userService.isBlocked(currentUserEmail)) {
            throw new UserBlockedException("User is blocked, you cant do that");
        }
        Tour tour = tourMapper.toEntity(dto);

        if (dto.getRoutePath() != null && !dto.getRoutePath().isBlank()) {
            Geometry geometryRoute = wktParser.parseWkt(dto.getRoutePath());
            tour.setRoutePath(geometryRoute);
        }
        tourRepository.save(tour);
        return tourMapper.toManagementDto(tour);
    }


//    @Override
//    public Page<Tour> getToursForManagement(Pageable pageable) {
//        return tourRepository.getToursForManagement(pageable)
//                .map(TourMapper::toDto)
//    }
}
