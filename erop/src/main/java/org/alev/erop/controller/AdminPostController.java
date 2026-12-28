package org.alev.erop.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.alev.erop.dto.PageResult;
import org.alev.erop.dto.PostCardVO;
import org.alev.erop.dto.PostDetailVO;
import org.alev.erop.dto.PostSaveRequest;
import org.alev.erop.service.AdminPostService;
import org.alev.erop.utils.Result;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/posts")
@RequiredArgsConstructor
@Tag(name = "Admin Post API", description = "后台文章管理")
public class AdminPostController {

    private final AdminPostService adminPostService;

    @Operation(summary = "后台文章分页")
    @GetMapping
    public Result<PageResult<PostCardVO>> list(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize
    ) {
        return Result.success(adminPostService.listAll(keyword, page, pageSize));
    }

    @Operation(summary = "后台文章详情")
    @GetMapping("/{id}")
    public Result<PostDetailVO> detail(@PathVariable Long id) {
        return Result.success(adminPostService.getById(id));
    }

    @Operation(summary = "新建文章")
    @PostMapping
    public Result<PostDetailVO> create(@Valid @RequestBody PostSaveRequest req) {
        return Result.success(adminPostService.create(req));
    }

    @Operation(summary = "更新文章")
    @PutMapping("/{id}")
    public Result<PostDetailVO> update(@PathVariable Long id, @Valid @RequestBody PostSaveRequest req) {
        return Result.success(adminPostService.update(id, req));
    }

    @Operation(summary = "删除文章")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        adminPostService.delete(id);
        return Result.success();
    }
}