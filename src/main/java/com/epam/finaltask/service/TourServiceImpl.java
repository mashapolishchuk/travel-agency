package com.epam.finaltask.service;

import com.epam.finaltask.dto.TourDetailsDto;
import com.epam.finaltask.dto.TourFilterDto;
import com.epam.finaltask.dto.TourManagementDto;
import com.epam.finaltask.dto.TourResponseDto;
import com.epam.finaltask.mapper.ReviewMapper;
import com.epam.finaltask.mapper.TourMapper;
import com.epam.finaltask.model.Review;
import com.epam.finaltask.model.Tour;
import com.epam.finaltask.repository.ReviewRepository;
import com.epam.finaltask.repository.TourRepository;
import com.epam.finaltask.repository.specification.TourSpecification;
import lombok.RequiredArgsConstructor;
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

@Service
@RequiredArgsConstructor
public class TourServiceImpl implements TourService {

    private static final Set<String> ALLOWED_SORT_PROPERTIES = Set.of(
            "pricePerNight", "country", "typeOfTour", "typeOfMealPlan", "hotelRating", "typeOfTransfer");

    private final TourRepository tourRepository;
    private final ReviewRepository reviewRepository;
    private final TourMapper tourMapper;
    private final ReviewMapper reviewMapper;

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
    public TourDetailsDto updateTour(TourDetailsDto tourDetailsDto) {
        Tour savedTour = tourRepository.save(tourMapper.toEntity(tourDetailsDto));
        return tourMapper.toDetailsDto(savedTour);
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


//    @Override
//    public Page<Tour> getToursForManagement(Pageable pageable) {
//        return tourRepository.getToursForManagement(pageable)
//                .map(TourMapper::toDto)
//    }
}
