package org.alev.erop.dto;

public record TagVO(
        Long id,
        String name,
        String slug,
        long postCount
) {}