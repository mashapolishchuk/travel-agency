package com.epam.finaltask.service;


import com.epam.finaltask.dto.TourDetailsDto;
import com.epam.finaltask.dto.TourFilterDto;
import com.epam.finaltask.dto.TourManagementDto;
import com.epam.finaltask.dto.TourResponseDto;
import com.epam.finaltask.model.Tour;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface TourService {

    Page<TourResponseDto> getToursCatalog(TourFilterDto filter, Pageable pageable);

    TourDetailsDto getTourDetails(UUID id);

    Tour getTourById(UUID id);

    TourDetailsDto updateTour(TourDetailsDto tourDetailsDto);

    Tour reserveSeats(UUID tourId, int amountOfPeople);

    Page<TourManagementDto> getToursForManagement(Pageable pageable);







}
