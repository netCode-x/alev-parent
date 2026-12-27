package org.alev.erop.repository;

import org.alev.erop.entity.ProfileSkillEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProfileSkillRepository extends JpaRepository<ProfileSkillEntity, Long> {
    List<ProfileSkillEntity> findByProfileIdOrderBySortOrderAsc(Long profileId);
}