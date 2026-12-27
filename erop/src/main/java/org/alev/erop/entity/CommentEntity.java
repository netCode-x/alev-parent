package org.alev.erop.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "comments", indexes = {
        @Index(name = "idx_comment_post", columnList = "post_id"),
        @Index(name = "idx_comment_created", columnList = "created_at")
})
@Getter
@Setter
@NoArgsConstructor
public class CommentEntity {

    /** 评论主键 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 评论者昵称 */
    @Column(nullable = false, length = 80)
    private String author;

    /** 邮箱，不对外返回 */
    @Column(length = 120)
    private String email;

    /** 个人站点 */
    @Column(length = 300)
    private String website;

    /** 头像 URL */
    @Column(name = "avatar_url", length = 500)
    private String avatarUrl;

    /** 头像底色，兼容前端 mock 视觉设计 */
    @Column(name = "avatar_bg", length = 20)
    private String avatarBg = "#dbeafe";

    /** 头像 emoji，兼容前端 mock 视觉设计 */
    @Column(name = "avatar_icon", length = 40)
    private String avatarIcon = "🧑🏻‍💻";

    /** 评论内容 */
    @Column(nullable = false, length = 1000)
    private String content;

    /** 审核状态：PENDING / APPROVED / REJECTED */
    @Column(nullable = false, length = 20)
    private String status = "APPROVED";

    /** 所属文章 */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "post_id")
    private PostEntity post;

    /** 父评论，支持楼中楼 */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private CommentEntity parent;

    /** 评论时间 */
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}