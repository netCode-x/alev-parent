package org.alev.erop.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "profile_links")
@Getter
@Setter
@NoArgsConstructor
public class ProfileLinkEntity {

    /** 链接主键 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 所属作者资料 ID，默认 1 */
    @Column(name = "profile_id", nullable = false)
    private Long profileId = 1L;

    /** 展示场景：about / home / all */
    @Column(nullable = false, length = 20)
    private String scene = "all";

    /** 展示标签，如 GitHub */
    @Column(nullable = false, length = 40)
    private String label;

    /** 跳转地址或 mailto: */
    @Column(nullable = false, length = 500)
    private String href;

    /** About 页面展示文本 */
    @Column(name = "display_text", length = 200)
    private String displayText;

    /** 类型：github/email/twitter/other */
    @Column(name = "link_type", nullable = false, length = 20)
    private String linkType = "other";

    /** 前端图标映射键 */
    @Column(name = "icon_key", length = 40)
    private String iconKey;

    /** 排序号 */
    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder = 0;

    /** 是否启用 */
    @Column(nullable = false)
    private Boolean enabled = true;
}