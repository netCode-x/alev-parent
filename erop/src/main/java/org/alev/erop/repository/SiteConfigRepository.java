package org.alev.erop.repository;

import org.alev.erop.entity.SiteConfigEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SiteConfigRepository extends JpaRepository<SiteConfigEntity, Long> {
}