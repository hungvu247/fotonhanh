package com.fotonhanh.repository;

import com.fotonhanh.entity.FaqEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FaqRepository extends JpaRepository<FaqEntity, Long> {
    List<FaqEntity> findByActiveTrueOrderByDisplayOrderAsc();
}

