package com.epam.finaltask.mapper;


import com.epam.finaltask.dto.user.RegisterRequestDto;
import com.epam.finaltask.dto.user.UserProfileDto;
import com.epam.finaltask.dto.user.UserResponseDto;
import com.epam.finaltask.model.User;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", builder = @Builder(disableBuilder = true))
public interface UserMapper {


    @Mapping(target = "id", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "balance", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "vouchers", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    User toEntity(RegisterRequestDto registerRequestDto);

    @Mapping(target = "createdAt", expression = "java(user.getCreatedAt() == null ? null : java.time.LocalDateTime.ofInstant(user.getCreatedAt(), java.time.ZoneId.systemDefault()))")
    UserProfileDto toProfileDto(User user);

    @Mapping(target = "createdAt", expression = "java(user.getCreatedAt() == null ? null : java.time.LocalDateTime.ofInstant(user.getCreatedAt(), java.time.ZoneId.systemDefault()))")
    UserResponseDto toResponseDto(User user);


}
