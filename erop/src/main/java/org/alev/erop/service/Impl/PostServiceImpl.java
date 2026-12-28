package org.alev.erop.service.Impl;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.alev.erop.dto.PageResult;
import org.alev.erop.dto.PostCardVO;
import org.alev.erop.dto.PostDetailVO;
import org.alev.erop.entity.PostEntity;
import org.alev.erop.entity.TagEntity;
import org.alev.erop.mapper.PostStructMapper;
import org.alev.erop.repository.PostRepository;
import org.alev.erop.service.PostService;
import org.alev.erop.utils.BusinessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PostServiceImpl implements PostService {

    private static final String STATUS_PUBLISHED = "PUBLISHED";
    private static final long VIEW_DEDUP_WINDOW_MS = 5 * 60 * 1000L;

    private final Map<String, Long> viewDedup = new ConcurrentHashMap<>();

    private final PostRepository postRepository;
    private final PostStructMapper mapper;

    @Override
    public PageResult<PostCardVO> listPublished(String keyword, String tag, int page, int pageSize) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.max(Math.min(pageSize, 50), 1);

        Pageable pageable = PageRequest.of(
                safePage - 1,
                safeSize,
                Sort.by(Sort.Direction.DESC, "pinned")
                        .and(Sort.by(Sort.Direction.DESC, "publishedAt"))
        );

        Specification<PostEntity> spec = buildPublishedSpec(keyword, tag);
        Page<PostEntity> result = postRepository.findAll(spec, pageable);

        List<PostCardVO> cards = mapper.toCards(result.getContent());
        long total = result.getTotalElements();
        int totalPages = (int) ((total + safeSize - 1) / safeSize);

        return PageResult.of(cards, total, safePage, safeSize, totalPages);
    }

    private Specification<PostEntity> buildPublishedSpec(String keyword, String tag) {
        return (root, query, cb) -> {
            query.distinct(true);

            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("status"), STATUS_PUBLISHED));

            if (StringUtils.hasText(keyword)) {
                String like = "%" + keyword.trim() + "%";
                predicates.add(cb.or(
                        cb.like(root.get("title"), like),
                        cb.like(root.get("summary"), like)
                ));
            }

            if (StringUtils.hasText(tag)) {
                Join<PostEntity, TagEntity> tagJoin = root.join("tags", JoinType.INNER);
                String t = tag.trim();
                predicates.add(cb.or(
                        cb.equal(tagJoin.get("slug"), t),
                        cb.equal(tagJoin.get("name"), t)
                ));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    @Override
    public PostDetailVO getDetailBySlug(String slug) {
        PostEntity post = postRepository
                .findBySlugAndStatus(slug, STATUS_PUBLISHED)
                .orElseThrow(() -> new BusinessException(404, "文章不存在或未发布"));
        return mapper.toDetail(post);
    }

    @Override
    @Transactional
    public void increaseViews(String slug, String ip) {
        String safeIp = (ip == null || ip.isBlank()) ? "unknown" : ip;
        String key = slug + "|" + safeIp;
        long now = System.currentTimeMillis();

        Long last = viewDedup.get(key);
        if (last != null && now - last < VIEW_DEDUP_WINDOW_MS) {
            return;
        }
        viewDedup.put(key, now);

        postRepository.incrementViews(slug);

        if (viewDedup.size() > 10_000) {
            viewDedup.entrySet().removeIf(e -> now - e.getValue() >= VIEW_DEDUP_WINDOW_MS);
        }
    }

    @Override
    public List<PostCardVO> authorPicks(int limit) {
        int safeLimit = Math.max(Math.min(limit, 20), 1);
        Pageable pageable = PageRequest.of(0, safeLimit);
        List<PostEntity> posts = postRepository.findAuthorPicks(pageable);
        return mapper.toCards(posts);
    }

    @Override
    public List<PostCardVO> randomPicks(int limit) {
        int safeLimit = Math.max(Math.min(limit, 20), 1);
        List<Long> ids = postRepository.findRandomPublishedIds(safeLimit);
        if (ids.isEmpty()) {
            return List.of();
        }
        List<PostEntity> posts = postRepository.findByIdIn(ids);
        return mapper.toCards(posts);
    }

    @Override
    public List<PostCardVO> search(String q, int limit) {
        if (!StringUtils.hasText(q)) {
            return List.of();
        }
        int safeLimit = Math.max(Math.min(limit, 50), 1);
        Pageable pageable = PageRequest.of(0, safeLimit,
                Sort.by(Sort.Direction.DESC, "publishedAt"));

        Specification<PostEntity> spec = (root, query, cb) -> {
            String like = "%" + q.trim() + "%";
            return cb.and(
                    cb.equal(root.get("status"), STATUS_PUBLISHED),
                    cb.or(
                            cb.like(root.get("title"), like),
                            cb.like(root.get("summary"), like),
                            cb.like(root.get("content"), like)
                    )
            );
        };

        Page<PostEntity> result = postRepository.findAll(spec, pageable);
        return mapper.toCards(result.getContent());
    }
}