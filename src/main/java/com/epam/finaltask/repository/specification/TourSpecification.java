package com.epam.finaltask.repository.specification;

import com.epam.finaltask.dto.tour.TourFilterDto;
import com.epam.finaltask.model.Tour;
import jakarta.persistence.criteria.Predicate;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;


@NoArgsConstructor
public final class TourSpecification {


    public static Specification<Tour> availableWithFilter(TourFilterDto filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.isTrue(root.get("isAvailable")));

            if (filter != null) {
                if (filter.getCountry() != null) {
                    predicates.add(cb.equal(root.get("country"), filter.getCountry()));
                }
                if (filter.getTourType() != null) {
                    predicates.add(cb.equal(root.get("typeOfTour"), filter.getTourType()));
                }
                if (filter.getHotelMealPlan() != null) {
                    predicates.add(cb.equal(root.get("typeOfMealPlan"), filter.getHotelMealPlan()));
                }
                if (filter.getHotelRating() != null) {
                    predicates.add(cb.equal(root.get("hotelRating"), filter.getHotelRating()));
                }
                if (filter.getTransferType() != null) {
                    predicates.add(cb.equal(root.get("typeOfTransfer"), filter.getTransferType()));
                }
                if (filter.getMaxPrice() != null) {
                    predicates.add(cb.lessThanOrEqualTo(root.get("pricePerNight"), filter.getMaxPrice()));
                }
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
