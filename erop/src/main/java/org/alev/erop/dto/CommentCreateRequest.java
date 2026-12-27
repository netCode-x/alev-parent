package org.alev.erop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CommentCreateRequest(
        @NotBlank(message = "文章 slug 不能为空") String postSlug,
        @NotBlank(message = "昵称不能为空") @Size(max = 80) String author,
        @Size(max = 120) String email,
        @Size(max = 300) String website,
        @NotBlank(message = "评论内容不能为空") @Size(max = 1000) String content,
        Long parentId
) {}