package org.alev.erop.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "site_config")
@Getter
@Setter
@NoArgsConstructor
public class SiteConfigEntity {

    /** 单例主键固定为 1 */
    @Id
    private Long id = 1L;

    /** 站点名称/Logo 文案 */
    @Column(name = "site_name", nullable = false, length = 80)
    private String siteName = "ALEX.DEV";

    /** Logo 徽章字符 */
    @Column(name = "logo_badge", nullable = false, length = 20)
    private String logoBadge = "A";

    /** Logo 图片 URL，可选 */
    @Column(name = "logo_url", length = 500)
    private String logoUrl;

    /** 站点开始运行时间，用于计算运行天数 */
    @Column(name = "start_date", nullable = false)
    private LocalDateTime startDate = LocalDateTime.of(2019, 1, 15, 0, 0);

    /** 导航栏高度，注入 CSS 变量 --nav-height */
    @Column(name = "nav_height", nullable = false)
    private Integer navHeight = 64;

    /** ICP 备案号 */
    @Column(length = 120)
    private String icp = "豫ICP备2020031040号-1";

    /** 底部开源声明 */
    @Column(name = "powered_by", length = 160)
    private String poweredBy = "基于开源项目 ThriveX 构建";

    /** Footer 简介文案 */
    @Column(name = "footer_bio", length = 1000)
    private String footerBio;

    /** Footer 头像 emoji/URL */
    @Column(name = "footer_avatar", length = 100)
    private String footerAvatar = "🧑🏻‍💻";

    /** SEO 标题 */
    @Column(name = "seo_title", length = 160)
    private String seoTitle;

    /** SEO 描述 */
    @Column(name = "seo_description", length = 500)
    private String seoDescription;

    /** 更新时间 */
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
}