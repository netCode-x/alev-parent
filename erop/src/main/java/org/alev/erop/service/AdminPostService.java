package org.alev.erop.service;

import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.alev.erop.dto.PageResult;
import org.alev.erop.dto.PostCardVO;
import org.alev.erop.dto.PostDetailVO;
import org.alev.erop.dto.PostSaveRequest;
import org.alev.erop.entity.CategoryEntity;
import org.alev.erop.entity.PostEntity;
import org.alev.erop.entity.TagEntity;
import org.alev.erop.mapper.PostStructMapper;
import org.alev.erop.repository.CategoryRepository;
import org.alev.erop.repository.PostRepository;
import org.alev.erop.repository.TagRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AdminPostService {

    private final PostRepository postRepository;
    private final TagRepository tagRepository;
    private final CategoryRepository categoryRepository;
    private final PostStructMapper postMapper;
    private final MarkdownService markdownService;
    private final PostService postService;

    public PageResult<PostCardVO> listAll(String keyword, int page, int pageSize) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(pageSize, 1), 50);

        Pageable pageable = PageRequest.of(
                safePage - 1,
                safeSize,
                Sort.by(Sort.Direction.DESC, "updatedAt")
        );

        Specification<PostEntity> spec = (root, query, cb) -> {
            if (keyword == null || keyword.isBlank()) return cb.conjunction();
            String like = "%" + keyword.trim().toLowerCase() + "%";
            return cb.or(
                    cb.like(cb.lower(root.get("title")), like),
                    cb.like(cb.lower(root.get("summary")), like)
            );
        };

        Page<PostEntity> result = postRepository.findAll(spec, pageable);
        List<PostCardVO> list = result.getContent().stream()
                .map(postMapper::toCard)
                .toList();

        return new PageResult<>(
                list,
                result.getTotalElements(),
                safePage,
                safeSize,
                result.getTotalPages()
        );
    }

    public PostDetailVO getById(Long id) {
        PostEntity post = postRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "文章不存在"));
        return postMapper.toDetail(post);
    }

    public PostDetailVO create(PostSaveRequest req) {
        if (postRepository.findBySlug(req.slug()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "slug 已存在");
        }

        PostEntity post = new PostEntity();
        applyRequest(post, req);
        post.setCreatedAt(LocalDateTime.now());
        post.setUpdatedAt(LocalDateTime.now());

        PostEntity saved = postRepository.save(post);
        postService.evictAllCaches();
        return postMapper.toDetail(saved);
    }

    public PostDetailVO update(Long id, PostSaveRequest req) {
        PostEntity post = postRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "文章不存在"));

        if (!post.getSlug().equals(req.slug())
                && postRepository.findBySlug(req.slug()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "slug 已存在");
        }

        applyRequest(post, req);
        PostEntity saved = postRepository.save(post);
        postService.evictAllCaches();
        return postMapper.toDetail(saved);
    }

    public void delete(Long id) {
        PostEntity post = postRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "文章不存在"));
        postRepository.delete(post);
        postService.evictAllCaches();
    }

    private void applyRequest(PostEntity post, PostSaveRequest req) {
        post.setSlug(req.slug().trim());
        post.setTitle(req.title().trim());
        post.setContent(req.content());
        post.setCoverUrl(req.coverUrl());

        String summary = req.summary();
        if (summary == null || summary.isBlank()) {
            summary = markdownService.buildSummary(req.content(), 120);
        }
        post.setSummary(summary);
        post.setReadingTime(markdownService.estimateReadingTime(req.content()));

        String status = req.status() == null || req.status().isBlank()
                ? "PUBLISHED"
                : req.status().trim().toUpperCase();
        post.setStatus(status);
        if ("PUBLISHED".equals(status) && post.getPublishedAt() == null) {
            post.setPublishedAt(LocalDateTime.now());
        }

        if (req.featured() != null) post.setFeatured(req.featured());
        if (req.pinned() != null) post.setPinned(req.pinned());

        if (req.categorySlug() != null && !req.categorySlug().isBlank()) {
            CategoryEntity category = categoryRepository.findBySlug(req.categorySlug().trim())
                    .orElse(null);
            post.setCategory(category);
        } else {
            post.setCategory(null);
        }

        List<TagEntity> tagEntities = new ArrayList<>();
        if (req.tags() != null) {
            for (String raw : req.tags()) {
                if (raw == null || raw.isBlank()) continue;
                String name = raw.trim();
                TagEntity tag = tagRepository.findByName(name)
                        .orElseGet(() -> {
                            TagEntity t = new TagEntity();
                            t.setName(name);
                            t.setSlug(name.toLowerCase().replaceAll("\\s+", "-"));
                            return tagRepository.save(t);
                        });
                tagEntities.add(tag);
            }
        }

        // Hibernate 托管集合应原地修改，保证 @OrderColumn sort_order 正常更新
        post.getTags().clear();
        post.getTags().addAll(tagEntities);
    }
}