package com.example.blog.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.blog.entity.Role;
import com.example.blog.entity.User;
import com.example.blog.entity.UserRole;
import com.example.blog.mapper.RoleMapper;
import com.example.blog.mapper.UserMapper;
import com.example.blog.mapper.UserRoleMapper;
import com.example.blog.security.JwtTokenProvider;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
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

    @MockBean
    private RoleMapper roleMapper;

    @MockBean
    private UserRoleMapper userRoleMapper;

    @BeforeEach
    void setUp() {
        reset(userMapper, roleMapper, userRoleMapper);
    }

    @Test
    void registerReturnsUserInfoWithoutPasswordAndBindsDefaultUserRole() throws Exception {
        when(userMapper.selectCount(ArgumentMatchers.<Wrapper<User>>any())).thenReturn(0L);
        when(roleMapper.selectOne(ArgumentMatchers.<Wrapper<Role>>any())).thenReturn(role(1001L, "user"));
        when(userMapper.insert(any(User.class))).thenReturn(1);
        when(userRoleMapper.insert(any(UserRole.class))).thenReturn(1);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "coder",
                                  "password": "12345678",
                                  "nickname": "Coder",
                                  "email": "coder@example.com"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.username").value("coder"))
                .andExpect(jsonPath("$.data.nickname").value("Coder"))
                .andExpect(jsonPath("$.data.email").value("coder@example.com"))
                .andExpect(jsonPath("$.data.roles[0]").value("user"))
                .andExpect(jsonPath("$.data.password").doesNotExist());

        ArgumentCaptor<UserRole> userRoleCaptor = ArgumentCaptor.forClass(UserRole.class);
        verify(userRoleMapper).insert(userRoleCaptor.capture());
        assertEquals(1001L, userRoleCaptor.getValue().getRoleId());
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
                                  "nickname": "Coder",
                                  "email": "coder@example.com"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(50001));
    }

    @Test
    void loginReturnsTokenAndUserInfo() throws Exception {
        when(userMapper.selectOne(ArgumentMatchers.<Wrapper<User>>any())).thenReturn(activeUser());
        mockUserRoles("user");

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
                .andExpect(jsonPath("$.data.user.roles[0]").value("user"))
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
                .andExpect(jsonPath("$.code").value(50001));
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
        mockUserRoles("user");
        String token = jwtTokenProvider.generateToken(user.getId(), user.getUsername());

        mockMvc.perform(get("/api/users/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.username").value("coder"))
                .andExpect(jsonPath("$.data.roles[0]").value("user"))
                .andExpect(jsonPath("$.data.password").doesNotExist());
    }

    @Test
    void normalUserCannotAccessAdminUsers() throws Exception {
        User user = activeUser();
        when(userMapper.selectById(1L)).thenReturn(user);
        mockUserRoles("user");
        String token = jwtTokenProvider.generateToken(user.getId(), user.getUsername());

        mockMvc.perform(get("/api/admin/users")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(40300));
    }

    @Test
    void adminCanAccessAdminUsers() throws Exception {
        User user = activeUser();
        when(userMapper.selectById(1L)).thenReturn(user);
        Page<User> page = new Page<>(1, 10, 1);
        page.setRecords(List.of(user));
        when(userMapper.selectPage(any(Page.class), ArgumentMatchers.<Wrapper<User>>any())).thenReturn(page);
        mockUserRoles("admin");
        String token = jwtTokenProvider.generateToken(user.getId(), user.getUsername());

        mockMvc.perform(get("/api/admin/users")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").value(1));
    }

    @Test
    void superAdminCanAccessAdminUsers() throws Exception {
        User user = activeUser();
        when(userMapper.selectById(1L)).thenReturn(user);
        Page<User> page = new Page<>(1, 10, 1);
        page.setRecords(List.of(user));
        when(userMapper.selectPage(any(Page.class), ArgumentMatchers.<Wrapper<User>>any())).thenReturn(page);
        mockUserRoles("super_admin");
        String token = jwtTokenProvider.generateToken(user.getId(), user.getUsername());

        mockMvc.perform(get("/api/admin/users")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").value(1));
    }

    @Test
    void adminUsersReturnsUnauthorizedWithoutToken() throws Exception {
        mockMvc.perform(get("/api/admin/users"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(40100));
    }

    @Test
    void protectedEndpointReturnsUnauthorizedWithInvalidToken() throws Exception {
        mockMvc.perform(get("/api/users/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer invalid-token"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(40100));
    }

    @Test
    void logoutReturnsSuccessWithValidToken() throws Exception {
        User user = activeUser();
        when(userMapper.selectById(1L)).thenReturn(user);
        mockUserRoles("user");
        String token = jwtTokenProvider.generateToken(user.getId(), user.getUsername());

        mockMvc.perform(post("/api/auth/logout")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value("退出登录成功"));
    }

    @Test
    void updateCurrentUserProfileReturnsUpdatedUserInfo() throws Exception {
        User user = activeUser();
        when(userMapper.selectById(1L)).thenReturn(user);
        when(userMapper.updateById(any(User.class))).thenReturn(1);
        mockUserRoles("user");
        String token = jwtTokenProvider.generateToken(user.getId(), user.getUsername());

        mockMvc.perform(put("/api/users/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nickname": "New Coder",
                                  "email": "new-coder@example.com",
                                  "avatar": "https://example.com/avatar.png",
                                  "bio": "Java developer"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.nickname").value("New Coder"))
                .andExpect(jsonPath("$.data.email").value("new-coder@example.com"))
                .andExpect(jsonPath("$.data.avatar").value("https://example.com/avatar.png"))
                .andExpect(jsonPath("$.data.password").doesNotExist());

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userMapper).updateById(userCaptor.capture());
        assertEquals("New Coder", userCaptor.getValue().getNickname());
    }

    @Test
    void updatePasswordEncodesNewPassword() throws Exception {
        User user = activeUser();
        when(userMapper.selectById(1L)).thenReturn(user);
        when(userMapper.updateById(any(User.class))).thenReturn(1);
        mockUserRoles("user");
        String token = jwtTokenProvider.generateToken(user.getId(), user.getUsername());

        mockMvc.perform(put("/api/users/me/password")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "oldPassword": "12345678",
                                  "newPassword": "newPassword123"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value("密码修改成功"));

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userMapper).updateById(userCaptor.capture());
        String encodedPassword = userCaptor.getValue().getPassword();
        org.junit.jupiter.api.Assertions.assertNotEquals("newPassword123", encodedPassword);
        org.junit.jupiter.api.Assertions.assertTrue(passwordEncoder.matches("newPassword123", encodedPassword));
    }

    @Test
    void updatePasswordFailsWhenOldPasswordWrong() throws Exception {
        User user = activeUser();
        when(userMapper.selectById(1L)).thenReturn(user);
        mockUserRoles("user");
        String token = jwtTokenProvider.generateToken(user.getId(), user.getUsername());

        mockMvc.perform(put("/api/users/me/password")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "oldPassword": "wrong-password",
                                  "newPassword": "newPassword123"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(50001))
                .andExpect(jsonPath("$.message").value("原密码错误"));
    }

    private User activeUser() {
        User user = new User();
        user.setId(1L);
        user.setUsername("coder");
        user.setPassword(passwordEncoder.encode("12345678"));
        user.setNickname("Coder");
        user.setEmail("coder@example.com");
        user.setAvatar("");
        user.setStatus(1);
        user.setCreateTime(LocalDateTime.of(2026, 5, 23, 12, 0));
        user.setIsDeleted(0);
        return user;
    }

    private void mockUserRoles(String roleKey) {
        when(userRoleMapper.selectList(ArgumentMatchers.<Wrapper<UserRole>>any()))
                .thenReturn(List.of(userRole(100L, 1L, roleId(roleKey))));
        when(roleMapper.selectBatchIds(any())).thenReturn(List.of(role(roleId(roleKey), roleKey)));
    }

    private UserRole userRole(Long id, Long userId, Long roleId) {
        UserRole userRole = new UserRole();
        userRole.setId(id);
        userRole.setUserId(userId);
        userRole.setRoleId(roleId);
        userRole.setIsDeleted(0);
        return userRole;
    }

    private Role role(Long id, String roleKey) {
        Role role = new Role();
        role.setId(id);
        role.setRoleName(roleKey);
        role.setRoleKey(roleKey);
        role.setStatus(1);
        role.setIsDeleted(0);
        return role;
    }

    private Long roleId(String roleKey) {
        return switch (roleKey) {
            case "admin" -> 1002L;
            case "super_admin" -> 1003L;
            default -> 1001L;
        };
    }
}
