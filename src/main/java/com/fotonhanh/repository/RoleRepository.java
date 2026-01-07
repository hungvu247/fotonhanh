package com.fotonhanh.repository;

import com.fotonhanh.entity.RoleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.Optional;
import java.util.Set;

@Repository
public interface RoleRepository extends JpaRepository<RoleEntity, Long> {
    Optional<RoleEntity> findByName(String name);

    RoleEntity getByName(String name);

    Set<RoleEntity> findByNameIn(Collection<String> names);


}