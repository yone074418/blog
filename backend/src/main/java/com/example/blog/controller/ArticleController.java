package com.example.blog.controller;

import com.example.blog.common.result.PageResult;
import com.example.blog.common.result.Result;
import com.example.blog.dto.ArticleDraftRequest;
import com.example.blog.dto.ArticlePreviewRequest;
import com.example.blog.dto.ArticleQueryRequest;
import com.example.blog.dto.ArticleUpdateRequest;
import com.example.blog.service.ArticleService;
import com.example.blog.vo.ArticleDetailVO;
import com.example.blog.vo.ArticleListVO;
import com.example.blog.vo.ArticlePreviewVO;
import com.example.blog.vo.ArticleVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "文章接口", description = "文章草稿、预览、发布、编辑、删除、列表和详情")
@Validated
@RestController
@RequestMapping("/api")
public class ArticleController {

    private final ArticleService articleService;

    public ArticleController(ArticleService articleService) {
        this.articleService = articleService;
    }

    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "保存文章草稿", description = "需要登录；草稿状态为 0，正文、分类、标签允许暂不完整")
    @PostMapping("/articles/drafts")
    public Result<ArticleVO> saveDraft(@Valid @RequestBody ArticleDraftRequest request) {
        return Result.success(articleService.saveDraft(request));
    }

    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "编辑文章", description = "需要登录；作者本人或管理员可编辑")
    @PutMapping("/articles/{id}")
    public Result<ArticleVO> updateArticle(
            @PathVariable Long id,
            @Valid @RequestBody ArticleUpdateRequest request) {
        return Result.success(articleService.updateArticle(id, request));
    }

    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "预览文章", description = "需要登录；只返回预览内容，不保存数据库")
    @PostMapping("/articles/preview")
    public Result<ArticlePreviewVO> preview(@Valid @RequestBody ArticlePreviewRequest request) {
        return Result.success(articleService.preview(request));
    }

    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "发布文章", description = "需要登录；发布前校验标题、正文和可用分类")
    @PostMapping("/articles/{id}/publish")
    public Result<ArticleVO> publish(@PathVariable Long id) {
        return Result.success(articleService.publish(id));
    }

    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "删除文章", description = "需要登录；作者本人或管理员可逻辑删除")
    @DeleteMapping("/articles/{id}")
    public Result<String> deleteArticle(@PathVariable Long id) {
        articleService.deleteArticle(id);
        return Result.success("文章删除成功");
    }

    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "我的文章列表", description = "需要登录；包含自己的草稿和已发布文章")
    @GetMapping("/users/me/articles")
    public Result<PageResult<ArticleListVO>> listMyArticles(@Valid @ModelAttribute ArticleQueryRequest request) {
        return Result.success(articleService.listMyArticles(request));
    }

    @Operation(summary = "前台文章列表", description = "公开接口；只返回 status = 1 且 is_deleted = 0 的文章")
    @GetMapping("/articles")
    public Result<PageResult<ArticleListVO>> listPublicArticles(@Valid @ModelAttribute ArticleQueryRequest request) {
        return Result.success(articleService.listPublicArticles(request));
    }

    @Operation(summary = "前台文章详情", description = "公开接口；只返回 status = 1 且 is_deleted = 0 的文章，并增加浏览量")
    @GetMapping("/articles/{id}")
    public Result<ArticleDetailVO> getPublicArticleDetail(@PathVariable Long id) {
        return Result.success(articleService.getPublicArticleDetail(id));
    }
}
