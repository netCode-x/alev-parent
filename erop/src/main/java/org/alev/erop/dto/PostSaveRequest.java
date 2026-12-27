package org.alev.erop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public record PostSaveRequest(
        @NotBlank(message = "slug 不能为空")
        @Size(max = 160, message = "slug 最长 160")
        String slug,

        @NotBlank(message = "标题不能为空")
        @Size(max = 200, message = "标题最长 200")
        String title,

        @Size(max = 500, message = "摘要最长 500")
        String summary,

        @NotBlank(message = "正文不能为空")
        String content,

        String coverUrl,

        List<String> tags,

        String categorySlug,

        String status,

        Boolean featured,

        Boolean pinned
) {}