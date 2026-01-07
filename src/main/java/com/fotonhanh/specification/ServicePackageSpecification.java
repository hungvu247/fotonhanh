package com.fotonhanh.specification;

import com.fotonhanh.entity.ServicePackageEntity;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class ServicePackageSpecification {

    public static Specification<ServicePackageEntity> filter(
            String keyword,
            Long minPrice, Long maxPrice,
            Integer minDurationMinutes, Integer maxDurationMinutes,
            Integer minPhotos, Integer maxPhotos,
            Long businessProfileId
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (keyword != null && !keyword.isBlank()) {
                String kw = "%" + keyword.trim().toLowerCase() + "%";
                predicates.add(cb.like(cb.lower(root.get("name")), kw));
            }

            if (minPrice != null) predicates.add(cb.greaterThanOrEqualTo(root.get("price"), minPrice));
            if (maxPrice != null) predicates.add(cb.lessThanOrEqualTo(root.get("price"), maxPrice));
            if (minDurationMinutes != null) predicates.add(cb.greaterThanOrEqualTo(root.get("durationMinutes"), minDurationMinutes));
            if (maxDurationMinutes != null) predicates.add(cb.lessThanOrEqualTo(root.get("durationMinutes"), maxDurationMinutes));
            if (minPhotos != null) predicates.add(cb.greaterThanOrEqualTo(root.get("numberOfPhotos"), minPhotos));
            if (maxPhotos != null) predicates.add(cb.lessThanOrEqualTo(root.get("numberOfPhotos"), maxPhotos));


            if (businessProfileId != null) {
                predicates.add(cb.equal(root.get("typeServicePackage").get("businessProfile").get("userId"), businessProfileId));
            }


            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}