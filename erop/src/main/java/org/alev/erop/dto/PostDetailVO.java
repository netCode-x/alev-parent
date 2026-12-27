package org.alev.erop.dto;

import java.util.List;

public record PostDetailVO(
        String slug,
        String title,
        String summary,
        List<String> tags,
        String date,
        Integer readingTime,
        String cover,
        Long views,
        String category,
        String content
) {}