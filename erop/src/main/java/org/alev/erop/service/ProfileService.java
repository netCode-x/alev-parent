package org.alev.erop.service;

import com.fasterxml.jackson.core.type.TypeReference;
import lombok.RequiredArgsConstructor;
import org.alev.erop.dto.ProfileVO;
import org.alev.erop.entity.ProfileEntity;
import org.alev.erop.entity.ProfileLinkEntity;
import org.alev.erop.repository.ProfileLinkRepository;
import org.alev.erop.repository.ProfileRepository;
import org.alev.erop.repository.ProfileSkillRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProfileService {

    private final ProfileRepository profileRepository;
    private final ProfileSkillRepository skillRepository;
    private final ProfileLinkRepository linkRepository;
    private final CacheService cacheService;

    public ProfileVO get() {
        ProfileVO cached = cacheService.get(CacheKeys.PROFILE, new TypeReference<ProfileVO>() {});
        if (cached != null) return cached;

        ProfileEntity profile = profileRepository.findById(1L).orElseGet(ProfileEntity::new);

        List<String> skills = skillRepository.findByProfileIdOrderBySortOrderAsc(1L)
                .stream()
                .map(s -> s.getSkill())
                .toList();

        List<ProfileLinkEntity> links = linkRepository
                .findByProfileIdAndEnabledTrueOrderBySortOrderAsc(1L);

        List<ProfileVO.ContactVO> contacts = links.stream()
                .filter(l -> "all".equals(l.getScene()) || "about".equals(l.getScene()))
                .map(l -> new ProfileVO.ContactVO(
                        l.getLabel(),
                        l.getHref(),
                        l.getDisplayText() == null ? l.getHref() : l.getDisplayText(),
                        l.getLinkType()
                ))
                .toList();

        List<ProfileVO.SocialLinkVO> socialLinks = links.stream()
                .filter(l -> "all".equals(l.getScene()) || "home".equals(l.getScene()))
                .map(l -> new ProfileVO.SocialLinkVO(
                        l.getLabel(),
                        l.getHref(),
                        l.getLinkType()
                ))
                .toList();

        ProfileVO vo = new ProfileVO(
                profile.getName(),
                profile.getAvatar(),
                profile.getTitle(),
                profile.getSubtitle(),
                profile.getBio(),
                skills,
                contacts,
                socialLinks
        );
        cacheService.set(CacheKeys.PROFILE, vo, Duration.ofMinutes(30));
        return vo;
    }
}