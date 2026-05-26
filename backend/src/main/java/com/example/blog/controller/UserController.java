package com.example.blog.controller;

import com.example.blog.common.result.Result;
import com.example.blog.dto.UserPasswordUpdateRequest;
import com.example.blog.dto.UserProfileUpdateRequest;
import com.example.blog.service.UserService;
import com.example.blog.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "用户接口")
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "获取当前登录用户", description = "需要登录，返回用户基础信息和角色标识列表")
    @GetMapping("/me")
    public Result<UserVO> me() {
        return Result.success(userService.getCurrentUser());
    }

    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "修改当前用户资料", description = "需要登录，可修改昵称、邮箱、头像和个人简介")
    @PutMapping("/me")
    public Result<UserVO> updateMe(@Valid @RequestBody UserProfileUpdateRequest request) {
        return Result.success(userService.updateCurrentUser(request));
    }

    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "修改当前用户密码", description = "需要登录，校验原密码后保存 BCrypt 新密码")
    @PutMapping("/me/password")
    public Result<String> updatePassword(@Valid @RequestBody UserPasswordUpdateRequest request) {
        userService.updateCurrentUserPassword(request);
        return Result.success("密码修改成功");
    }
}
