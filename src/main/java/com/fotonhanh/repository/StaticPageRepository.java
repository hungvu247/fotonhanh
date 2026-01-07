package com.fotonhanh.repository;

import com.fotonhanh.constant.StaticPageType;
import com.fotonhanh.entity.StaticPageEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StaticPageRepository extends JpaRepository<StaticPageEntity, Long> {
    Optional<StaticPageEntity> findByType(StaticPageType type);
}

