package org.alev.erop.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "profile")
@Getter
@Setter
@NoArgsConstructor
public class ProfileEntity {

    /** 单例主键固定为 1 */
    @Id
    private Long id = 1L;

    /** 作者姓名 */
    @Column(nullable = false, length = 80)
    private String name = "Alex";

    /** 头像 emoji 或 URL */
    @Column(nullable = false, length = 500)
    private String avatar = "🧑🏻‍💻";

    /** 职位/身份 */
    @Column(length = 120)
    private String title = "前端开发者";

    /** 关于我副标题 */
    @Column(length = 160)
    private String subtitle = "前端开发者 · React / TypeScript";

    /** 个人简介/Markdown 文本 */
    @Lob
    @Column(columnDefinition = "TEXT")
    private String bio;

    /** 更新时间 */
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
}