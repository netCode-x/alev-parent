package org.alev.erop.service;

import org.alev.erop.dto.PageResult;
import org.alev.erop.dto.PostCardVO;
import org.alev.erop.dto.PostDetailVO;
import org.alev.erop.dto.PostSaveRequest;

public interface AdminPostService {

    PageResult<PostCardVO> listAll(String keyword, int page, int pageSize);

    PostDetailVO getById(Long id);

    PostDetailVO create(PostSaveRequest req);

    PostDetailVO update(Long id, PostSaveRequest req);

    void delete(Long id);
}