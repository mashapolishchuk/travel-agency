package com.epam.finaltask.mapper;


import com.epam.finaltask.dto.voucher.AdminVoucherDto;
import com.epam.finaltask.dto.voucher.BookVoucherDto;
import com.epam.finaltask.dto.voucher.VoucherResponseDto;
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




    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "tour", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "finalPrice", ignore = true)
    Voucher toEntity(BookVoucherDto bookVoucherDto);


    @Mapping(target = "userFullName", expression = "java(voucher.getUser().getFirstName() + \" \" + voucher.getUser().getLastName())")
    @Mapping(target = "userEmail", source = "user.email")
    @Mapping(target = "tourId", source = "tour.id")
    @Mapping(target = "tourTitle", source = "tour.title")
    @Mapping(target = "createdAt", expression = "java(voucher.getCreatedAt() == null ? null : java.time.LocalDateTime.ofInstant(voucher.getCreatedAt(), java.time.ZoneId.systemDefault()))")
    AdminVoucherDto toAdminDto(Voucher voucher);



}
