package com.example.blog.controller;

import com.example.blog.common.result.PageResult;
import com.example.blog.common.result.Result;
import com.example.blog.dto.PageQuery;
import com.example.blog.service.ArticleInteractionService;
import com.example.blog.vo.ArticleListVO;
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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "文章互动接口", description = "文章点赞、取消点赞、收藏、取消收藏和我的收藏列表")
@Validated
@RestController
@RequestMapping("/api")
public class ArticleInteractionController {

    private final ArticleInteractionService articleInteractionService;

    public ArticleInteractionController(ArticleInteractionService articleInteractionService) {
        this.articleInteractionService = articleInteractionService;
    }

    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "点赞文章", description = "需要登录；只能点赞已发布且未删除的文章；重复点赞保持幂等")
    @PostMapping("/articles/{articleId}/like")
    public Result<String> likeArticle(@PathVariable Long articleId) {
        articleInteractionService.likeArticle(articleId);
        return Result.success("点赞成功");
    }

    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "取消点赞文章", description = "需要登录；未点赞时不报错；点赞数不会小于 0")
    @DeleteMapping("/articles/{articleId}/like")
    public Result<String> unlikeArticle(@PathVariable Long articleId) {
        articleInteractionService.unlikeArticle(articleId);
        return Result.success("取消点赞成功");
    }

    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "收藏文章", description = "需要登录；只能收藏已发布且未删除的文章；重复收藏保持幂等")
    @PostMapping("/articles/{articleId}/favorite")
    public Result<String> favoriteArticle(@PathVariable Long articleId) {
        articleInteractionService.favoriteArticle(articleId);
        return Result.success("收藏成功");
    }

    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "取消收藏文章", description = "需要登录；未收藏时不报错；收藏数不会小于 0")
    @DeleteMapping("/articles/{articleId}/favorite")
    public Result<String> unfavoriteArticle(@PathVariable Long articleId) {
        articleInteractionService.unfavoriteArticle(articleId);
        return Result.success("取消收藏成功");
    }

    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "我的收藏列表", description = "需要登录；分页返回当前用户收藏且已发布、未删除的文章")
    @GetMapping("/users/me/favorites")
    public Result<PageResult<ArticleListVO>> listMyFavorites(@Valid @ModelAttribute PageQuery query) {
        return Result.success(articleInteractionService.listMyFavorites(query));
    }
}
