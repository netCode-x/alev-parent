package org.alev.erop.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "posts", indexes = {
        @Index(name = "idx_post_slug", columnList = "slug", unique = true),
        @Index(name = "idx_post_status_date", columnList = "status,published_at")
})
@Getter
@Setter
@NoArgsConstructor
public class PostEntity {

    /** 文章主键 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 文章路由标识，对应前端 /post/:slug */
    @Column(nullable = false, unique = true, length = 160)
    private String slug;

    /** 文章标题 */
    @Column(nullable = false, length = 200)
    private String title;

    /** 文章摘要，列表卡片展示 */
    @Column(nullable = false, length = 500)
    private String summary;

    /** Markdown 正文，仅详情接口返回 */
    @Lob
    @Column(nullable = false, columnDefinition = "LONGTEXT")
    private String content;

    /** 封面图 URL，可为空，前端会自动走 FALLBACK_COVERS 兜底 */
    @Column(name = "cover_url", length = 500)
    private String coverUrl;

    /** 预计阅读分钟数，PostCard 展示 */
    @Column(name = "reading_time", nullable = false)
    private Integer readingTime = 1;

    /** 阅读量，前端详情/卡片展示 */
    @Column(nullable = false)
    private Long views = 0L;

    /** 评论数冗余字段 */
    @Column(name = "comment_count", nullable = false)
    private Integer commentCount = 0;

    /** 文章状态：DRAFT / PUBLISHED / ARCHIVED */
    @Column(nullable = false, length = 20)
    private String status = "PUBLISHED";

    /** 是否作者推荐/精选 */
    @Column(name = "is_featured", nullable = false)
    private Boolean featured = false;

    /** 是否置顶 */
    @Column(name = "is_pinned", nullable = false)
    private Boolean pinned = false;

    /** 发布时间，前端 date 优先取它，为空则回退 createdAt */
    @Column(name = "published_at")
    private LocalDateTime publishedAt;

    /** 创建时间 */
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    /** 更新时间 */
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    /** 作者信息，可为空 */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id")
    private AdminUserEntity author;

    /** 所属分类，可为空，前端会用 tags[0] 兜底 */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private CategoryEntity category;

    /**
     * 标签列表，使用 List + @OrderColumn 保证 post_tags.sort_order 顺序；
     * 前端 PostCard 使用 post.tags[0] 作为分类兜底，因此顺序必须稳定。
     */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "post_tags",
            joinColumns = @JoinColumn(name = "post_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    @OrderColumn(name = "sort_order")
    private List<TagEntity> tags = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        if (createdAt == null) createdAt = now;
        if (updatedAt == null) updatedAt = now;
        if (publishedAt == null && "PUBLISHED".equals(status)) {
            publishedAt = now;
        }
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
}