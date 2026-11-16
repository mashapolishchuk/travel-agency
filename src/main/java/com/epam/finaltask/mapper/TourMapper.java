package com.epam.finaltask.mapper;


import com.epam.finaltask.dto.TourDetailsDto;
import com.epam.finaltask.dto.TourManagementDto;
import com.epam.finaltask.dto.TourResponseDto;
import com.epam.finaltask.model.Tour;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.time.LocalDateTime;
import java.time.ZoneId;

@Mapper(componentModel = "spring", imports = {LocalDateTime.class, ZoneId.class})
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



    @Mapping(target = "photoName", source = "imageUrl")
    @Mapping(target = "typeOfTour", source = "tourType")
    @Mapping(target = "typeOfMealPlan", source = "hotelMealPlan")
    @Mapping(target = "typeOfTransfer", source = "transferType")
    @Mapping(target = "hot", source = "isHot")
    @Mapping(target = "available", ignore = true)
    @Mapping(target = "defaultDurationDays", ignore = true)
    @Mapping(target = "vouchers", ignore = true)
    @Mapping(target = "routePath", ignore = true)
    @Mapping(target = "fixedStartDate", ignore = true)
    @Mapping(target = "fixedEndDate", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    Tour toEntity(TourDetailsDto tourDetailsDto);




    @Mapping(target = "hasVouchers", expression = "java(tour.getVouchers() != null && !tour.getVouchers().isEmpty())")
    @Mapping(target = "isAvailable", expression = "java(tour.isAvailable())")
    @Mapping(target = "createdAt", expression = "java(LocalDateTime.ofInstant(tour.getCreatedAt(), ZoneId.systemDefault()))")
    TourManagementDto toManagementDto(Tour tour);


}
