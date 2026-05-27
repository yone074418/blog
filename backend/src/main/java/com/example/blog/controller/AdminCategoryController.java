package com.example.blog.controller;

import com.example.blog.common.result.PageResult;
import com.example.blog.common.result.Result;
import com.example.blog.dto.AdminTaxonomyQueryRequest;
import com.example.blog.dto.CategoryCreateRequest;
import com.example.blog.dto.CategoryUpdateRequest;
import com.example.blog.service.CategoryService;
import com.example.blog.vo.CategoryVO;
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

@Tag(name = "后台分类管理接口")
@Validated
@RestController
@RequestMapping("/api/admin/categories")
public class AdminCategoryController {

    private final CategoryService categoryService;

    public AdminCategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @Operation(summary = "后台分类列表", description = "需要管理员或超级管理员权限")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping
    public Result<PageResult<CategoryVO>> listCategories(@Valid @ModelAttribute AdminTaxonomyQueryRequest request) {
        return Result.success(categoryService.pageAdminCategories(request));
    }

    @Operation(summary = "创建分类", description = "需要管理员或超级管理员权限")
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping
    public Result<CategoryVO> createCategory(@Valid @RequestBody CategoryCreateRequest request) {
        return Result.success(categoryService.createCategory(request));
    }

    @Operation(summary = "更新分类", description = "需要管理员或超级管理员权限")
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{id}")
    public Result<CategoryVO> updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody CategoryUpdateRequest request) {
        return Result.success(categoryService.updateCategory(id, request));
    }

    @Operation(summary = "删除分类", description = "需要管理员或超级管理员权限，使用逻辑删除")
    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/{id}")
    public Result<String> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return Result.success("分类删除成功");
    }
}
