package org.alev.erop.service;

import com.fasterxml.jackson.core.type.TypeReference;
import lombok.RequiredArgsConstructor;
import org.alev.erop.dto.CategoryVO;
import org.alev.erop.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final CacheService cacheService;

    public List<CategoryVO> listEnabled() {
        List<CategoryVO> cached = cacheService.get(
                CacheKeys.CATEGORIES,
                new TypeReference<List<CategoryVO>>() {}
        );
        if (cached != null) return cached;

        List<CategoryVO> list = categoryRepository.findByEnabledTrueOrderBySortOrderAsc()
                .stream()
                .map(c -> new CategoryVO(
                        c.getId(),
                        c.getSlug(),
                        c.getName(),
                        c.getDescription(),
                        c.getIcon(),
                        c.getSortOrder()
                ))
                .toList();
        cacheService.set(CacheKeys.CATEGORIES, list, Duration.ofMinutes(10));
        return list;
    }
}