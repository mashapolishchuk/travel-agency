package com.epam.finaltask.service;


import com.epam.finaltask.dto.TourFilterDto;
import com.epam.finaltask.dto.TourResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

@Service
public interface TourService {


    Page<TourResponseDto> getToursCatalog(TourFilterDto filter, int page, int size, String sortParam);


}
