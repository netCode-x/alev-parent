package org.alev.erop.service;

import com.fasterxml.jackson.core.type.TypeReference;
import lombok.RequiredArgsConstructor;
import org.alev.erop.dto.FeatureSlideVO;
import org.alev.erop.repository.FeatureSlideRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FeatureSlideService {

    private final FeatureSlideRepository slideRepository;
    private final CacheService cacheService;

    public List<FeatureSlideVO> listEnabled() {
        List<FeatureSlideVO> cached = cacheService.get(
                CacheKeys.SLIDES,
                new TypeReference<List<FeatureSlideVO>>() {}
        );
        if (cached != null) return cached;

        List<FeatureSlideVO> list = slideRepository.findByEnabledTrueOrderBySortOrderAsc()
                .stream()
                .map(s -> new FeatureSlideVO(
                        s.getId(),
                        s.getBadge(),
                        s.getShortLabel(),
                        s.getTitle(),
                        s.getDescription(),
                        s.getLinkUrl()
                ))
                .toList();
        cacheService.set(CacheKeys.SLIDES, list, Duration.ofMinutes(30));
        return list;
    }
}