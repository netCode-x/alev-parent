package org.alev.erop.dto;

public record CategoryVO(
        Long id,
        String slug,
        String name,
        String description,
        String icon,
        Integer sortOrder
) {}