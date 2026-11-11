package com.epam.finaltask.repository.specification;

import com.epam.finaltask.dto.TourFilterDto;
import com.epam.finaltask.model.Tour;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.lang.Nullable;

import java.util.ArrayList;
import java.util.List;

public class TourSpecification {

    public static Specification<Tour> build(TourFilterDto tourFilterDto){
        return new Specification<Tour>() {
            @Nullable
            @Override
            public Predicate toPredicate(Root<Tour> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) {
                List<Predicate> predicates = new ArrayList<>();

                if (tourFilterDto == null){
                    return criteriaBuilder.conjunction();
                }
                if (tourFilterDto.getCountry() != null){
                    predicates.add(criteriaBuilder.equal(root.get("country"), tourFilterDto.getCountry()));
                }

                if (tourFilterDto.getTourType() != null) {
                    predicates.add(criteriaBuilder.equal(root.get("typeOfTour"), tourFilterDto.getTourType()));
                }

                if (tourFilterDto.getHotelMealPlan() != null) {
                    predicates.add(criteriaBuilder.equal(root.get("typeOfMealPlan"), tourFilterDto.getHotelMealPlan()));
                }

                if (tourFilterDto.getHotelRating() != null) {
                    predicates.add(criteriaBuilder.equal(root.get("hotelRating"), tourFilterDto.getHotelRating()));
                }

                if (tourFilterDto.getTransferType() != null) {
                    predicates.add(criteriaBuilder.equal(root.get("typeOfTransfer"), tourFilterDto.getTransferType()));
                }

                if (tourFilterDto.getMaxPrice() != null) {
                    predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("pricePerNight"), tourFilterDto.getMaxPrice()));
                }
                return criteriaBuilder.and(predicates.toArray(predicates.toArray(new Predicate[0])));
            }
        };
    }
}
