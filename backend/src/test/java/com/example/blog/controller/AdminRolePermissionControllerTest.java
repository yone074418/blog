package com.example.blog.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.example.blog.entity.Permission;
import com.example.blog.entity.Role;
import com.example.blog.entity.RolePermission;
import com.example.blog.entity.User;
import com.example.blog.entity.UserRole;
import com.example.blog.mapper.PermissionMapper;
import com.example.blog.mapper.RoleMapper;
import com.example.blog.mapper.RolePermissionMapper;
import com.example.blog.mapper.UserMapper;
import com.example.blog.mapper.UserRoleMapper;
import com.example.blog.security.JwtTokenProvider;
import java.time.LocalDateTime;
import java.util.List;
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
class AdminRolePermissionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockBean
    private UserMapper userMapper;

    @MockBean
    private RoleMapper roleMapper;

    @MockBean
    private UserRoleMapper userRoleMapper;

    @MockBean
    private PermissionMapper permissionMapper;

    @MockBean
    private RolePermissionMapper rolePermissionMapper;

    @BeforeEach
    void setUp() {
        reset(userMapper, roleMapper, userRoleMapper, permissionMapper, rolePermissionMapper);
    }

    @Test
    void adminCanListRoles() throws Exception {
        mockCurrentUserRole("admin");
        when(roleMapper.selectList(ArgumentMatchers.<Wrapper<Role>>any()))
                .thenReturn(List.of(role(1001L, "普通用户", "user"), role(1002L, "管理员", "admin")));

        mockMvc.perform(get("/api/admin/roles")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].roleKey").value("user"))
                .andExpect(jsonPath("$.data[0].isDeleted").doesNotExist());
    }

    @Test
    void adminCanListPermissions() throws Exception {
        mockCurrentUserRole("admin");
        when(permissionMapper.selectList(ArgumentMatchers.<Wrapper<Permission>>any()))
                .thenReturn(List.of(permission(3001L, "后台用户管理", "api:admin:user:manage")));

        mockMvc.perform(get("/api/admin/permissions")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].permissionKey").value("api:admin:user:manage"))
                .andExpect(jsonPath("$.data[0].isDeleted").doesNotExist());
    }

    @Test
    void adminCannotUpdateRolePermissions() throws Exception {
        mockCurrentUserRole("admin");

        mockMvc.perform(put("/api/admin/roles/1002/permissions")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "permissionIds": [3001, 3002]
                                }
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(40300));
    }

    @Test
    void superAdminCanUpdateRolePermissions() throws Exception {
        mockCurrentUserRole("super_admin");
        when(roleMapper.selectById(1002L)).thenReturn(role(1002L, "管理员", "admin"));
        when(permissionMapper.selectBatchIds(any())).thenReturn(List.of(
                permission(3001L, "后台用户管理", "api:admin:user:manage"),
                permission(3002L, "后台文章管理", "api:admin:article:manage")));
        when(rolePermissionMapper.delete(ArgumentMatchers.<Wrapper<RolePermission>>any())).thenReturn(1);
        when(rolePermissionMapper.insert(any(RolePermission.class))).thenReturn(1);

        mockMvc.perform(put("/api/admin/roles/1002/permissions")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "permissionIds": [3001, 3002]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value("角色权限更新成功"));
    }

    @Test
    void normalUserCannotListRoles() throws Exception {
        mockCurrentUserRole("user");

        mockMvc.perform(get("/api/admin/roles")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(40300));
    }

    private void mockCurrentUserRole(String roleKey) {
        when(userMapper.selectById(1L)).thenReturn(activeUser());
        when(userRoleMapper.selectList(ArgumentMatchers.<Wrapper<UserRole>>any()))
                .thenReturn(List.of(userRole(roleId(roleKey))));
        when(roleMapper.selectBatchIds(any())).thenReturn(List.of(role(roleId(roleKey), roleKey, roleKey)));
    }

    private String token() {
        return jwtTokenProvider.generateToken(1L, "coder");
    }

    private User activeUser() {
        User user = new User();
        user.setId(1L);
        user.setUsername("coder");
        user.setPassword(passwordEncoder.encode("12345678"));
        user.setNickname("Coder");
        user.setStatus(1);
        user.setCreateTime(LocalDateTime.of(2026, 5, 23, 12, 0));
        user.setIsDeleted(0);
        return user;
    }

    private UserRole userRole(Long roleId) {
        UserRole userRole = new UserRole();
        userRole.setId(1L);
        userRole.setUserId(1L);
        userRole.setRoleId(roleId);
        userRole.setIsDeleted(0);
        return userRole;
    }

    private Role role(Long id, String roleName, String roleKey) {
        Role role = new Role();
        role.setId(id);
        role.setRoleName(roleName);
        role.setRoleKey(roleKey);
        role.setDescription("");
        role.setStatus(1);
        role.setCreateTime(LocalDateTime.of(2026, 5, 23, 12, 0));
        role.setIsDeleted(0);
        return role;
    }

    private Permission permission(Long id, String permissionName, String permissionKey) {
        Permission permission = new Permission();
        permission.setId(id);
        permission.setPermissionName(permissionName);
        permission.setPermissionKey(permissionKey);
        permission.setPermissionType(3);
        permission.setParentId(0L);
        permission.setPath("/api/admin/**");
        permission.setMethod("*");
        permission.setSortOrder(1);
        permission.setStatus(1);
        permission.setCreateTime(LocalDateTime.of(2026, 5, 23, 12, 0));
        permission.setIsDeleted(0);
        return permission;
    }

    private Long roleId(String roleKey) {
        return switch (roleKey) {
            case "admin" -> 1002L;
            case "super_admin" -> 1003L;
            default -> 1001L;
        };
    }
}
