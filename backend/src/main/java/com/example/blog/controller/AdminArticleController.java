package com.example.blog.controller;

import com.example.blog.common.result.PageResult;
import com.example.blog.common.result.Result;
import com.example.blog.dto.AdminArticleQueryRequest;
import com.example.blog.service.AdminArticleService;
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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "后台文章管理接口")
@Validated
@RestController
@RequestMapping("/api/admin/articles")
public class AdminArticleController {

    private final AdminArticleService adminArticleService;

    public AdminArticleController(AdminArticleService adminArticleService) {
        this.adminArticleService = adminArticleService;
    }

    @Operation(summary = "后台文章分页列表", description = "需要管理员或超级管理员登录")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping
    public Result<PageResult<ArticleListVO>> listArticles(@Valid @ModelAttribute AdminArticleQueryRequest request) {
        return Result.success(adminArticleService.listArticles(request));
    }

    @Operation(summary = "后台下架文章", description = "需要管理员或超级管理员登录")
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{id}/offline")
    public Result<String> offlineArticle(@PathVariable Long id) {
        adminArticleService.offlineArticle(id);
        return Result.success("文章下架成功");
    }

    @Operation(summary = "后台恢复文章", description = "需要管理员或超级管理员登录")
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{id}/restore")
    public Result<String> restoreArticle(@PathVariable Long id) {
        adminArticleService.restoreArticle(id);
        return Result.success("文章恢复成功");
    }

    @Operation(summary = "后台删除文章", description = "需要管理员或超级管理员登录；逻辑删除文章")
    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/{id}")
    public Result<String> deleteArticle(@PathVariable Long id) {
        adminArticleService.deleteArticle(id);
        return Result.success("文章删除成功");
    }
}
