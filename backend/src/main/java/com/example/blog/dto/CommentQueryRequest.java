package com.example.blog.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "后台评论分页查询参数")
public class CommentQueryRequest extends PageQuery {

    @Schema(description = "文章ID", example = "7001")
    private Long articleId;

    @Schema(description = "评论用户ID", example = "1")
    private Long userId;

    @Schema(description = "评论状态：0隐藏，1正常，2待审核，3审核不通过", example = "1")
    private Integer status;

    public Long getArticleId() {
        return articleId;
    }

    public void setArticleId(Long articleId) {
        this.articleId = articleId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
