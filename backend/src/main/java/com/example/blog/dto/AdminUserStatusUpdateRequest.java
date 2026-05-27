package com.example.blog.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(description = "后台用户状态更新请求")
public class AdminUserStatusUpdateRequest {

    @Schema(description = "用户状态：0禁用，1正常", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "用户状态不能为空")
    private Integer status;

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
