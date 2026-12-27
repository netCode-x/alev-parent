package org.alev.erop.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "feature_slides")
@Getter
@Setter
@NoArgsConstructor
public class FeatureSlideEntity {

    /** 轮播主键 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 英文角标，如 CLOUD BASE */
    @Column(nullable = false, length = 40)
    private String badge;

    /** 短标签，如 云计算底座 */
    @Column(name = "short_label", nullable = false, length = 40)
    private String shortLabel;

    /** 轮播标题 */
    @Column(nullable = false, length = 120)
    private String title;

    /** 轮播描述 */
    @Column(nullable = false, length = 600)
    private String description;

    /** 可选跳转链接 */
    @Column(name = "link_url", length = 500)
    private String linkUrl;

    /** 排序号 */
    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder = 0;

    /** 是否启用 */
    @Column(nullable = false)
    private Boolean enabled = true;

    /** 创建时间 */
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}