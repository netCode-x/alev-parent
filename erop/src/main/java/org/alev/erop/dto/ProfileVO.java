package org.alev.erop.dto;

import java.util.List;

public record ProfileVO(
        String name,
        String avatar,
        String title,
        String subtitle,
        String bio,
        List<String> skills,
        List<ContactVO> contacts,
        List<SocialLinkVO> socialLinks
) {
    public record ContactVO(String label, String href, String text, String type) {}
    public record SocialLinkVO(String label, String href, String type) {}
}