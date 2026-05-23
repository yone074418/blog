package com.example.blog.controller;

import com.example.blog.common.result.Result;
import com.example.blog.service.CategoryService;
import com.example.blog.vo.CategoryVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "前台分类接口")
@Validated
@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @Operation(summary = "前台分类列表", description = "公开接口，仅返回启用且未删除的分类")
    @GetMapping
    public Result<List<CategoryVO>> listCategories() {
        return Result.success(categoryService.listPublicCategories());
    }

    @Operation(summary = "前台分类详情", description = "公开接口，仅返回启用且未删除的分类")
    @GetMapping("/{id}")
    public Result<CategoryVO> getCategory(@PathVariable Long id) {
        return Result.success(categoryService.getPublicCategory(id));
    }
}
