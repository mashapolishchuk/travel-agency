package com.epam.finaltask.mapper;


import com.epam.finaltask.config.WktParser;
import com.epam.finaltask.dto.tour.TourCreateDto;
import com.epam.finaltask.dto.tour.TourDetailsDto;
import com.epam.finaltask.dto.tour.TourManagementDto;
import com.epam.finaltask.dto.tour.TourResponseDto;
import com.epam.finaltask.model.Tour;
import com.epam.finaltask.dto.tour.TourManagementRequestDto;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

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
    @Mapping(target = "isHot", source = "hot")
    @Mapping(target = "isAvailable", source = "available")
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
    @Mapping(target = "reviews", ignore = true)
    @Mapping(target = "routePath", ignore = true)
    @Mapping(target = "fixedStartDate", ignore = true)
    @Mapping(target = "fixedEndDate", ignore = true)
    Tour toEntity(TourDetailsDto tourDetailsDto);


    @Mapping(target = "id", ignore = true)
    @Mapping(target = "isAvailable", ignore = true)
    @Mapping(target = "vouchers", ignore = true)
    @Mapping(target = "reviews", ignore = true)
    @Mapping(target = "routePath", ignore = true)
    @Mapping(target = "hotDiscountPercentage", expression = "java(dto.getIsHot() ? dto.getHotDiscountPercentage() : null)")
    @Mapping(target = "fixedStartDate", expression = "java(dto.getIsHot() ? dto.getFixedStartDate() : null)")
    @Mapping(target = "fixedEndDate", expression = "java(dto.getIsHot() ? dto.getFixedEndDate() : null)")
    Tour toEntity(TourCreateDto dto);




    @Mapping(target = "hasVouchers", expression = "java(tour.getVouchers() != null && !tour.getVouchers().isEmpty())")
    @Mapping(target = "isAvailable", expression = "java(tour.isAvailable())")
    @Mapping(target = "createdAt", expression = "java(LocalDateTime.ofInstant(tour.getCreatedAt(), ZoneId.systemDefault()))")
    @Mapping(target = "hot", expression = "java(tour.isHot())")
    TourManagementDto toManagementDto(Tour tour);



    @Mapping(target = "hasVouchers", source = "hasVouchers")
    @Mapping(target = "isAvailable", expression = "java(tour.isAvailable())")
    @Mapping(target = "createdAt", expression = "java(LocalDateTime.ofInstant(tour.getCreatedAt(), ZoneId.systemDefault()))")
    @Mapping(target = "hot", expression = "java(tour.isHot())")
    TourManagementDto toManagementDto(Tour tour, boolean hasVouchers);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "title")
    @Mapping(target = "photoName")
    void updateBasicInfo(TourManagementRequestDto dto, @MappingTarget Tour tour);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "description")
    @Mapping(target = "pricePerNight")
    @Mapping(target = "defaultDurationDays")
    @Mapping(target = "maxAmountOfPeople")
    @Mapping(target = "country")
    @Mapping(target = "typeOfTour")
    @Mapping(target = "typeOfTransfer")
    @Mapping(target = "typeOfMealPlan")
    @Mapping(target = "hotelRating")
    @Mapping(target = "hot", expression = "java(Boolean.TRUE.equals(dto.getHot()))")
    @Mapping(target = "hotDiscountPercentage", expression = "java(Boolean.TRUE.equals(dto.getHot()) ? dto.getHotDiscountPercentage() : null)")
    @Mapping(target = "fixedStartDate", expression = "java(Boolean.TRUE.equals(dto.getHot()) ? dto.getFixedStartDate() : null)")
    @Mapping(target = "fixedEndDate", expression = "java(Boolean.TRUE.equals(dto.getHot()) ? dto.getFixedEndDate() : null)")
    void updateDetails(TourManagementRequestDto dto, @MappingTarget Tour tour);


}
