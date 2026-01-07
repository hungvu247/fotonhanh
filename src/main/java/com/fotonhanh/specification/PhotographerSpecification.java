package com.fotonhanh.specification;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;


public class PhotographerSpecification {
//    public static Specification<PhotographerProfileEntity> filter(
//            String portfolioIntro,
//            Date verifiedDate,
//            Double rating,
//            String province,
//            String district,
//            Boolean isVerified ,
//            String imageId,
//            String linkSocial,
//
//            Date createdAt,
//            Date updatedAt,
//            String createdBy,
//            String updatedBy
//    ) {
//        return (root, query, cb) -> {
//            List<Predicate> predicates = new ArrayList<>();
//            if (portfolioIntro != null && !portfolioIntro.isBlank() && !portfolioIntro.equals("")) {
//                predicates.add(cb.like(cb.lower(root.get("studioName")), "%" + portfolioIntro.toLowerCase() + "%"));
//            }
//
//            if (isVerified != null && isVerified == true) {
//                predicates.add(cb.equal(root.get("isVerified"), isVerified));
//            }
//
//            if (rating != null && rating > 0 && rating != 1) {
//                predicates.add(cb.greaterThanOrEqualTo(root.get("rating"), rating));
//            }
//
//            if (province != null && !province.isBlank()  && !province.equals("")) {
//                predicates.add(cb.like(cb.lower(root.get("address")), "%" + province.toLowerCase() + "%"));
//            }
//
//            if (district != null && !district.isBlank() && !district.equals("")) {
//                predicates.add(cb.like(cb.lower(root.get("address")), "%" + district.toLowerCase() + "%"));
//            }
//
//            return cb.and(predicates.toArray(new Predicate[0]));
//        };
//    }
}
