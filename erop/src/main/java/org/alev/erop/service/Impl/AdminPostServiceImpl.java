package org.alev.erop.service.Impl;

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
import org.alev.erop.repository.AdminUserRepository;
import org.alev.erop.repository.CategoryRepository;
import org.alev.erop.repository.PostRepository;
import org.alev.erop.repository.TagRepository;
import org.alev.erop.security.LoginUser;
import org.alev.erop.security.SecurityUtils;
import org.alev.erop.service.AdminPostService;
import org.alev.erop.utils.BusinessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminPostServiceImpl implements AdminPostService {

    private final PostRepository postRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;
    private final AdminUserRepository adminUserRepository;
    private final PostStructMapper mapper;

    @Override
    public PageResult<PostCardVO> listAll(String keyword, int page, int pageSize) {
        LoginUser current = SecurityUtils.currentUser();

        int safePage = Math.max(page, 1);
        int safeSize = Math.max(pageSize, 1);

        Pageable pageable = PageRequest.of(
                safePage - 1,
                safeSize,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        Specification<PostEntity> spec = buildSpec(current, keyword);
        Page<PostEntity> result = postRepository.findAll(spec, pageable);

        List<PostCardVO> cards = mapper.toCards(result.getContent());
        long total = result.getTotalElements();
        int totalPages = (int) ((total + safeSize - 1) / safeSize);

        return PageResult.of(cards, total, safePage, safeSize, totalPages);
    }

    private Specification<PostEntity> buildSpec(LoginUser current, String keyword) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (!current.isAdmin()) {
                predicates.add(cb.equal(root.get("author").get("id"), current.userId()));
            }
            if (StringUtils.hasText(keyword)) {
                String like = "%" + keyword.trim() + "%";
                predicates.add(cb.or(
                        cb.like(root.get("title"), like),
                        cb.like(root.get("summary"), like)
                ));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    @Override
    public PostDetailVO getById(Long id) {
        PostEntity post = requireAccessible(id);
        return mapper.toDetail(post);
    }

    @Override
    @Transactional
    public PostDetailVO create(PostSaveRequest req) {
        Long userId = SecurityUtils.currentUserId();

        if (postRepository.findBySlug(req.slug()).isPresent()) {
            throw new BusinessException(400, "slug 已存在");
        }

        PostEntity post = new PostEntity();
        post.setAuthor(adminUserRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(401, "用户不存在")));

        applySaveRequest(post, req);
        postRepository.save(post);
        return mapper.toDetail(post);
    }

    @Override
    @Transactional
    public PostDetailVO update(Long id, PostSaveRequest req) {
        PostEntity post = requireAccessible(id);

        if (!post.getSlug().equals(req.slug())
                && postRepository.existsBySlugAndIdNot(req.slug(), id)) {
            throw new BusinessException(400, "slug 已存在");
        }

        applySaveRequest(post, req);
        postRepository.save(post);
        return mapper.toDetail(post);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        PostEntity post = requireAccessible(id);
        postRepository.delete(post);
    }

    private PostEntity requireAccessible(Long id) {
        PostEntity post = postRepository.findByIdWithRelations(id)
                .orElseThrow(() -> new BusinessException(404, "文章不存在"));

        LoginUser current = SecurityUtils.currentUser();
        if (!current.isAdmin()
                && (post.getAuthor() == null
                || !post.getAuthor().getId().equals(current.userId()))) {
            throw new BusinessException(403, "无权操作该文章");
        }
        return post;
    }

    private void applySaveRequest(PostEntity post, PostSaveRequest req) {
        post.setSlug(req.slug());
        post.setTitle(req.title());
        post.setSummary(req.summary());
        post.setContent(req.content());
        post.setCoverUrl(req.coverUrl());

        if (req.readingTime() != null && req.readingTime() > 0) {
            post.setReadingTime(req.readingTime());
        }
        if (StringUtils.hasText(req.status())) {
            post.setStatus(req.status());
        }
        if (req.featured() != null) {
            post.setFeatured(req.featured());
        }
        if (req.pinned() != null) {
            post.setPinned(req.pinned());
        }

        if (req.categoryId() != null) {
            CategoryEntity cat = categoryRepository.findById(req.categoryId())
                    .orElseThrow(() -> new BusinessException(400, "分类不存在"));
            post.setCategory(cat);
        } else {
            post.setCategory(null);
        }

        if (req.tagIds() != null && !req.tagIds().isEmpty()) {
            Set<Long> distinctIds = new LinkedHashSet<>(req.tagIds());
            List<TagEntity> found = tagRepository.findAllById(distinctIds);
            if (found.size() != distinctIds.size()) {
                throw new BusinessException(400, "存在无效的标签");
            }
            Map<Long, TagEntity> map = found.stream()
                    .collect(Collectors.toMap(TagEntity::getId, Function.identity()));

            List<TagEntity> ordered = distinctIds.stream()
                    .map(map::get)
                    .toList();
            post.setTags(new ArrayList<>(ordered));
        } else {
            post.setTags(new ArrayList<>());
        }

        if ("PUBLISHED".equals(post.getStatus()) && post.getPublishedAt() == null) {
            post.setPublishedAt(LocalDateTime.now());
        }
    }
}