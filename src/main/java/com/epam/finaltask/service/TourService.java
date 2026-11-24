package com.epam.finaltask.service;


import com.epam.finaltask.dto.tour.TourCreateDto;
import com.epam.finaltask.dto.tour.TourDetailsDto;
import com.epam.finaltask.dto.tour.TourFilterDto;
import com.epam.finaltask.dto.tour.TourManagementDto;
import com.epam.finaltask.dto.tour.TourManagementRequestDto;
import com.epam.finaltask.dto.tour.TourResponseDto;
import com.epam.finaltask.dto.tour.TourUpdateHotDto;
import com.epam.finaltask.model.Tour;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface TourService {

    Page<TourResponseDto> getToursCatalog(TourFilterDto filter, Pageable pageable);

    TourDetailsDto getTourDetails(UUID id);

    Tour getTourById(UUID id);

    TourManagementDto updateTourInfo(TourManagementRequestDto tourDetailsDto);

    Tour reserveSeats(UUID tourId, UUID userId, int amountOfPeople);

    Page<TourManagementDto> getToursForManagement(String search, Pageable pageable);

    TourManagementDto updateHotStatus(UUID tourId, TourUpdateHotDto tourUpdateHotDto);



    TourManagementDto updateAvailabilityStatus(UUID tourId, Boolean status);


    TourManagementDto createTour(TourCreateDto dto);







}
