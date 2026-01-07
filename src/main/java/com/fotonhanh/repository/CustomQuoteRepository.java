package com.fotonhanh.repository;

import com.fotonhanh.entity.CustomQuoteEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CustomQuoteRepository extends JpaRepository<CustomQuoteEntity, Long> {
    List<CustomQuoteEntity> findByRequest_Id(Long requestId);
}

