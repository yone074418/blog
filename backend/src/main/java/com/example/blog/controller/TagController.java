package com.example.blog.controller;

import com.example.blog.common.result.Result;
import com.example.blog.service.TagService;
import com.example.blog.vo.TagVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "前台标签接口")
@Validated
@RestController
@RequestMapping("/api/tags")
public class TagController {

    private final TagService tagService;

    public TagController(TagService tagService) {
        this.tagService = tagService;
    }

    @Operation(summary = "前台标签列表", description = "公开接口，仅返回启用且未删除的标签")
    @GetMapping
    public Result<List<TagVO>> listTags() {
        return Result.success(tagService.listPublicTags());
    }

    @Operation(summary = "前台标签详情", description = "公开接口，仅返回启用且未删除的标签")
    @GetMapping("/{id}")
    public Result<TagVO> getTag(@PathVariable Long id) {
        return Result.success(tagService.getPublicTag(id));
    }
}
