package com.example.blog.controller;

import com.example.blog.common.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "后台测试接口")
@RestController
@RequestMapping("/api/admin/test")
public class AdminTestController {

    @Operation(summary = "后台用户管理测试", description = "需要管理员或超级管理员角色")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/users")
    public Result<String> users() {
        return Result.success("admin users ok");
    }

    @Operation(summary = "后台文章管理测试", description = "需要管理员或超级管理员角色")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/articles")
    public Result<String> articles() {
        return Result.success("admin articles ok");
    }
}
