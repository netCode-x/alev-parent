package org.alev.erop.repository;

import org.alev.erop.entity.FeatureSlideEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FeatureSlideRepository extends JpaRepository<FeatureSlideEntity, Long> {
    List<FeatureSlideEntity> findByEnabledTrueOrderBySortOrderAsc();
}