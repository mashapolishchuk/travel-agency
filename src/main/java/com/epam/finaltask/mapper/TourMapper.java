package com.epam.finaltask.mapper;


import com.epam.finaltask.dto.TourResponseDto;
import com.epam.finaltask.model.Tour;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TourMapper {

    TourResponseDto toDto(Tour tour);
}
