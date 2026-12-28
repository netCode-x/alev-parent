package org.alev.erop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public record PostSaveRequest(
        @NotBlank(message = "slug 不能为空")
        @Size(max = 160, message = "slug 长度不能超过 160")
        String slug,

        @NotBlank(message = "标题不能为空")
        @Size(max = 200, message = "标题长度不能超过 200")
        String title,

        @NotBlank(message = "摘要不能为空")
        @Size(max = 500, message = "摘要长度不能超过 500")
        String summary,

        @NotBlank(message = "正文不能为空")
        String content,

        @Size(max = 500, message = "封面地址长度不能超过 500")
        String coverUrl,

        Integer readingTime,

        String status,

        Boolean featured,

        Boolean pinned,

        Long categoryId,

        List<Long> tagIds
) {
}