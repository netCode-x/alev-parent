package org.alev.erop.service;

import com.fasterxml.jackson.core.type.TypeReference;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.alev.erop.dto.PageResult;
import org.alev.erop.dto.PostCardVO;
import org.alev.erop.dto.PostDetailVO;
import org.alev.erop.entity.PostEntity;
import org.alev.erop.entity.TagEntity;
import org.alev.erop.mapper.PostStructMapper;
import org.alev.erop.repository.PostRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PostService {

    private final PostRepository postRepository;
    private final PostStructMapper postMapper;
    private final CacheService cacheService;

    public PageResult<PostCardVO> listPublished(String keyword, String tag, int page, int pageSize) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(pageSize, 1), 50);
        String kw = keyword == null ? "" : keyword.trim();
        String tg = tag == null ? "" : tag.trim();

        String cacheKey = CacheKeys.POST_LIST + kw + ":" + tg + ":" + safePage + ":" + safeSize;
        PageResult<PostCardVO> cached = cacheService.get(
                cacheKey,
                new TypeReference<PageResult<PostCardVO>>() {}
        );
        if (cached != null) return cached;

        Pageable pageable = PageRequest.of(
                safePage - 1,
                safeSize,
                Sort.by(Sort.Direction.DESC, "publishedAt")
        );

        Specification<PostEntity> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("status"), "PUBLISHED"));

            if (!tg.isBlank()) {
                Join<PostEntity, TagEntity> tagJoin = root.join("tags", JoinType.INNER);
                predicates.add(cb.equal(tagJoin.get("name"), tg));
                query.distinct(true);
            }

            if (!kw.isBlank()) {
                String like = "%" + kw.toLowerCase() + "%";
                Join<PostEntity, TagEntity> tagJoin = root.join("tags", JoinType.LEFT);
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("title")), like),
                        cb.like(cb.lower(root.get("summary")), like),
                        cb.like(cb.lower(tagJoin.get("name")), like)
                ));
                query.distinct(true);
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<PostEntity> result = postRepository.findAll(spec, pageable);
        List<PostCardVO> list = result.getContent().stream()
                .map(postMapper::toCard)
                .toList();

        PageResult<PostCardVO> vo = new PageResult<>(
                list,
                result.getTotalElements(),
                safePage,
                safeSize,
                result.getTotalPages()
        );
        cacheService.set(cacheKey, vo, Duration.ofMinutes(3));
        return vo;
    }

    public PostDetailVO getDetailBySlug(String slug) {
        String cacheKey = CacheKeys.POST_DETAIL + slug;
        PostDetailVO cached = cacheService.get(cacheKey, new TypeReference<PostDetailVO>() {});
        if (cached != null) return cached;

        PostEntity post = postRepository.findBySlugAndStatus(slug, "PUBLISHED")
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "文章不存在"
                ));

        PostDetailVO vo = postMapper.toDetail(post);
        cacheService.set(cacheKey, vo, Duration.ofMinutes(20));
        return vo;
    }

    public List<PostCardVO> authorPicks(int limit) {
        int safeLimit = Math.min(Math.max(limit, 1), 20);
        String cacheKey = CacheKeys.AUTHOR_PICKS + safeLimit;

        List<PostCardVO> cached = cacheService.get(
                cacheKey,
                new TypeReference<List<PostCardVO>>() {}
        );
        if (cached != null) return cached;

        List<PostCardVO> list = postRepository.findAuthorPicks(PageRequest.of(0, safeLimit))
                .stream()
                .map(postMapper::toCard)
                .toList();
        cacheService.set(cacheKey, list, Duration.ofMinutes(5));
        return list;
    }

    public List<PostCardVO> randomPicks(int limit) {
        int safeLimit = Math.min(Math.max(limit, 1), 20);
        return postRepository.findRandomPicks(safeLimit)
                .stream()
                .map(postMapper::toCard)
                .toList();
    }

    public List<PostCardVO> search(String q, int limit) {
        int safeLimit = Math.min(Math.max(limit, 1), 50);
        String kw = q == null ? "" : q.trim();

        if (kw.isBlank()) {
            return postRepository.findRandomPicks(safeLimit)
                    .stream()
                    .map(postMapper::toCard)
                    .toList();
        }

        Specification<PostEntity> spec = (root, query, cb) -> {
            String like = "%" + kw.toLowerCase() + "%";
            Join<PostEntity, TagEntity> tagJoin = root.join("tags", JoinType.LEFT);
            query.distinct(true);
            return cb.and(
                    cb.equal(root.get("status"), "PUBLISHED"),
                    cb.or(
                            cb.like(cb.lower(root.get("title")), like),
                            cb.like(cb.lower(root.get("summary")), like),
                            cb.like(cb.lower(root.get("content")), like),
                            cb.like(cb.lower(tagJoin.get("name")), like)
                    )
            );
        };

        Pageable pageable = PageRequest.of(0, safeLimit, Sort.by(Sort.Direction.DESC, "publishedAt"));
        return postRepository.findAll(spec, pageable)
                .getContent()
                .stream()
                .map(postMapper::toCard)
                .toList();
    }

    @Transactional
    public void increaseViews(String slug, String clientIp) {
        String dedupKey = CacheKeys.VIEW_DEDUP + slug + ":" + (clientIp == null ? "unknown" : clientIp);
        boolean shouldIncrease = cacheService.setIfAbsent(dedupKey, "1", Duration.ofMinutes(10));
        if (!shouldIncrease) return;

        postRepository.incrementViews(slug);
        cacheService.delete(CacheKeys.POST_DETAIL + slug);
        cacheService.deleteByPrefix(CacheKeys.POST_LIST);
    }

    public void evictAllCaches() {
        cacheService.deleteByPrefix("blog:");
    }
}