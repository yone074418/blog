package com.example.blog.controller;

import com.example.blog.common.result.PageResult;
import com.example.blog.common.result.Result;
import com.example.blog.dto.CommentCreateRequest;
import com.example.blog.dto.PageQuery;
import com.example.blog.service.CommentService;
import com.example.blog.vo.CommentVO;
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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "评论接口", description = "前台文章评论列表、发表评论和删除评论")
@Validated
@RestController
@RequestMapping("/api")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @Operation(summary = "前台评论列表", description = "公开接口；分页返回已发布文章下未删除、状态正常的一级评论")
    @GetMapping("/articles/{articleId}/comments")
    public Result<PageResult<CommentVO>> listArticleComments(
            @PathVariable Long articleId,
            @Valid @ModelAttribute PageQuery query) {
        return Result.success(commentService.listArticleComments(articleId, query));
    }

    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "发表评论", description = "需要登录；只能评论已发布且未删除的文章，MVP 仅支持一级评论")
    @PostMapping("/articles/{articleId}/comments")
    public Result<CommentVO> createComment(
            @PathVariable Long articleId,
            @Valid @RequestBody CommentCreateRequest request) {
        return Result.success(commentService.createComment(articleId, request));
    }

    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "删除评论", description = "需要登录；评论作者、文章作者、管理员或超级管理员可逻辑删除")
    @DeleteMapping("/comments/{id}")
    public Result<String> deleteComment(@PathVariable Long id) {
        commentService.deleteComment(id);
        return Result.success("评论删除成功");
    }
}
