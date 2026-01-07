package com.fotonhanh.specification;

import com.fotonhanh.entity.VoucherEntity;
import com.fotonhanh.model.voucher.VoucherFilterDTO;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Predicate;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

public class VoucherSpecification {

    public static Specification<VoucherEntity> getSpecification(VoucherFilterDTO filter, String username) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (StringUtils.hasText(filter.getKeyword())) {
                String keyword = "%" + filter.getKeyword().toLowerCase() + "%";
                Predicate codePredicate = cb.like(cb.lower(root.get("code")), keyword);
                Predicate descPredicate = cb.like(cb.lower(root.get("description")), keyword);

                predicates.add(cb.or(codePredicate, descPredicate));
            }

            if (filter.getStatus() != null) {
                predicates.add(cb.equal(root.get("status"), filter.getStatus()));
            }

            if (filter.getDiscountType() != null) {
                predicates.add(cb.equal(root.get("discountType"), filter.getDiscountType()));
            }
            if (filter.getFromDate() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("startDate"), filter.getFromDate()));
            }
            if (filter.getToDate() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("startDate"), filter.getToDate()));
            }
            predicates.add(cb.equal(root.get("createdBy"), username));
            query.orderBy(cb.desc(root.get("createdAt")));

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}