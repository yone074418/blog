package com.example.blog.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.blog.entity.Article;
import com.example.blog.entity.ArticleFavorite;
import com.example.blog.entity.ArticleLike;
import com.example.blog.entity.Category;
import com.example.blog.entity.Comment;
import com.example.blog.entity.Role;
import com.example.blog.entity.Tag;
import com.example.blog.entity.User;
import com.example.blog.entity.UserRole;
import com.example.blog.mapper.ArticleFavoriteMapper;
import com.example.blog.mapper.ArticleLikeMapper;
import com.example.blog.mapper.ArticleMapper;
import com.example.blog.mapper.CategoryMapper;
import com.example.blog.mapper.CommentMapper;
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
class AdminManagementControllerTest {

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
    private ArticleMapper articleMapper;

    @MockBean
    private CommentMapper commentMapper;

    @MockBean
    private CategoryMapper categoryMapper;

    @MockBean
    private TagMapper tagMapper;

    @MockBean
    private ArticleLikeMapper articleLikeMapper;

    @MockBean
    private ArticleFavoriteMapper articleFavoriteMapper;

    @BeforeEach
    void setUp() {
        reset(userMapper, roleMapper, userRoleMapper, articleMapper, commentMapper,
                categoryMapper, tagMapper, articleLikeMapper, articleFavoriteMapper);
    }

    @Test
    void normalUserCannotAccessDashboard() throws Exception {
        mockCurrentUser(1L, "user");

        mockMvc.perform(get("/api/admin/dashboard")
                        .header(HttpHeaders.AUTHORIZATION, bearer(1L, "alice")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(40300));
    }

    @Test
    void adminCanAccessDashboard() throws Exception {
        mockCurrentUser(1L, "admin");
        when(userMapper.selectCount(ArgumentMatchers.<Wrapper<User>>any())).thenReturn(3L);
        when(articleMapper.selectCount(ArgumentMatchers.<Wrapper<Article>>any()))
                .thenReturn(5L, 2L, 1L);
        when(commentMapper.selectCount(ArgumentMatchers.<Wrapper<Comment>>any())).thenReturn(7L);
        when(categoryMapper.selectCount(ArgumentMatchers.<Wrapper<Category>>any())).thenReturn(4L);
        when(tagMapper.selectCount(ArgumentMatchers.<Wrapper<Tag>>any())).thenReturn(6L);
        when(articleLikeMapper.selectCount(ArgumentMatchers.<Wrapper<ArticleLike>>any())).thenReturn(8L);
        when(articleFavoriteMapper.selectCount(ArgumentMatchers.<Wrapper<ArticleFavorite>>any())).thenReturn(9L);

        mockMvc.perform(get("/api/admin/dashboard")
                        .header(HttpHeaders.AUTHORIZATION, bearer(1L, "admin")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.userTotal").value(3))
                .andExpect(jsonPath("$.data.articleTotal").value(5))
                .andExpect(jsonPath("$.data.publishedArticleTotal").value(2))
                .andExpect(jsonPath("$.data.draftArticleTotal").value(1))
                .andExpect(jsonPath("$.data.commentTotal").value(7))
                .andExpect(jsonPath("$.data.categoryTotal").value(4))
                .andExpect(jsonPath("$.data.tagTotal").value(6))
                .andExpect(jsonPath("$.data.likeTotal").value(8))
                .andExpect(jsonPath("$.data.favoriteTotal").value(9));
    }

    @Test
    void adminCanPageUsersAndInternalFieldsAreHidden() throws Exception {
        mockCurrentUser(1L, "admin");
        Page<User> page = new Page<>(1, 10, 1);
        page.setRecords(List.of(user(2L, "bob", "Bob", 1)));
        when(userMapper.selectPage(any(Page.class), ArgumentMatchers.<Wrapper<User>>any())).thenReturn(page);

        mockMvc.perform(get("/api/admin/users?pageNum=1&pageSize=10&username=bo&nickname=Bo&status=1")
                        .header(HttpHeaders.AUTHORIZATION, bearer(1L, "admin")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].username").value("bob"))
                .andExpect(jsonPath("$.data.records[0].password").doesNotExist())
                .andExpect(jsonPath("$.data.records[0].isDeleted").doesNotExist())
                .andExpect(jsonPath("$.data.records[0].deleteTime").doesNotExist());
    }

    @Test
    void adminCanViewUserDetailWithRoles() throws Exception {
        mockCurrentUser(1L, "admin");
        when(userMapper.selectById(2L)).thenReturn(user(2L, "bob", "Bob", 1));
        when(userRoleMapper.selectList(ArgumentMatchers.<Wrapper<UserRole>>any()))
                .thenReturn(List.of(userRole(1L, 1002L)), List.of(userRole(1L, 1002L)),
                        List.of(userRole(2L, 1001L)));
        when(roleMapper.selectBatchIds(any()))
                .thenReturn(List.of(role(1002L, "admin")), List.of(role(1002L, "admin")),
                        List.of(role(1001L, "user")));

        mockMvc.perform(get("/api/admin/users/2")
                        .header(HttpHeaders.AUTHORIZATION, bearer(1L, "admin")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.username").value("bob"))
                .andExpect(jsonPath("$.data.roles[0].roleKey").value("user"))
                .andExpect(jsonPath("$.data.password").doesNotExist());
    }

    @Test
    void adminCanUpdateNormalUserStatus() throws Exception {
        mockCurrentUser(1L, "admin");
        User target = user(2L, "bob", "Bob", 1);
        when(userMapper.selectById(2L)).thenReturn(target);
        when(userRoleMapper.selectList(ArgumentMatchers.<Wrapper<UserRole>>any()))
                .thenReturn(List.of(userRole(1L, 1002L)), List.of(userRole(1L, 1002L)),
                        List.of(userRole(2L, 1001L)));
        when(roleMapper.selectBatchIds(any()))
                .thenReturn(List.of(role(1002L, "admin")), List.of(role(1002L, "admin")),
                        List.of(role(1001L, "user")));
        when(userMapper.updateById(any(User.class))).thenReturn(1);

        mockMvc.perform(put("/api/admin/users/2/status")
                        .header(HttpHeaders.AUTHORIZATION, bearer(1L, "admin"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "status": 0
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value("用户状态更新成功"));

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userMapper).updateById(userCaptor.capture());
        assertEquals(0, userCaptor.getValue().getStatus());
    }

    @Test
    void adminCannotUpdateSuperAdminStatus() throws Exception {
        mockCurrentUser(1L, "admin");
        when(userMapper.selectById(2L)).thenReturn(user(2L, "root", "Root", 1));
        when(userRoleMapper.selectList(ArgumentMatchers.<Wrapper<UserRole>>any()))
                .thenReturn(List.of(userRole(1L, 1002L)), List.of(userRole(2L, 1003L)));
        when(roleMapper.selectBatchIds(any()))
                .thenReturn(List.of(role(1002L, "admin")), List.of(role(1003L, "super_admin")));

        mockMvc.perform(put("/api/admin/users/2/status")
                        .header(HttpHeaders.AUTHORIZATION, bearer(1L, "admin"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "status": 0
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(50001))
                .andExpect(jsonPath("$.message").value("普通管理员不能操作超级管理员"));
    }

    @Test
    void adminCannotUpdateUserRoles() throws Exception {
        mockCurrentUser(1L, "admin");

        mockMvc.perform(put("/api/admin/users/2/roles")
                        .header(HttpHeaders.AUTHORIZATION, bearer(1L, "admin"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "roleIds": [1001]
                                }
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(40300));
    }

    @Test
    void superAdminCanUpdateUserRoles() throws Exception {
        mockCurrentUser(1L, "super_admin");
        when(userMapper.selectById(2L)).thenReturn(user(2L, "bob", "Bob", 1));
        when(userRoleMapper.selectList(ArgumentMatchers.<Wrapper<UserRole>>any()))
                .thenReturn(List.of(userRole(1L, 1003L)), List.of(userRole(1L, 1003L)));
        when(roleMapper.selectBatchIds(any()))
                .thenReturn(List.of(role(1003L, "super_admin")), List.of(role(1003L, "super_admin")),
                        List.of(role(1001L, "user"), role(1002L, "admin")));
        when(userRoleMapper.delete(ArgumentMatchers.<Wrapper<UserRole>>any())).thenReturn(1);
        when(userRoleMapper.insert(any(UserRole.class))).thenReturn(1);

        mockMvc.perform(put("/api/admin/users/2/roles")
                        .header(HttpHeaders.AUTHORIZATION, bearer(1L, "root"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "roleIds": [1001, 1002, 1002]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value("用户角色更新成功"));
    }

    @Test
    void adminCanPageArticlesAndManageStatusAndDelete() throws Exception {
        mockCurrentUser(1L, "admin");
        Page<Article> page = new Page<>(1, 10, 1);
        page.setRecords(List.of(article(7001L, 2L, 1, 3L)));
        when(articleMapper.selectPage(any(Page.class), ArgumentMatchers.<Wrapper<Article>>any())).thenReturn(page);
        when(userMapper.selectById(2L)).thenReturn(user(2L, "bob", "Bob", 1));
        when(categoryMapper.selectById(5001L)).thenReturn(category());
        when(articleMapper.selectById(7001L)).thenReturn(article(7001L, 2L, 1, 3L));
        when(articleMapper.updateById(any(Article.class))).thenReturn(1);

        mockMvc.perform(get("/api/admin/articles?pageNum=1&pageSize=10&title=Art&authorId=2&categoryId=5001&status=1")
                        .header(HttpHeaders.AUTHORIZATION, bearer(1L, "admin")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].title").value("Article7001"))
                .andExpect(jsonPath("$.data.records[0].isDeleted").doesNotExist());

        mockMvc.perform(put("/api/admin/articles/7001/offline")
                        .header(HttpHeaders.AUTHORIZATION, bearer(1L, "admin")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value("文章下架成功"));

        mockMvc.perform(put("/api/admin/articles/7001/restore")
                        .header(HttpHeaders.AUTHORIZATION, bearer(1L, "admin")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value("文章恢复成功"));

        mockMvc.perform(delete("/api/admin/articles/7001")
                        .header(HttpHeaders.AUTHORIZATION, bearer(1L, "admin")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value("文章删除成功"));

        verify(articleMapper).softDeleteById(eq(7001L), any(LocalDateTime.class));
    }

    @Test
    void adminCategoryAndTagPaginationAndFiltersAreAvailable() throws Exception {
        mockCurrentUser(1L, "admin");
        Page<Category> categoryPage = new Page<>(1, 10, 1);
        categoryPage.setRecords(List.of(category()));
        Page<Tag> tagPage = new Page<>(1, 10, 1);
        tagPage.setRecords(List.of(tag()));
        when(categoryMapper.selectPage(any(Page.class), ArgumentMatchers.<Wrapper<Category>>any()))
                .thenReturn(categoryPage);
        when(tagMapper.selectPage(any(Page.class), ArgumentMatchers.<Wrapper<Tag>>any()))
                .thenReturn(tagPage);

        mockMvc.perform(get("/api/admin/categories?pageNum=1&pageSize=10&keyword=Java&status=1")
                        .header(HttpHeaders.AUTHORIZATION, bearer(1L, "admin")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].categoryName").value("Java"));

        mockMvc.perform(get("/api/admin/tags?pageNum=1&pageSize=10&keyword=JWT&status=1")
                        .header(HttpHeaders.AUTHORIZATION, bearer(1L, "admin")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].tagName").value("JWT"));
    }

    private void mockCurrentUser(Long userId, String roleKey) {
        when(userMapper.selectById(userId)).thenReturn(user(userId, "user" + userId, "Nick" + userId, 1));
        when(userRoleMapper.selectList(ArgumentMatchers.<Wrapper<UserRole>>any()))
                .thenReturn(List.of(userRole(userId, roleId(roleKey))));
        when(roleMapper.selectBatchIds(any())).thenReturn(List.of(role(roleId(roleKey), roleKey)));
    }

    private String bearer(Long userId, String username) {
        return "Bearer " + jwtTokenProvider.generateToken(userId, username);
    }

    private User user(Long id, String username, String nickname, Integer status) {
        User user = new User();
        user.setId(id);
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode("12345678"));
        user.setNickname(nickname);
        user.setEmail(username + "@example.com");
        user.setPhone("1380000000" + id);
        user.setAvatar("/avatar/" + id + ".png");
        user.setBio("bio");
        user.setStatus(status);
        user.setCreateTime(LocalDateTime.of(2026, 5, 23, 12, 0));
        user.setUpdateTime(LocalDateTime.of(2026, 5, 23, 12, 0));
        user.setIsDeleted(0);
        return user;
    }

    private UserRole userRole(Long userId, Long roleId) {
        UserRole userRole = new UserRole();
        userRole.setId(userId + roleId);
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
        role.setCreateTime(LocalDateTime.of(2026, 5, 23, 12, 0));
        role.setIsDeleted(0);
        return role;
    }

    private Article article(Long id, Long authorId, Integer status, Long commentCount) {
        Article article = new Article();
        article.setId(id);
        article.setAuthorId(authorId);
        article.setCategoryId(5001L);
        article.setTitle("Article" + id);
        article.setSummary("Summary");
        article.setContent("Content");
        article.setCoverImage("");
        article.setStatus(status);
        article.setIsTop(0);
        article.setCommentStatus(1);
        article.setViewCount(0L);
        article.setLikeCount(0L);
        article.setFavoriteCount(0L);
        article.setCommentCount(commentCount);
        article.setCreateTime(LocalDateTime.of(2026, 5, 23, 12, 0));
        article.setUpdateTime(LocalDateTime.of(2026, 5, 23, 12, 0));
        article.setIsDeleted(0);
        return article;
    }

    private Category category() {
        Category category = new Category();
        category.setId(5001L);
        category.setCategoryName("Java");
        category.setSlug("java");
        category.setDescription("Java category");
        category.setSortOrder(10);
        category.setStatus(1);
        category.setCreateTime(LocalDateTime.of(2026, 5, 23, 12, 0));
        category.setIsDeleted(0);
        return category;
    }

    private Tag tag() {
        Tag tag = new Tag();
        tag.setId(6001L);
        tag.setTagName("JWT");
        tag.setSlug("jwt");
        tag.setDescription("JWT tag");
        tag.setArticleCount(1);
        tag.setStatus(1);
        tag.setCreateTime(LocalDateTime.of(2026, 5, 23, 12, 0));
        tag.setIsDeleted(0);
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
