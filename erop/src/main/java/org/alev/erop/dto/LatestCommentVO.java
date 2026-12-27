package org.alev.erop.dto;

public record LatestCommentVO(
        Long id,
        String author,
        String avatarUrl,
        String avatarBg,
        String avatarIcon,
        String content,
        String time,
        String postSlug,
        String postTitle
) {}