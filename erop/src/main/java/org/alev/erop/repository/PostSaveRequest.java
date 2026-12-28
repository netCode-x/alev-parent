package org.alev.erop.repository;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class PostSaveRequest {
    @NotBlank(message = "slug 不能为空")
    @Size(max = 160)
    private String slug;

    @NotBlank(message = "标题不能为空")
    @Size(max = 200)
    private String title;

    @NotBlank(message = "摘要不能为空")
    @Size(max = 500)
    private String summary;

    @NotBlank(message = "正文不能为空")
    private String content;

    @Size(max = 500)
    private String coverUrl;

    private Integer readingTime = 1;

    private String status = "PUBLISHED";

    private Boolean featured = false;

    private Boolean pinned = false;

    private Long categoryId;

    private List<Long> tagIds;
}