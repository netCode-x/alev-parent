package org.alev.erop.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "media_assets")
@Getter
@Setter
@NoArgsConstructor
public class MediaAssetEntity {

    /** 媒体主键 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 访问地址/CDN URL */
    @Column(nullable = false, length = 500)
    private String url;

    /** 对象存储 key */
    @Column(length = 300)
    private String storageKey;

    /** 替代文本 */
    @Column(length = 200)
    private String alt;

    /** MIME 类型 */
    @Column(length = 80)
    private String mimeType;

    /** 文件大小（字节） */
    private Long fileSize;

    /** 宽 */
    private Integer width;

    /** 高 */
    private Integer height;

    /** 上传人 ID */
    @Column(name = "uploader_id")
    private Long uploaderId;

    /** 上传时间 */
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}