package com.example.blog.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

@Schema(description = "保存文章草稿请求，需要登录；正文、分类和标签可暂不完整")
public class ArticleDraftRequest {

    @Schema(description = "文章标题", example = "Spring Boot 入门草稿")
    @NotBlank(message = "文章标题不能为空")
    @Size(max = 150, message = "文章标题不能超过 150 个字符")
    private String title;

    @Schema(description = "文章摘要")
    @Size(max = 500, message = "文章摘要不能超过 500 个字符")
    private String summary;

    @Schema(description = "文章正文")
    private String content;

    @Schema(description = "封面图片地址")
    @Size(max = 255, message = "封面图片地址不能超过 255 个字符")
    private String coverImage;

    @Schema(description = "分类ID")
    private Long categoryId;

    @Schema(description = "标签ID列表")
    private List<Long> tagIds;

    @Schema(description = "评论状态：0关闭，1开启", example = "1")
    private Integer commentStatus = 1;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getCoverImage() {
        return coverImage;
    }

    public void setCoverImage(String coverImage) {
        this.coverImage = coverImage;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public List<Long> getTagIds() {
        return tagIds;
    }

    public void setTagIds(List<Long> tagIds) {
        this.tagIds = tagIds;
    }

    public Integer getCommentStatus() {
        return commentStatus;
    }

    public void setCommentStatus(Integer commentStatus) {
        this.commentStatus = commentStatus;
    }
}
