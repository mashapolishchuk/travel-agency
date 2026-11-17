package com.epam.finaltask.repository.specification;

import com.epam.finaltask.dto.voucher.VoucherFilterDto;
import com.epam.finaltask.model.Voucher;
import jakarta.persistence.criteria.Predicate;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;


@NoArgsConstructor
public final class VoucherSpecification {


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
