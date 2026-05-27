package com.example.blog.controller;

import com.example.blog.common.result.PageResult;
import com.example.blog.common.result.Result;
import com.example.blog.dto.AdminUserQueryRequest;
import com.example.blog.dto.AdminUserRoleUpdateRequest;
import com.example.blog.dto.AdminUserStatusUpdateRequest;
import com.example.blog.service.AdminUserService;
import com.example.blog.vo.AdminUserDetailVO;
import com.example.blog.vo.AdminUserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "后台用户管理接口")
@Validated
@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final AdminUserService adminUserService;

    public AdminUserController(AdminUserService adminUserService) {
        this.adminUserService = adminUserService;
    }

    @Operation(summary = "后台用户分页列表", description = "需要管理员或超级管理员登录")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping
    public Result<PageResult<AdminUserVO>> listUsers(@Valid @ModelAttribute AdminUserQueryRequest request) {
        return Result.success(adminUserService.listUsers(request));
    }

    @Operation(summary = "后台用户详情", description = "需要管理员或超级管理员登录")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/{id}")
    public Result<AdminUserDetailVO> getUserDetail(@PathVariable Long id) {
        return Result.success(adminUserService.getUserDetail(id));
    }

    @Operation(summary = "修改用户状态", description = "需要管理员或超级管理员登录；普通管理员不能操作超级管理员")
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{id}/status")
    public Result<String> updateUserStatus(
            @PathVariable Long id,
            @Valid @RequestBody AdminUserStatusUpdateRequest request) {
        adminUserService.updateUserStatus(id, request);
        return Result.success("用户状态更新成功");
    }

    @Operation(summary = "修改用户角色", description = "仅超级管理员可操作")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @PutMapping("/{id}/roles")
    public Result<String> updateUserRoles(
            @PathVariable Long id,
            @Valid @RequestBody AdminUserRoleUpdateRequest request) {
        adminUserService.updateUserRoles(id, request);
        return Result.success("用户角色更新成功");
    }
}
