package com.epam.finaltask.mapper;


import com.epam.finaltask.config.WktParser;
import com.epam.finaltask.dto.TourCreateDto;
import com.epam.finaltask.dto.TourDetailsDto;
import com.epam.finaltask.dto.TourManagementDto;
import com.epam.finaltask.dto.TourResponseDto;
import com.epam.finaltask.model.Tour;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.time.LocalDateTime;
import java.time.ZoneId;

@Mapper(componentModel = "spring", imports = {LocalDateTime.class, ZoneId.class}, uses = WktParser.class)
public interface TourMapper {

    @Mapping(target = "isHot", source = "hot")
    @Mapping(target = "imageUrl", source = "photoName")
    @Mapping(target = "tourType", source = "typeOfTour")
    @Mapping(target = "hotelMealPlan", source = "typeOfMealPlan")
    @Mapping(target = "transferType", source = "typeOfTransfer")
    @Mapping(target = "pathRoute", source = "routePath")
    TourResponseDto toDto(Tour tour);

    @Mapping(target = "imageUrl", source = "photoName")
    @Mapping(target = "tourType", source = "typeOfTour")
    @Mapping(target = "hotelMealPlan", source = "typeOfMealPlan")
    @Mapping(target = "transferType", source = "typeOfTransfer")
    @Mapping(target = "averageRating", ignore = true)
    @Mapping(target = "reviews", ignore = true)
    @Mapping(target = "routePath", source = "tour.routePath")
    TourDetailsDto toDetailsDto(Tour tour);



    @Mapping(target = "photoName", source = "imageUrl")
    @Mapping(target = "typeOfTour", source = "tourType")
    @Mapping(target = "typeOfMealPlan", source = "hotelMealPlan")
    @Mapping(target = "typeOfTransfer", source = "transferType")
    @Mapping(target = "isHot", source = "isHot")
    @Mapping(target = "isAvailable", ignore = true)
    @Mapping(target = "defaultDurationDays", ignore = true)
    @Mapping(target = "vouchers", ignore = true)
    @Mapping(target = "routePath", ignore = true)
    @Mapping(target = "fixedStartDate", ignore = true)
    @Mapping(target = "fixedEndDate", ignore = true)
    Tour toEntity(TourDetailsDto tourDetailsDto);


    @Mapping(target = "id", ignore = true)
    @Mapping(target = "isAvailable", ignore = true)
    @Mapping(target = "vouchers", ignore = true)
    @Mapping(target = "routePath", ignore = true)
    @Mapping(target = "hotDiscountPercentage", expression = "java(dto.getHot() ? dto.getHotDiscountPercentage() : null)")
    @Mapping(target = "fixedStartDate", expression = "java(dto.getHot() ? dto.getFixedStartDate() : null)")
    @Mapping(target = "fixedEndDate", expression = "java(dto.getHot() ? dto.getFixedEndDate() : null)")
    Tour toEntity(TourCreateDto dto);




    @Mapping(target = "hasVouchers", expression = "java(tour.getVouchers() != null && !tour.getVouchers().isEmpty())")
    @Mapping(target = "isAvailable", expression = "java(tour.isAvailable())")
    @Mapping(target = "createdAt", expression = "java(LocalDateTime.ofInstant(tour.getCreatedAt(), ZoneId.systemDefault()))")
    TourManagementDto toManagementDto(Tour tour);


}
