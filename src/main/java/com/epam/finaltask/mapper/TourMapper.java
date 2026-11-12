package com.epam.finaltask.mapper;


import com.epam.finaltask.dto.TourDetailsDto;
import com.epam.finaltask.dto.TourResponseDto;
import com.epam.finaltask.model.Tour;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TourMapper {

    @Mapping(target = "isHot", source = "hot")
    @Mapping(target = "imageUrl", source = "photoName")
    @Mapping(target = "tourType", source = "typeOfTour")
    @Mapping(target = "hotelMealPlan", source = "typeOfMealPlan")
    @Mapping(target = "transferType", source = "typeOfTransfer")
    TourResponseDto toDto(Tour tour);

    @Mapping(target = "imageUrl", source = "photoName")
    @Mapping(target = "tourType", source = "typeOfTour")
    @Mapping(target = "hotelMealPlan", source = "typeOfMealPlan")
    @Mapping(target = "transferType", source = "typeOfTransfer")
    @Mapping(target = "averageRating", ignore = true)
    @Mapping(target = "reviews", ignore = true)
    TourDetailsDto toDetailsDto(Tour tour);
}
