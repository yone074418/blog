package com.example.blog.vo;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "后台首页统计数据")
public class DashboardVO {

    @Schema(description = "用户总数")
    private Long userTotal;

    @Schema(description = "文章总数")
    private Long articleTotal;

    @Schema(description = "已发布文章数")
    private Long publishedArticleTotal;

    @Schema(description = "草稿文章数")
    private Long draftArticleTotal;

    @Schema(description = "评论总数")
    private Long commentTotal;

    @Schema(description = "分类总数")
    private Long categoryTotal;

    @Schema(description = "标签总数")
    private Long tagTotal;

    @Schema(description = "点赞总数")
    private Long likeTotal;

    @Schema(description = "收藏总数")
    private Long favoriteTotal;

    public Long getUserTotal() {
        return userTotal;
    }

    public void setUserTotal(Long userTotal) {
        this.userTotal = userTotal;
    }

    public Long getArticleTotal() {
        return articleTotal;
    }

    public void setArticleTotal(Long articleTotal) {
        this.articleTotal = articleTotal;
    }

    public Long getPublishedArticleTotal() {
        return publishedArticleTotal;
    }

    public void setPublishedArticleTotal(Long publishedArticleTotal) {
        this.publishedArticleTotal = publishedArticleTotal;
    }

    public Long getDraftArticleTotal() {
        return draftArticleTotal;
    }

    public void setDraftArticleTotal(Long draftArticleTotal) {
        this.draftArticleTotal = draftArticleTotal;
    }

    public Long getCommentTotal() {
        return commentTotal;
    }

    public void setCommentTotal(Long commentTotal) {
        this.commentTotal = commentTotal;
    }

    public Long getCategoryTotal() {
        return categoryTotal;
    }

    public void setCategoryTotal(Long categoryTotal) {
        this.categoryTotal = categoryTotal;
    }

    public Long getTagTotal() {
        return tagTotal;
    }

    public void setTagTotal(Long tagTotal) {
        this.tagTotal = tagTotal;
    }

    public Long getLikeTotal() {
        return likeTotal;
    }

    public void setLikeTotal(Long likeTotal) {
        this.likeTotal = likeTotal;
    }

    public Long getFavoriteTotal() {
        return favoriteTotal;
    }

    public void setFavoriteTotal(Long favoriteTotal) {
        this.favoriteTotal = favoriteTotal;
    }
}
