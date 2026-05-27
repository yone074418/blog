package com.example.blog.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.ArrayList;
import java.util.List;

@Schema(description = "后台用户详情响应")
public class AdminUserDetailVO extends AdminUserVO {

    @Schema(description = "用户角色列表")
    private List<RoleVO> roles = new ArrayList<>();

    public List<RoleVO> getRoles() {
        return roles;
    }

    public void setRoles(List<RoleVO> roles) {
        this.roles = roles;
    }
}
