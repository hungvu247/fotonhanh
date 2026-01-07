package com.fotonhanh.specification;

import com.fotonhanh.entity.ProjectEntity;
import com.fotonhanh.model.ProjectSearchRequest;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Predicate;

import java.util.ArrayList;
import java.util.List;


public class ProjectSpecification {

    public static Specification<ProjectEntity> search(ProjectSearchRequest req,Long userId) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (userId != null) {
                predicates.add(cb.equal(root.get("businessProfile").get("userId"), userId));
            }

            if (req.getTitle() != null && !req.getTitle().isEmpty()) {
                predicates.add(cb.like(cb.lower(root.get("title")),
                        "%" + req.getTitle().toLowerCase() + "%"));
            }

            if (req.getDescription() != null && !req.getDescription().isEmpty()) {
                predicates.add(cb.like(cb.lower(root.get("description")),
                        "%" + req.getDescription().toLowerCase() + "%"));
            }

            if (req.getLocation() != null && !req.getLocation().isEmpty()) {
                predicates.add(cb.like(cb.lower(root.get("location")),
                        "%" + req.getLocation().toLowerCase() + "%"));
            }

            if (req.getBusinessProfileId() != null) {
                predicates.add(cb.equal(root.get("businessProfile").get("id"),
                        req.getBusinessProfileId()));
            }

            if (req.getProjectDate() != null) {
                predicates.add(cb.equal(root.get("projectDate"), req.getProjectDate()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

}
