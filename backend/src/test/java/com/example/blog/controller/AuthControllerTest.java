package com.example.blog.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.example.blog.entity.User;
import com.example.blog.mapper.UserMapper;
import com.example.blog.security.JwtTokenProvider;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @MockBean
    private UserMapper userMapper;

    @BeforeEach
    void setUp() {
        reset(userMapper);
    }

    @Test
    void registerReturnsUserInfoWithoutPassword() throws Exception {
        when(userMapper.selectCount(ArgumentMatchers.<Wrapper<User>>any())).thenReturn(0L);
        when(userMapper.insert(any(User.class))).thenReturn(1);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "coder",
                                  "password": "12345678",
                                  "nickname": "代码人",
                                  "email": "coder@example.com"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.username").value("coder"))
                .andExpect(jsonPath("$.data.nickname").value("代码人"))
                .andExpect(jsonPath("$.data.email").value("coder@example.com"))
                .andExpect(jsonPath("$.data.password").doesNotExist());
    }

    @Test
    void registerFailsWhenUsernameExists() throws Exception {
        when(userMapper.selectCount(ArgumentMatchers.<Wrapper<User>>any())).thenReturn(1L);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "coder",
                                  "password": "12345678",
                                  "nickname": "代码人",
                                  "email": "coder@example.com"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(50001))
                .andExpect(jsonPath("$.message").value("用户名已存在"));
    }

    @Test
    void loginReturnsTokenAndUserInfo() throws Exception {
        when(userMapper.selectOne(ArgumentMatchers.<Wrapper<User>>any())).thenReturn(activeUser());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "coder",
                                  "password": "12345678"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.token").isNotEmpty())
                .andExpect(jsonPath("$.data.user.username").value("coder"))
                .andExpect(jsonPath("$.data.user.password").doesNotExist());
    }

    @Test
    void loginFailsWhenPasswordWrong() throws Exception {
        when(userMapper.selectOne(ArgumentMatchers.<Wrapper<User>>any())).thenReturn(activeUser());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "coder",
                                  "password": "wrong-password"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(50001))
                .andExpect(jsonPath("$.message").value("用户名或密码错误"));
    }

    @Test
    void meReturnsUnauthorizedWithoutToken() throws Exception {
        mockMvc.perform(get("/api/users/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(40100));
    }

    @Test
    void meReturnsCurrentUserWithValidToken() throws Exception {
        User user = activeUser();
        when(userMapper.selectById(1L)).thenReturn(user);
        String token = jwtTokenProvider.generateToken(user.getId(), user.getUsername());

        mockMvc.perform(get("/api/users/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.username").value("coder"))
                .andExpect(jsonPath("$.data.password").doesNotExist());
    }

    private User activeUser() {
        User user = new User();
        user.setId(1L);
        user.setUsername("coder");
        user.setPassword(passwordEncoder.encode("12345678"));
        user.setNickname("代码人");
        user.setEmail("coder@example.com");
        user.setAvatar("");
        user.setStatus(1);
        user.setCreateTime(LocalDateTime.of(2026, 5, 23, 12, 0));
        user.setIsDeleted(0);
        return user;
    }
}
