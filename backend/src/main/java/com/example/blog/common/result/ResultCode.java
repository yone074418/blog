package com.example.blog.common.result;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "统一响应状态码")
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    BAD_REQUEST(40000, "请求参数错误"),
    UNAUTHORIZED(40100, "未登录或登录已失效"),
    FORBIDDEN(40300, "权限不足"),
    NOT_FOUND(40400, "资源不存在"),
    METHOD_NOT_ALLOWED(40500, "请求方法不支持"),
    VALIDATION_ERROR(40001, "参数校验失败"),
    BUSINESS_ERROR(50001, "业务处理失败"),
    SYSTEM_ERROR(50000, "系统异常，请稍后再试"),
    USER_NOT_FOUND(10001, "用户不存在");

    private final int code;
    private final String message;

    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
