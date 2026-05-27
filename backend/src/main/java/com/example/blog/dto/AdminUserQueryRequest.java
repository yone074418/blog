package com.example.blog.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "后台用户分页查询参数")
public class AdminUserQueryRequest extends PageQuery {

    @Schema(description = "用户名，支持模糊查询", example = "coder")
    private String username;

    @Schema(description = "昵称，支持模糊查询", example = "代码")
    private String nickname;

    @Schema(description = "用户状态：0禁用，1正常", example = "1")
    private Integer status;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
