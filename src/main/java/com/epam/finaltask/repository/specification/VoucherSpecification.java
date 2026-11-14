package com.epam.finaltask.repository.specification;

import com.epam.finaltask.dto.VoucherFilterDto;
import com.epam.finaltask.model.Voucher;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class VoucherSpecification {

    private VoucherSpecification() {
    }

    public static Specification<Voucher> withFilter(VoucherFilterDto filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filter != null && filter.getStatus() != null) {
                predicates.add(cb.equal(root.get("status"), filter.getStatus()));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
