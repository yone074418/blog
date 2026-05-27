package com.example.blog.controller;

import com.example.blog.common.result.Result;
import com.example.blog.dto.TestValidationRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "底座测试接口")
@Validated
@RestController
@RequestMapping("/api/test")
public class TestController {

    @Operation(summary = "参数校验测试", description = "公开接口；用于验证 Controller 层 @Valid 参数校验是否生效")
    @PostMapping("/validation")
    public Result<TestValidationRequest> validation(@Valid @RequestBody TestValidationRequest request) {
        return Result.success(request);
    }
}
