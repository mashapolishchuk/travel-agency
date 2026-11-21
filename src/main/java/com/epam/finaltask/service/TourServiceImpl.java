package com.epam.finaltask.service;

import com.epam.finaltask.config.WktParser;
import com.epam.finaltask.dto.tour.TourCreateDto;
import com.epam.finaltask.dto.tour.TourDetailsDto;
import com.epam.finaltask.dto.tour.TourFilterDto;
import com.epam.finaltask.dto.tour.TourManagementDto;
import com.epam.finaltask.dto.tour.TourManagementRequestDto;
import com.epam.finaltask.dto.tour.TourResponseDto;
import com.epam.finaltask.dto.tour.TourUpdateHotDto;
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

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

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
            throw new UserBlockedException("You are blocked and cannot update tours");
        }
        Tour tour = tourRepository.getTourById(tourRequestDto.getId())
                .orElseThrow(() -> new TourNotFoundException("Tour is not in db"));

        boolean hasVouchers = !tour.getVouchers().isEmpty();
        if (hasVouchers && hasRestrictedChanges(tourRequestDto, tour)) {
            throw new TourUpdateNotAllowedException(
                    "The tour already has vouchers - only title and photo can be changed");
        }

        tourMapper.updateBasicInfo(tourRequestDto, tour);
        if (!hasVouchers) {
            tourMapper.updateDetails(tourRequestDto, tour);
        }
        return tourMapper.toManagementDto(tour);
    }

    /**
     * Additional check in case user managed to manually update restricted field by enabling input fields
     */
    private boolean hasRestrictedChanges(TourManagementRequestDto d, Tour t) {
        return !Objects.equals(d.getDescription(), t.getDescription())
                || !sameAmount(d.getPricePerNight(), t.getPricePerNight())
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
                || !sameAmount(d.getHotDiscountPercentage(), t.getHotDiscountPercentage());
    }

    private boolean sameAmount(BigDecimal a, BigDecimal b) {
        if (a == null || b == null) {
            return a == b;
        }
        return a.compareTo(b) == 0;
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
