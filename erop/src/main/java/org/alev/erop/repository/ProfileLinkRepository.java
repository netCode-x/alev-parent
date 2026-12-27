package org.alev.erop.repository;

import org.alev.erop.entity.ProfileLinkEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProfileLinkRepository extends JpaRepository<ProfileLinkEntity, Long> {
    List<ProfileLinkEntity> findByProfileIdAndEnabledTrueOrderBySortOrderAsc(Long profileId);
}