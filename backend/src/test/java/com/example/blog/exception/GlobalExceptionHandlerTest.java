package com.example.blog.exception;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.blog.common.result.Result;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void businessExceptionReturnsStandardResult() throws Exception {
        mockMvc.perform(get("/api/test-fixture/business-exception"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(50001))
                .andExpect(jsonPath("$.message").value("业务处理失败"))
                .andExpect(jsonPath("$.data").doesNotExist());
    }

    @Test
    void validationExceptionReturnsFieldErrors() throws Exception {
        mockMvc.perform(post("/api/test-fixture/validation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "",
                                  "email": "not-email"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(40001))
                .andExpect(jsonPath("$.message").value("参数校验失败"))
                .andExpect(jsonPath("$.data.username").value(containsString("不能为空")))
                .andExpect(jsonPath("$.data.email").value(containsString("邮箱格式不正确")));
    }

    @Test
    void unknownExceptionReturnsSystemErrorWithoutStackTrace() throws Exception {
        mockMvc.perform(get("/api/test-fixture/system-exception"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value(50000))
                .andExpect(jsonPath("$.message").value("系统异常，请稍后再试"))
                .andExpect(jsonPath("$.data").doesNotExist());
    }

    @TestConfiguration
    static class FixtureConfiguration {

        @Bean
        FixtureController fixtureController() {
            return new FixtureController();
        }
    }

    @RestController
    @RequestMapping("/api/test-fixture")
    static class FixtureController {

        @GetMapping("/business-exception")
        Result<Void> businessException() {
            throw new BusinessException("业务处理失败");
        }

        @PostMapping("/validation")
        Result<String> validation(@Valid @RequestBody FixtureRequest request) {
            return Result.success(request.username());
        }

        @GetMapping("/system-exception")
        Result<Void> systemException() {
            throw new IllegalStateException("database password is secret");
        }
    }

    record FixtureRequest(
            @NotBlank(message = "用户名不能为空")
            String username,

            @Email(message = "邮箱格式不正确")
            String email) {
    }
}
