package org.alev.erop.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "categories")
@Getter
@Setter
@NoArgsConstructor
public class CategoryEntity {

    /** 分类主键 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 分类路由 slug，如 frontend */
    @Column(nullable = false, unique = true, length = 80)
    private String slug;

    /** 分类名称，如 前端开发 */
    @Column(nullable = false, length = 80)
    private String name;

    /** 分类描述 */
    @Column(length = 200)
    private String description;

    /** 分类图标 */
    @Column(length = 40)
    private String icon;

    /** 排序号，越小越靠前 */
    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder = 0;

    /** 是否启用 */
    @Column(nullable = false)
    private Boolean enabled = true;

    /** 创建时间 */
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}