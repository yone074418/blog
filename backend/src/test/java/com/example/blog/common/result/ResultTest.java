package com.example.blog.common.result;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ResultTest {

    @Test
    void successUsesStandardCodeMessageAndData() {
        Result<String> result = Result.success("ok");

        assertThat(result.getCode()).isEqualTo(200);
        assertThat(result.getMessage()).isEqualTo("操作成功");
        assertThat(result.getData()).isEqualTo("ok");
    }

    @Test
    void failSupportsCustomCodeMessageAndData() {
        Result<String> result = Result.fail(499, "自定义错误", "detail");

        assertThat(result.getCode()).isEqualTo(499);
        assertThat(result.getMessage()).isEqualTo("自定义错误");
        assertThat(result.getData()).isEqualTo("detail");
    }
}
