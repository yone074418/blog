package com.example.blog.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.blog.entity.Category;
import com.example.blog.entity.Role;
import com.example.blog.entity.Tag;
import com.example.blog.entity.User;
import com.example.blog.entity.UserRole;
import com.example.blog.mapper.CategoryMapper;
import com.example.blog.mapper.RoleMapper;
import com.example.blog.mapper.TagMapper;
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
class CategoryTagControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockBean
    private CategoryMapper categoryMapper;

    @MockBean
    private TagMapper tagMapper;

    @MockBean
    private UserMapper userMapper;

    @MockBean
    private RoleMapper roleMapper;

    @MockBean
    private UserRoleMapper userRoleMapper;

    @BeforeEach
    void setUp() {
        reset(categoryMapper, tagMapper, userMapper, roleMapper, userRoleMapper);
    }

    @Test
    void anonymousCanListEnabledCategoriesOnly() throws Exception {
        when(categoryMapper.selectList(ArgumentMatchers.<Wrapper<Category>>any()))
                .thenReturn(List.of(category(5001L, "Java", "java", 10, 1, 0)));

        mockMvc.perform(get("/api/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].categoryName").value("Java"))
                .andExpect(jsonPath("$.data[0].slug").value("java"))
                .andExpect(jsonPath("$.data[0].isDeleted").doesNotExist())
                .andExpect(jsonPath("$.data[0].deleteTime").doesNotExist());
    }

    @Test
    void anonymousCanGetEnabledCategoryDetail() throws Exception {
        when(categoryMapper.selectOne(ArgumentMatchers.<Wrapper<Category>>any()))
                .thenReturn(category(5001L, "Java", "java", 10, 1, 0));

        mockMvc.perform(get("/api/categories/5001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(5001))
                .andExpect(jsonPath("$.data.categoryName").value("Java"))
                .andExpect(jsonPath("$.data.isDeleted").doesNotExist());
    }

    @Test
    void anonymousCanListEnabledTagsOnly() throws Exception {
        when(tagMapper.selectList(ArgumentMatchers.<Wrapper<Tag>>any()))
                .thenReturn(List.of(tag(6001L, "Spring Boot", "spring-boot", 5, 1, 0)));

        mockMvc.perform(get("/api/tags"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].tagName").value("Spring Boot"))
                .andExpect(jsonPath("$.data[0].articleCount").value(5))
                .andExpect(jsonPath("$.data[0].isDeleted").doesNotExist())
                .andExpect(jsonPath("$.data[0].deleteTime").doesNotExist());
    }

    @Test
    void anonymousCanGetEnabledTagDetail() throws Exception {
        when(tagMapper.selectOne(ArgumentMatchers.<Wrapper<Tag>>any()))
                .thenReturn(tag(6001L, "Spring Boot", "spring-boot", 5, 1, 0));

        mockMvc.perform(get("/api/tags/6001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(6001))
                .andExpect(jsonPath("$.data.tagName").value("Spring Boot"))
                .andExpect(jsonPath("$.data.isDeleted").doesNotExist());
    }

    @Test
    void normalUserCannotAccessAdminCategoryOrTagApis() throws Exception {
        mockCurrentUserRole("user");

        mockMvc.perform(get("/api/admin/categories")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(40300));

        mockMvc.perform(get("/api/admin/tags")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(40300));
    }

    @Test
    void adminAndSuperAdminCanAccessAdminLists() throws Exception {
        Page<Category> categoryPage = new Page<>(1, 10, 1);
        categoryPage.setRecords(List.of(category(5001L, "Java", "java", 10, 1, 0)));
        Page<Tag> tagPage = new Page<>(1, 10, 1);
        tagPage.setRecords(List.of(tag(6001L, "JWT", "jwt", 0, 1, 0)));
        when(categoryMapper.selectPage(any(Page.class), ArgumentMatchers.<Wrapper<Category>>any()))
                .thenReturn(categoryPage);
        when(tagMapper.selectPage(any(Page.class), ArgumentMatchers.<Wrapper<Tag>>any()))
                .thenReturn(tagPage);

        mockCurrentUserRole("admin");
        mockMvc.perform(get("/api/admin/categories")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.records[0].categoryName").value("Java"));

        mockCurrentUserRole("super_admin");
        mockMvc.perform(get("/api/admin/tags")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.records[0].tagName").value("JWT"));
    }

    @Test
    void categoryCrudUsesBusinessValidationAndLogicalDelete() throws Exception {
        mockCurrentUserRole("admin");
        when(categoryMapper.selectCount(ArgumentMatchers.<Wrapper<Category>>any())).thenReturn(0L);
        when(categoryMapper.insert(any(Category.class))).thenReturn(1);
        when(categoryMapper.selectById(5001L)).thenReturn(category(5001L, "Java", "java", 10, 1, 0));
        when(categoryMapper.updateById(any(Category.class))).thenReturn(1);
        when(categoryMapper.deleteById(5001L)).thenReturn(1);

        mockMvc.perform(post("/api/admin/categories")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "categoryName": "Architecture",
                                  "slug": "architecture",
                                  "description": "Architecture notes",
                                  "sortOrder": 60,
                                  "status": 1
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.categoryName").value("Architecture"));

        mockMvc.perform(put("/api/admin/categories/5001")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "categoryName": "Java Core",
                                  "slug": "java-core",
                                  "description": "Core Java",
                                  "sortOrder": 15,
                                  "status": 1
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.categoryName").value("Java Core"));

        mockMvc.perform(delete("/api/admin/categories/5001")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value("分类删除成功"));

        ArgumentCaptor<Category> categoryCaptor = ArgumentCaptor.forClass(Category.class);
        verify(categoryMapper).updateById(categoryCaptor.capture());
        assertEquals("Java Core", categoryCaptor.getValue().getCategoryName());
        verify(categoryMapper).deleteById(5001L);
    }

    @Test
    void tagCrudUsesBusinessValidationAndLogicalDelete() throws Exception {
        mockCurrentUserRole("admin");
        when(tagMapper.selectCount(ArgumentMatchers.<Wrapper<Tag>>any())).thenReturn(0L);
        when(tagMapper.insert(any(Tag.class))).thenReturn(1);
        when(tagMapper.selectById(6001L)).thenReturn(tag(6001L, "JWT", "jwt", 0, 1, 0));
        when(tagMapper.updateById(any(Tag.class))).thenReturn(1);
        when(tagMapper.deleteById(6001L)).thenReturn(1);

        mockMvc.perform(post("/api/admin/tags")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "tagName": "Security",
                                  "slug": "security",
                                  "description": "Security notes",
                                  "status": 1
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.tagName").value("Security"));

        mockMvc.perform(put("/api/admin/tags/6001")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "tagName": "JWT Token",
                                  "slug": "jwt-token",
                                  "description": "JWT notes",
                                  "status": 1
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.tagName").value("JWT Token"));

        mockMvc.perform(delete("/api/admin/tags/6001")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value("标签删除成功"));

        ArgumentCaptor<Tag> tagCaptor = ArgumentCaptor.forClass(Tag.class);
        verify(tagMapper).updateById(tagCaptor.capture());
        assertEquals("JWT Token", tagCaptor.getValue().getTagName());
        verify(tagMapper).deleteById(6001L);
    }

    @Test
    void duplicateCategoryNameOrSlugReturnsBusinessError() throws Exception {
        mockCurrentUserRole("admin");
        when(categoryMapper.selectCount(ArgumentMatchers.<Wrapper<Category>>any())).thenReturn(1L);

        mockMvc.perform(post("/api/admin/categories")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "categoryName": "Java",
                                  "slug": "java",
                                  "description": "",
                                  "sortOrder": 10,
                                  "status": 1
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(50001))
                .andExpect(jsonPath("$.message").value("分类名称已存在"));
    }

    @Test
    void duplicateTagNameOrSlugReturnsBusinessError() throws Exception {
        mockCurrentUserRole("admin");
        when(tagMapper.selectCount(ArgumentMatchers.<Wrapper<Tag>>any())).thenReturn(1L);

        mockMvc.perform(post("/api/admin/tags")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "tagName": "JWT",
                                  "slug": "jwt",
                                  "description": "",
                                  "status": 1
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(50001))
                .andExpect(jsonPath("$.message").value("标签名称已存在"));
    }

    private void mockCurrentUserRole(String roleKey) {
        when(userMapper.selectById(1L)).thenReturn(activeUser());
        when(userRoleMapper.selectList(ArgumentMatchers.<Wrapper<UserRole>>any()))
                .thenReturn(List.of(userRole(roleId(roleKey))));
        when(roleMapper.selectBatchIds(any())).thenReturn(List.of(role(roleId(roleKey), roleKey)));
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

    private Role role(Long id, String roleKey) {
        Role role = new Role();
        role.setId(id);
        role.setRoleName(roleKey);
        role.setRoleKey(roleKey);
        role.setStatus(1);
        role.setIsDeleted(0);
        return role;
    }

    private Category category(Long id, String name, String slug, Integer sortOrder, Integer status, Integer isDeleted) {
        Category category = new Category();
        category.setId(id);
        category.setCategoryName(name);
        category.setSlug(slug);
        category.setDescription(name + " category");
        category.setSortOrder(sortOrder);
        category.setStatus(status);
        category.setCreateTime(LocalDateTime.of(2026, 5, 23, 12, 0));
        category.setIsDeleted(isDeleted);
        return category;
    }

    private Tag tag(Long id, String name, String slug, Integer articleCount, Integer status, Integer isDeleted) {
        Tag tag = new Tag();
        tag.setId(id);
        tag.setTagName(name);
        tag.setSlug(slug);
        tag.setDescription(name + " tag");
        tag.setArticleCount(articleCount);
        tag.setStatus(status);
        tag.setCreateTime(LocalDateTime.of(2026, 5, 23, 12, 0));
        tag.setIsDeleted(isDeleted);
        return tag;
    }

    private Long roleId(String roleKey) {
        return switch (roleKey) {
            case "admin" -> 1002L;
            case "super_admin" -> 1003L;
            default -> 1001L;
        };
    }
}
