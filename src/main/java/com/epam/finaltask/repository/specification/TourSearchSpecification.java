package com.epam.finaltask.repository.specification;


import com.epam.finaltask.model.Tour;
import com.epam.finaltask.model.enums.CountryType;
import jakarta.persistence.criteria.Predicate;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@NoArgsConstructor
public final class TourSearchSpecification {

    // matchedCountries рахується сервісом за локалізованими назвами країн (поточна мова), бо колонка є PostgreSQL enum
    public static Specification<Tour> withFilter(String search, Collection<CountryType> matchedCountries) {
        return (root, query, cb) -> {
            if (search == null || search.isBlank()) {
                return cb.conjunction();
            }
            String pattern = "%" + search.trim().toLowerCase() + "%";

            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.like(cb.lower(root.get("title")), pattern));
            predicates.add(cb.like(cb.lower(root.get("description")), pattern));
            if (matchedCountries != null && !matchedCountries.isEmpty()) {
                predicates.add(root.get("country").in(matchedCountries));
            }
            return cb.or(predicates.toArray(new Predicate[0]));
        };
    }
}
