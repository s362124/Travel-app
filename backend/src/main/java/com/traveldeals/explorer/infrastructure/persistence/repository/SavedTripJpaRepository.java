package com.traveldeals.explorer.infrastructure.persistence.repository;

import com.traveldeals.explorer.infrastructure.persistence.entity.SavedTripEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SavedTripJpaRepository extends JpaRepository<SavedTripEntity, Long> {

    List<SavedTripEntity> findAllByOrderByCreatedAtDesc();
}
