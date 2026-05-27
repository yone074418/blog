package com.example.blog.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "后台分类标签分页查询参数")
public class AdminTaxonomyQueryRequest extends PageQuery {

    @Schema(description = "关键词，匹配名称、别名或描述", example = "Java")
    private String keyword;

    @Schema(description = "状态：0禁用，1启用", example = "1")
    private Integer status;

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
