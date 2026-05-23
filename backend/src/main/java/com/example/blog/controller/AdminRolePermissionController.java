package com.example.blog.controller;

import com.example.blog.common.result.Result;
import com.example.blog.dto.RolePermissionUpdateRequest;
import com.example.blog.service.RoleService;
import com.example.blog.vo.PermissionVO;
import com.example.blog.vo.RoleVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "后台角色权限接口")
@Validated
@RestController
@RequestMapping("/api/admin")
public class AdminRolePermissionController {

    private final RoleService roleService;

    public AdminRolePermissionController(RoleService roleService) {
        this.roleService = roleService;
    }

    @Operation(summary = "后台角色列表", description = "需要管理员或超级管理员角色")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/roles")
    public Result<List<RoleVO>> roles() {
        return Result.success(roleService.listRoles());
    }

    @Operation(summary = "后台权限列表", description = "需要管理员或超级管理员角色")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/permissions")
    public Result<List<PermissionVO>> permissions() {
        return Result.success(roleService.listPermissions());
    }

    @Operation(summary = "更新角色权限", description = "仅超级管理员可操作")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @PutMapping("/roles/{id}/permissions")
    public Result<String> updateRolePermissions(
            @PathVariable Long id,
            @Valid @RequestBody RolePermissionUpdateRequest request) {
        roleService.updateRolePermissions(id, request.getPermissionIds());
        return Result.success("角色权限更新成功");
    }
}
