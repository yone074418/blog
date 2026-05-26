package com.example.blog.controller;

import com.example.blog.common.result.PageResult;
import com.example.blog.common.result.Result;
import com.example.blog.dto.CommentQueryRequest;
import com.example.blog.service.CommentService;
import com.example.blog.vo.AdminCommentVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "后台评论管理接口")
@Validated
@RestController
@RequestMapping("/api/admin/comments")
public class AdminCommentController {

    private final CommentService commentService;

    public AdminCommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "后台评论列表", description = "需要管理员或超级管理员权限；支持分页和基础筛选")
    @GetMapping
    public Result<PageResult<AdminCommentVO>> listComments(@Valid @ModelAttribute CommentQueryRequest request) {
        return Result.success(commentService.listAdminComments(request));
    }

    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "后台删除评论", description = "需要管理员或超级管理员权限；逻辑删除任意评论")
    @DeleteMapping("/{id}")
    public Result<String> deleteComment(@PathVariable Long id) {
        commentService.deleteCommentByAdmin(id);
        return Result.success("评论删除成功");
    }
}
