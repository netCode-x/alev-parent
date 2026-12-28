package org.alev.erop.service;

import lombok.RequiredArgsConstructor;
import org.alev.erop.dto.TagVO;
import org.alev.erop.entity.TagEntity;
import org.alev.erop.repository.PostRepository;
import org.alev.erop.repository.TagRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TagService {

    private final TagRepository tagRepository;
    private final PostRepository postRepository;

    // ===== 手写 TTL 缓存（若你已有自己的 cache 组件，保留你的即可，只替换 listWithCount 方法体） =====
    private volatile List<TagVO> cached;
    private volatile long cachedAt;
    private static final long CACHE_TTL_MS = 60_000L;

    public List<TagVO> listWithCount() {
        long now = System.currentTimeMillis();
        List<TagVO> snapshot = cached;
        if (snapshot != null && now - cachedAt < CACHE_TTL_MS) {
            return snapshot;
        }

        List<TagEntity> allTags = tagRepository.findAll();

        // 一次 group by 拿统计结果，避免把全部已发布文章 + tags 加载进内存
        Map<String, Long> countMap = new HashMap<>();
        for (Object[] row : postRepository.countPublishedByTagName()) {
            String tagName = (String) row[0];
            Long count = ((Number) row[1]).longValue();
            countMap.put(tagName, count);
        }

        List<TagVO> list = allTags.stream()
                .map(t -> new TagVO(
                        t.getId(),
                        t.getName(),
                        t.getSlug(),
                        countMap.getOrDefault(t.getName(), 0L)
                ))
                .sorted(Comparator.comparingLong(TagVO::postCount).reversed())
                .toList();

        cached = list;
        cachedAt = now;
        return list;
    }

    /** 标签变更 / 文章发布、下架、删除、改标签时调用，清理缓存 */
    public void evictCache() {
        cached = null;
        cachedAt = 0L;
    }
}