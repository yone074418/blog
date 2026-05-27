package com.example.blog.controller;

import com.example.blog.common.result.Result;
import com.example.blog.service.AdminDashboardService;
import com.example.blog.vo.DashboardVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "后台首页接口")
@RestController
@RequestMapping("/api/admin/dashboard")
public class AdminDashboardController {

    private final AdminDashboardService adminDashboardService;

    public AdminDashboardController(AdminDashboardService adminDashboardService) {
        this.adminDashboardService = adminDashboardService;
    }

    @Operation(summary = "后台首页统计", description = "需要管理员或超级管理员登录")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping
    public Result<DashboardVO> dashboard() {
        return Result.success(adminDashboardService.getDashboard());
    }
}
