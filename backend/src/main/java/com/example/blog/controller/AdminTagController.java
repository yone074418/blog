package com.example.blog.controller;

import com.example.blog.common.result.PageResult;
import com.example.blog.common.result.Result;
import com.example.blog.dto.AdminTaxonomyQueryRequest;
import com.example.blog.dto.TagCreateRequest;
import com.example.blog.dto.TagUpdateRequest;
import com.example.blog.service.TagService;
import com.example.blog.vo.TagVO;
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

@Tag(name = "后台标签管理接口")
@Validated
@RestController
@RequestMapping("/api/admin/tags")
public class AdminTagController {

    private final TagService tagService;

    public AdminTagController(TagService tagService) {
        this.tagService = tagService;
    }

    @Operation(summary = "后台标签列表", description = "需要管理员或超级管理员权限")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping
    public Result<PageResult<TagVO>> listTags(@Valid @ModelAttribute AdminTaxonomyQueryRequest request) {
        return Result.success(tagService.pageAdminTags(request));
    }

    @Operation(summary = "创建标签", description = "需要管理员或超级管理员权限")
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping
    public Result<TagVO> createTag(@Valid @RequestBody TagCreateRequest request) {
        return Result.success(tagService.createTag(request));
    }

    @Operation(summary = "更新标签", description = "需要管理员或超级管理员权限")
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{id}")
    public Result<TagVO> updateTag(
            @PathVariable Long id,
            @Valid @RequestBody TagUpdateRequest request) {
        return Result.success(tagService.updateTag(id, request));
    }

    @Operation(summary = "删除标签", description = "需要管理员或超级管理员权限，使用逻辑删除")
    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/{id}")
    public Result<String> deleteTag(@PathVariable Long id) {
        tagService.deleteTag(id);
        return Result.success("标签删除成功");
    }
}
