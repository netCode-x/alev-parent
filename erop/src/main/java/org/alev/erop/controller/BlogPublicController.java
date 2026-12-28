package org.alev.erop.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.alev.erop.dto.*;
import org.alev.erop.service.*;
import org.alev.erop.utils.Result;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/blog")
@RequiredArgsConstructor
@Tag(name = "Blog Public API", description = "前台公开接口")
public class BlogPublicController {

    private final PostService postService;
    private final CommentService commentService;
    private final SiteConfigService siteConfigService;
    private final ProfileService profileService;
    private final FeatureSlideService featureSlideService;
    private final TagService tagService;
    private final CategoryService categoryService;

    @Operation(summary = "文章列表")
    @GetMapping("/posts")
    public Result<PageResult<PostCardVO>> posts(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(required = false) String tag,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "5") int pageSize
    ) {
        return Result.success(postService.listPublished(keyword, tag, page, pageSize));
    }

    @Operation(summary = "文章详情")
    @GetMapping("/posts/{slug}")
    public Result<PostDetailVO> postDetail(@PathVariable String slug) {
        return Result.success(postService.getDetailBySlug(slug));
    }

    @Operation(summary = "浏览量 +1")
    @PostMapping("/posts/{slug}/views")
    public Result<Void> increaseViews(@PathVariable String slug, HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isBlank()) {
            ip = request.getRemoteAddr();
        } else {
            ip = ip.split(",")[0].trim();
        }
        postService.increaseViews(slug, ip);
        return Result.success();
    }

    @Operation(summary = "作者推荐")
    @GetMapping("/posts/picks/author")
    public Result<List<PostCardVO>> authorPicks(@RequestParam(defaultValue = "4") int limit) {
        return Result.success(postService.authorPicks(limit));
    }

    @Operation(summary = "随机推荐")
    @GetMapping("/posts/picks/random")
    public Result<List<PostCardVO>> randomPicks(@RequestParam(defaultValue = "3") int limit) {
        return Result.success(postService.randomPicks(limit));
    }

    @Operation(summary = "全部标签及文章数")
    @GetMapping("/tags")
    public Result<List<TagVO>> tags() {
        return Result.success(tagService.listWithCount());
    }

    @Operation(summary = "分类列表")
    @GetMapping("/categories")
    public Result<List<CategoryVO>> categories() {
        return Result.success(categoryService.listEnabled());
    }

    @Operation(summary = "最新评论")
    @GetMapping("/comments/latest")
    public Result<List<LatestCommentVO>> latestComments(@RequestParam(defaultValue = "3") int limit) {
        return Result.success(commentService.latest(limit));
    }

    @Operation(summary = "提交评论")
    @PostMapping("/comments")
    public Result<LatestCommentVO> createComment(@Valid @RequestBody CommentCreateRequest req) {
        return Result.success(commentService.create(req));
    }

    @Operation(summary = "站点配置")
    @GetMapping("/site/config")
    public Result<SiteConfigVO> siteConfig() {
        return Result.success(siteConfigService.get());
    }

    @Operation(summary = "作者资料")
    @GetMapping("/profile")
    public Result<ProfileVO> profile() {
        return Result.success(profileService.get());
    }

    @Operation(summary = "首页轮播")
    @GetMapping("/slides")
    public Result<List<FeatureSlideVO>> slides() {
        return Result.success(featureSlideService.listEnabled());
    }

    @Operation(summary = "全局搜索")
    @GetMapping("/search")
    public Result<List<PostCardVO>> search(
            @RequestParam(defaultValue = "") String q,
            @RequestParam(defaultValue = "20") int limit
    ) {
        return Result.success(postService.search(q, limit));
    }

    @Operation(summary = "首页聚合数据")
    @GetMapping("/home")
    public Result<HomeBootstrapVO> home(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "5") int pageSize
    ) {
        return Result.success(new HomeBootstrapVO(
                siteConfigService.get(),
                profileService.get(),
                featureSlideService.listEnabled(),
                tagService.listWithCount(),
                postService.authorPicks(4),
                postService.randomPicks(3),
                commentService.latest(3),
                postService.listPublished("", null, page, pageSize)
        ));
    }
}