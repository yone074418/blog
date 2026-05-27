package com.example.blog.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "后台文章分页查询参数")
public class AdminArticleQueryRequest extends PageQuery {

    @Schema(description = "文章标题，支持模糊查询", example = "Spring")
    private String title;

    @Schema(description = "作者用户ID", example = "1")
    private Long authorId;

    @Schema(description = "分类ID", example = "5001")
    private Long categoryId;

    @Schema(description = "文章状态：0草稿，1已发布，2已下架", example = "1")
    private Integer status;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Long getAuthorId() {
        return authorId;
    }

    public void setAuthorId(Long authorId) {
        this.authorId = authorId;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
