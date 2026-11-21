package com.epam.finaltask.mapper;

import com.epam.finaltask.dto.review.ReviewResponseDto;
import com.epam.finaltask.model.Review;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ReviewMapper {

    @Mapping(target = "authorName", expression = "java(review.getUser().getFirstName() + \" \" + review.getUser().getLastName())")
    @Mapping(target = "createdAt", expression = "java(review.getCreatedAt() == null ? null : java.time.LocalDateTime.ofInstant(review.getCreatedAt(), java.time.ZoneId.systemDefault()))")
    ReviewResponseDto toDto(Review review);
}
