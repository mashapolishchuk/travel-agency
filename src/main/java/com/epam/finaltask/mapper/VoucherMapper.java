package com.epam.finaltask.mapper;


import com.epam.finaltask.dto.VoucherResponseDto;
import com.epam.finaltask.model.Voucher;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface VoucherMapper {

    @Mapping(target = "tourId", source = "tour.id")
    @Mapping(target = "createdAt", expression = "java(voucher.getCreatedAt() == null ? null : java.time.LocalDateTime.ofInstant(voucher.getCreatedAt(), java.time.ZoneId.systemDefault()))")
    @Mapping(target = "tourTitle", source = "tour.title")
    @Mapping(target = "tourImageUrl", source = "tour.photoName")
    VoucherResponseDto toDto(Voucher voucher);
}
