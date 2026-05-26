package com.example.blog.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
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
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.blog.entity.Article;
import com.example.blog.entity.ArticleTag;
import com.example.blog.entity.Category;
import com.example.blog.entity.Role;
import com.example.blog.entity.Tag;
import com.example.blog.entity.User;
import com.example.blog.entity.UserRole;
import com.example.blog.mapper.ArticleMapper;
import com.example.blog.mapper.ArticleTagMapper;
import com.example.blog.mapper.CategoryMapper;
import com.example.blog.mapper.PermissionMapper;
import com.example.blog.mapper.RoleMapper;
import com.example.blog.mapper.RolePermissionMapper;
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
class ArticleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockBean
    private ArticleMapper articleMapper;

    @MockBean
    private ArticleTagMapper articleTagMapper;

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

    @MockBean
    private PermissionMapper permissionMapper;

    @MockBean
    private RolePermissionMapper rolePermissionMapper;

    @BeforeEach
    void setUp() {
        reset(articleMapper, articleTagMapper, categoryMapper, tagMapper, userMapper,
                roleMapper, userRoleMapper, permissionMapper, rolePermissionMapper);
    }

    @Test
    void normalUserCanSaveDraftWithTags() throws Exception {
        mockCurrentUser(1L, "user");
        when(categoryMapper.selectById(5001L)).thenReturn(category(5001L));
        when(tagMapper.selectBatchIds(List.of(6001L, 6002L))).thenReturn(List.of(tag(6001L), tag(6002L)));
        when(articleMapper.insert(any(Article.class))).thenReturn(1);
        when(articleTagMapper.insert(any(ArticleTag.class))).thenReturn(1);

        mockMvc.perform(post("/api/articles/drafts")
                        .header(HttpHeaders.AUTHORIZATION, bearer(1L, "alice"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": " Draft Title ",
                                  "summary": "Summary",
                                  "content": "",
                                  "coverImage": "",
                                  "categoryId": 5001,
                                  "tagIds": [6001, 6002],
                                  "commentStatus": 1
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.authorId").value(1))
                .andExpect(jsonPath("$.data.title").value("Draft Title"))
                .andExpect(jsonPath("$.data.status").value(0))
                .andExpect(jsonPath("$.data.tags[0].tagName").value("Tag6001"))
                .andExpect(jsonPath("$.data.isDeleted").doesNotExist())
                .andExpect(jsonPath("$.data.deleteTime").doesNotExist());

        ArgumentCaptor<Article> articleCaptor = ArgumentCaptor.forClass(Article.class);
        verify(articleMapper).insert(articleCaptor.capture());
        assertEquals(0, articleCaptor.getValue().getStatus());
    }

    @Test
    void draftDoesNotAppearInPublicArticleList() throws Exception {
        Page<Article> emptyPage = new Page<>(1, 10, 0);
        emptyPage.setRecords(List.of());
        when(articleMapper.selectPage(any(Page.class), ArgumentMatchers.<Wrapper<Article>>any()))
                .thenReturn(emptyPage);

        mockMvc.perform(get("/api/articles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").value(0))
                .andExpect(jsonPath("$.data.records").isEmpty());
    }

    @Test
    void userCanPublishArticleAfterRequiredFieldsPass() throws Exception {
        Article draft = article(7001L, 1L, 5001L, "Title", "Content", 0, 0L);
        mockCurrentUser(1L, "user");
        when(articleMapper.selectById(7001L)).thenReturn(draft);
        when(categoryMapper.selectById(5001L)).thenReturn(category(5001L));
        when(userMapper.selectById(1L)).thenReturn(user(1L, "alice"));
        when(articleTagMapper.selectList(ArgumentMatchers.<Wrapper<ArticleTag>>any()))
                .thenReturn(List.of());
        when(articleMapper.updateById(any(Article.class))).thenReturn(1);

        mockMvc.perform(post("/api/articles/7001/publish")
                        .header(HttpHeaders.AUTHORIZATION, bearer(1L, "alice")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.status").value(1))
                .andExpect(jsonPath("$.data.publishTime").exists());

        ArgumentCaptor<Article> captor = ArgumentCaptor.forClass(Article.class);
        verify(articleMapper).updateById(captor.capture());
        assertEquals(1, captor.getValue().getStatus());
    }

    @Test
    void publishRequiresTitleContentAndCategory() throws Exception {
        mockCurrentUser(1L, "user");
        when(articleMapper.selectById(7001L)).thenReturn(article(7001L, 1L, null, "", "", 0, 0L));

        mockMvc.perform(post("/api/articles/7001/publish")
                        .header(HttpHeaders.AUTHORIZATION, bearer(1L, "alice")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(50001))
                .andExpect(jsonPath("$.message").value("文章标题不能为空"));

        when(articleMapper.selectById(7002L)).thenReturn(article(7002L, 1L, null, "Title", "", 0, 0L));
        mockMvc.perform(post("/api/articles/7002/publish")
                        .header(HttpHeaders.AUTHORIZATION, bearer(1L, "alice")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("文章正文不能为空"));

        when(articleMapper.selectById(7003L)).thenReturn(article(7003L, 1L, null, "Title", "Content", 0, 0L));
        mockMvc.perform(post("/api/articles/7003/publish")
                        .header(HttpHeaders.AUTHORIZATION, bearer(1L, "alice")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("文章分类不能为空"));
    }

    @Test
    void anonymousCanListAndGetPublishedArticleAndDetailIncrementsViewCount() throws Exception {
        Article published = article(7001L, 1L, 5001L, "Published", "Body", 1, 9L);
        Page<Article> page = new Page<>(1, 10, 1);
        page.setRecords(List.of(published));
        when(articleMapper.selectPage(any(Page.class), ArgumentMatchers.<Wrapper<Article>>any()))
                .thenReturn(page);
        when(articleMapper.selectOne(ArgumentMatchers.<Wrapper<Article>>any())).thenReturn(published);
        when(articleMapper.updateById(any(Article.class))).thenReturn(1);
        when(userMapper.selectById(1L)).thenReturn(user(1L, "alice"));
        when(categoryMapper.selectById(5001L)).thenReturn(category(5001L));
        when(articleTagMapper.selectList(ArgumentMatchers.<Wrapper<ArticleTag>>any()))
                .thenReturn(List.of(articleTag(7001L, 6001L)));
        when(tagMapper.selectBatchIds(List.of(6001L))).thenReturn(List.of(tag(6001L)));

        mockMvc.perform(get("/api/articles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].title").value("Published"))
                .andExpect(jsonPath("$.data.records[0].content").doesNotExist())
                .andExpect(jsonPath("$.data.records[0].isDeleted").doesNotExist());

        mockMvc.perform(get("/api/articles/7001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(7001))
                .andExpect(jsonPath("$.data.content").value("Body"))
                .andExpect(jsonPath("$.data.viewCount").value(10))
                .andExpect(jsonPath("$.data.tags[0].tagName").value("Tag6001"))
                .andExpect(jsonPath("$.data.isDeleted").doesNotExist())
                .andExpect(jsonPath("$.data.deleteTime").doesNotExist());

        ArgumentCaptor<Article> captor = ArgumentCaptor.forClass(Article.class);
        verify(articleMapper, atLeastOnce()).updateById(captor.capture());
        assertEquals(10L, captor.getValue().getViewCount());
    }

    @Test
    void editRequiresOwnerOrAdmin() throws Exception {
        Article article = article(7001L, 2L, 5001L, "Old", "Old Body", 1, 0L);
        when(articleMapper.selectById(7001L)).thenReturn(article);
        when(categoryMapper.selectById(5001L)).thenReturn(category(5001L));
        when(articleMapper.updateById(any(Article.class))).thenReturn(1);

        mockCurrentUser(1L, "user");
        mockMvc.perform(put("/api/articles/7001")
                        .header(HttpHeaders.AUTHORIZATION, bearer(1L, "alice"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(50001))
                .andExpect(jsonPath("$.message").value("无权限编辑该文章"));

        mockCurrentUser(2L, "user");
        when(userMapper.selectById(2L)).thenReturn(user(2L, "bob"));
        mockMvc.perform(put("/api/articles/7001")
                        .header(HttpHeaders.AUTHORIZATION, bearer(2L, "bob"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.title").value("New Title"));

        article.setAuthorId(2L);
        mockCurrentUser(1L, "admin");
        when(userMapper.selectById(2L)).thenReturn(user(2L, "bob"));
        mockMvc.perform(put("/api/articles/7001")
                        .header(HttpHeaders.AUTHORIZATION, bearer(1L, "admin"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.title").value("New Title"));
    }

    @Test
    void deleteRequiresOwnerOrAdminAndUsesLogicalDelete() throws Exception {
        Article article = article(7001L, 2L, 5001L, "Title", "Body", 1, 0L);
        when(articleMapper.selectById(7001L)).thenReturn(article);
        when(articleMapper.updateById(any(Article.class))).thenReturn(1);

        mockCurrentUser(1L, "user");
        mockMvc.perform(delete("/api/articles/7001")
                        .header(HttpHeaders.AUTHORIZATION, bearer(1L, "alice")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("无权限删除该文章"));

        mockCurrentUser(2L, "user");
        mockMvc.perform(delete("/api/articles/7001")
                        .header(HttpHeaders.AUTHORIZATION, bearer(2L, "bob")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value("文章删除成功"));

        article.setIsDeleted(0);
        mockCurrentUser(1L, "admin");
        mockMvc.perform(delete("/api/articles/7001")
                        .header(HttpHeaders.AUTHORIZATION, bearer(1L, "admin")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value("文章删除成功"));

        ArgumentCaptor<Article> captor = ArgumentCaptor.forClass(Article.class);
        verify(articleMapper, atLeastOnce()).updateById(captor.capture());
        assertEquals(1, captor.getValue().getIsDeleted());
    }

    @Test
    void myArticlesIncludesOwnDraftsAndPublishedArticles() throws Exception {
        mockCurrentUser(1L, "user");
        Page<Article> page = new Page<>(1, 10, 2);
        page.setRecords(List.of(
                article(7001L, 1L, null, "Draft", "Draft Body", 0, 0L),
                article(7002L, 1L, 5001L, "Published", "Body", 1, 0L)));
        when(articleMapper.selectPage(any(Page.class), ArgumentMatchers.<Wrapper<Article>>any()))
                .thenReturn(page);
        when(userMapper.selectById(1L)).thenReturn(user(1L, "alice"));
        when(categoryMapper.selectById(5001L)).thenReturn(category(5001L));
        when(articleTagMapper.selectList(ArgumentMatchers.<Wrapper<ArticleTag>>any())).thenReturn(List.of());

        mockMvc.perform(get("/api/users/me/articles")
                        .header(HttpHeaders.AUTHORIZATION, bearer(1L, "alice")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(2))
                .andExpect(jsonPath("$.data.records[0].status").value(0))
                .andExpect(jsonPath("$.data.records[1].status").value(1));
    }

    @Test
    void previewReturnsTransientArticleWithoutSaving() throws Exception {
        mockCurrentUser(1L, "user");
        when(categoryMapper.selectById(5001L)).thenReturn(category(5001L));
        when(tagMapper.selectBatchIds(List.of(6001L))).thenReturn(List.of(tag(6001L)));

        mockMvc.perform(post("/api/articles/preview")
                        .header(HttpHeaders.AUTHORIZATION, bearer(1L, "alice"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Preview",
                                  "summary": "Preview summary",
                                  "content": "Preview body",
                                  "coverImage": "",
                                  "categoryId": 5001,
                                  "tagIds": [6001],
                                  "commentStatus": 1
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.title").value("Preview"))
                .andExpect(jsonPath("$.data.categoryName").value("Category5001"))
                .andExpect(jsonPath("$.data.tags[0].id").value(6001));
    }

    private String updateJson() {
        return """
                {
                  "title": "New Title",
                  "summary": "New summary",
                  "content": "New body",
                  "coverImage": "",
                  "categoryId": 5001,
                  "tagIds": [],
                  "commentStatus": 1
                }
                """;
    }

    private void mockCurrentUser(Long userId, String roleKey) {
        when(userMapper.selectById(userId)).thenReturn(user(userId, "user" + userId));
        when(userRoleMapper.selectList(ArgumentMatchers.<Wrapper<UserRole>>any()))
                .thenReturn(List.of(userRole(userId, roleId(roleKey))));
        when(roleMapper.selectBatchIds(any())).thenReturn(List.of(role(roleId(roleKey), roleKey)));
    }

    private String bearer(Long userId, String username) {
        return "Bearer " + jwtTokenProvider.generateToken(userId, username);
    }

    private User user(Long id, String username) {
        User user = new User();
        user.setId(id);
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode("12345678"));
        user.setNickname("Nick" + id);
        user.setStatus(1);
        user.setIsDeleted(0);
        user.setCreateTime(LocalDateTime.of(2026, 5, 23, 12, 0));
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
        role.setIsDeleted(0);
        return role;
    }

    private Article article(Long id, Long authorId, Long categoryId, String title, String content, Integer status,
            Long viewCount) {
        Article article = new Article();
        article.setId(id);
        article.setAuthorId(authorId);
        article.setCategoryId(categoryId);
        article.setTitle(title);
        article.setSummary("Summary");
        article.setContent(content);
        article.setCoverImage("");
        article.setStatus(status);
        article.setIsTop(0);
        article.setCommentStatus(1);
        article.setViewCount(viewCount);
        article.setLikeCount(0L);
        article.setFavoriteCount(0L);
        article.setCommentCount(0L);
        article.setPublishTime(status == 1 ? LocalDateTime.of(2026, 5, 23, 12, 30) : null);
        article.setCreateTime(LocalDateTime.of(2026, 5, 23, 12, 0));
        article.setUpdateTime(LocalDateTime.of(2026, 5, 23, 12, 0));
        article.setIsDeleted(0);
        return article;
    }

    private Category category(Long id) {
        Category category = new Category();
        category.setId(id);
        category.setCategoryName("Category" + id);
        category.setSlug("category-" + id);
        category.setStatus(1);
        category.setIsDeleted(0);
        return category;
    }

    private Tag tag(Long id) {
        Tag tag = new Tag();
        tag.setId(id);
        tag.setTagName("Tag" + id);
        tag.setSlug("tag-" + id);
        tag.setStatus(1);
        tag.setIsDeleted(0);
        tag.setArticleCount(0);
        return tag;
    }

    private ArticleTag articleTag(Long articleId, Long tagId) {
        ArticleTag articleTag = new ArticleTag();
        articleTag.setId(articleId + tagId);
        articleTag.setArticleId(articleId);
        articleTag.setTagId(tagId);
        articleTag.setIsDeleted(0);
        return articleTag;
    }

    private Long roleId(String roleKey) {
        return switch (roleKey) {
            case "admin" -> 1002L;
            case "super_admin" -> 1003L;
            default -> 1001L;
        };
    }
}
