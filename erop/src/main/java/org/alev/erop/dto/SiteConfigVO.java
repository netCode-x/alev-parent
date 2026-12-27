package org.alev.erop.dto;

public record SiteConfigVO(
        String siteName,
        String logoBadge,
        String logoUrl,
        String startDate,
        Integer navHeight,
        String icp,
        String poweredBy,
        String footerBio,
        String footerAvatar,
        String seoTitle,
        String seoDescription
) {}