package org.alev.erop.service;

import com.fasterxml.jackson.core.type.TypeReference;
import lombok.RequiredArgsConstructor;
import org.alev.erop.dto.TagVO;
import org.alev.erop.entity.PostEntity;
import org.alev.erop.entity.TagEntity;
import org.alev.erop.repository.PostRepository;
import org.alev.erop.repository.TagRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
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
    private final CacheService cacheService;

    public List<TagVO> listWithCount() {
        List<TagVO> cached = cacheService.get(
                CacheKeys.TAGS,
                new TypeReference<List<TagVO>>() {}
        );
         if (cached != null){
             return cached;
         }

        List<TagEntity> allTags = tagRepository.findAll();
        Map<String, Long> countMap = new HashMap<>();

        List<PostEntity> publishedPosts = postRepository.findByStatus("PUBLISHED");
        for (PostEntity p : publishedPosts) {
            if (p.getTags() == null) {continue;}
            for (TagEntity t : p.getTags()) {
                countMap.merge(t.getName(), 1L, Long::sum);
            }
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

        cacheService.set(CacheKeys.TAGS, list, Duration.ofMinutes(10));
        return list;
    }
}