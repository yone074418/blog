package com.example.blog.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "更新标签请求")
public class TagUpdateRequest {

    @Schema(description = "标签名称", example = "Spring Boot")
    @NotBlank(message = "标签名称不能为空")
    @Size(max = 50, message = "标签名称长度不能超过50个字符")
    private String tagName;

    @Schema(description = "标签别名", example = "spring-boot")
    @NotBlank(message = "标签别名不能为空")
    @Size(max = 80, message = "标签别名长度不能超过80个字符")
    private String slug;

    @Schema(description = "标签描述", example = "Spring Boot 标签")
    @Size(max = 255, message = "标签描述长度不能超过255个字符")
    private String description;

    @Schema(description = "状态：0禁用，1启用", example = "1")
    @NotNull(message = "状态不能为空")
    @Min(value = 0, message = "状态只能是0或1")
    @Max(value = 1, message = "状态只能是0或1")
    private Integer status;

    public String getTagName() {
        return tagName;
    }

    public void setTagName(String tagName) {
        this.tagName = tagName;
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
