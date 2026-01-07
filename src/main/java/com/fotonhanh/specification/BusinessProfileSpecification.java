package com.fotonhanh.specification;

import com.fotonhanh.entity.BusinessProfileEntity;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Predicate;


import java.util.ArrayList;
import java.util.List;

public class BusinessProfileSpecification {

    public static Specification<BusinessProfileEntity> filter(
            String studioName,
            String province,
            String district,
            String street,
            String licenseNumber,
            String linkSocial,
            String imageId
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (studioName != null && !studioName.isBlank() && !studioName.equals("")) {
                predicates.add(cb.like(cb.lower(root.get("studioName")), "%" + studioName.toLowerCase() + "%"));
            }

            if (licenseNumber != null && !licenseNumber.isBlank()&& !licenseNumber.equals("")) {
                predicates.add(cb.like(root.get("licenseNumber"), licenseNumber));
            }

            if (province != null && !province.isBlank()  && !province.equals("")) {
                predicates.add(cb.like(cb.lower(root.get("province")), "%" + province.toLowerCase() + "%"));
            }

            if (district != null && !district.isBlank() && !district.equals("")) {
                predicates.add(cb.like(cb.lower(root.get("district")), "%" + district.toLowerCase() + "%"));
            }
            if (street != null && !street.isBlank() && !street.equals("")) {
                predicates.add(cb.like(cb.lower(root.get("street")), "%" + street.toLowerCase() + "%"));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
