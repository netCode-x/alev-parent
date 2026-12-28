package org.alev.erop.service;

import org.alev.erop.dto.PageResult;
import org.alev.erop.dto.PostCardVO;
import org.alev.erop.dto.PostDetailVO;

import java.util.List;

public interface PostService {

    PageResult<PostCardVO> listPublished(String keyword, String tag, int page, int pageSize);

    PostDetailVO getDetailBySlug(String slug);

    void increaseViews(String slug, String ip);

    List<PostCardVO> authorPicks(int limit);

    List<PostCardVO> randomPicks(int limit);

    List<PostCardVO> search(String q, int limit);
}