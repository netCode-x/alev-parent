package org.alev.erop.service;

import com.fasterxml.jackson.core.type.TypeReference;
import lombok.RequiredArgsConstructor;
import org.alev.erop.dto.CommentCreateRequest;
import org.alev.erop.dto.LatestCommentVO;
import org.alev.erop.entity.CommentEntity;
import org.alev.erop.entity.PostEntity;
import org.alev.erop.repository.CommentRepository;
import org.alev.erop.repository.PostRepository;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CommentService {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final CacheService cacheService;
    private final ObjectProvider<JavaMailSender> mailSenderProvider;

    @Value("${app.notify.email:}")
    private String notifyEmail;

    public List<LatestCommentVO> latest(int limit) {
        int safeLimit = Math.min(Math.max(limit, 1), 20);
        String cacheKey = CacheKeys.COMMENTS_LATEST + safeLimit;

        List<LatestCommentVO> cached = cacheService.get(
                cacheKey,
                new TypeReference<List<LatestCommentVO>>() {}
        );
        if (cached != null) return cached;

        List<LatestCommentVO> list = commentRepository
                .findLatestApproved(PageRequest.of(0, safeLimit))
                .stream()
                .map(this::toVO)
                .toList();
        cacheService.set(cacheKey, list, Duration.ofMinutes(1));
        return list;
    }

    @Transactional
    public LatestCommentVO create(CommentCreateRequest req) {
        PostEntity post = postRepository.findBySlugAndStatus(req.postSlug(), "PUBLISHED")
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "文章不存在"));

        CommentEntity entity = new CommentEntity();
        entity.setPost(post);
        entity.setAuthor(req.author());
        entity.setEmail(req.email());
        entity.setWebsite(req.website());
        entity.setContent(req.content());
        entity.setStatus("APPROVED");

        if (req.parentId() != null) {
            CommentEntity parent = commentRepository.findById(req.parentId()).orElse(null);
            entity.setParent(parent);
        }

        entity = commentRepository.save(entity);
        postRepository.incrementCommentCount(post.getId());

        cacheService.deleteByPrefix(CacheKeys.COMMENTS_LATEST);
        cacheService.delete(CacheKeys.POST_DETAIL + post.getSlug());
        cacheService.deleteByPrefix(CacheKeys.POST_LIST);

        sendNotifyMail(entity, post);
        return toVO(entity);
    }

    private void sendNotifyMail(CommentEntity c, PostEntity post) {
        if (notifyEmail == null || notifyEmail.isBlank()) return;
        JavaMailSender sender = mailSenderProvider.getIfAvailable();
        if (sender == null) return;
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setTo(notifyEmail);
            msg.setSubject("博客有新评论：" + post.getTitle());
            msg.setText("来自 " + c.getAuthor() + " 的评论：\n\n" + c.getContent());
            sender.send(msg);
        } catch (Exception ignored) {
        }
    }

    private LatestCommentVO toVO(CommentEntity c) {
        return new LatestCommentVO(
                c.getId(),
                c.getAuthor(),
                c.getAvatarUrl(),
                c.getAvatarBg(),
                c.getAvatarIcon(),
                c.getContent(),
                c.getCreatedAt() == null ? "" : c.getCreatedAt().format(TIME_FMT),
                c.getPost() == null ? null : c.getPost().getSlug(),
                c.getPost() == null ? null : c.getPost().getTitle()
        );
    }
}