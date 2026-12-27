package org.alev.erop.dto;

import java.util.List;

public record HomeBootstrapVO(
        SiteConfigVO config,
        ProfileVO profile,
        List<FeatureSlideVO> slides,
        List<TagVO> tags,
        List<PostCardVO> authorPicks,
        List<PostCardVO> randomPicks,
        List<LatestCommentVO> latestComments,
        PageResult<PostCardVO> posts
) {}