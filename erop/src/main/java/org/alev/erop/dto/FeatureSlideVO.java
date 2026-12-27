package org.alev.erop.dto;

public record FeatureSlideVO(
        Long id,
        String badge,
        String shortLabel,
        String title,
        String description,
        String linkUrl
) {}