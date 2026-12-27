package org.alev.erop.service;

import com.fasterxml.jackson.core.type.TypeReference;
import lombok.RequiredArgsConstructor;
import org.alev.erop.dto.SiteConfigVO;
import org.alev.erop.entity.SiteConfigEntity;
import org.alev.erop.repository.SiteConfigRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SiteConfigService {

    private static final DateTimeFormatter ISO_FMT = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final SiteConfigRepository repository;
    private final CacheService cacheService;

    public SiteConfigVO get() {
        SiteConfigVO cached = cacheService.get(CacheKeys.SITE_CONFIG, new TypeReference<SiteConfigVO>() {});
        if (cached != null) return cached;

        SiteConfigEntity e = repository.findById(1L).orElseGet(SiteConfigEntity::new);
        SiteConfigVO vo = new SiteConfigVO(
                e.getSiteName(),
                e.getLogoBadge(),
                e.getLogoUrl(),
                e.getStartDate() == null ? null : e.getStartDate().format(ISO_FMT),
                e.getNavHeight(),
                e.getIcp(),
                e.getPoweredBy(),
                e.getFooterBio(),
                e.getFooterAvatar(),
                e.getSeoTitle(),
                e.getSeoDescription()
        );
        cacheService.set(CacheKeys.SITE_CONFIG, vo, Duration.ofMinutes(30));
        return vo;
    }
}