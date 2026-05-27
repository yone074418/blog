package com.example.blog.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.blog.entity.Article;
import com.example.blog.entity.ArticleTag;
import com.example.blog.entity.Category;
import com.example.blog.entity.Comment;
import com.example.blog.entity.Permission;
import com.example.blog.entity.Role;
import com.example.blog.entity.RolePermission;
import com.example.blog.entity.Tag;
import com.example.blog.entity.User;
import com.example.blog.entity.UserRole;
import com.example.blog.mapper.ArticleMapper;
import com.example.blog.mapper.ArticleTagMapper;
import com.example.blog.mapper.CategoryMapper;
import com.example.blog.mapper.CommentMapper;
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
class CommentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockBean
    private ArticleMapper articleMapper;

    @MockBean
    private CommentMapper commentMapper;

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

    @MockBean
    private ArticleTagMapper articleTagMapper;

    @MockBean
    private CategoryMapper categoryMapper;

    @MockBean
    private TagMapper tagMapper;

    @BeforeEach
    void setUp() {
        reset(articleMapper, commentMapper, userMapper, roleMapper, userRoleMapper,
                permissionMapper, rolePermissionMapper, articleTagMapper, categoryMapper, tagMapper);
    }

    @Test
    void anonymousCanListArticleCommentsAndInternalFieldsAreHidden() throws Exception {
        when(articleMapper.selectOne(ArgumentMatchers.<Wrapper<Article>>any()))
                .thenReturn(article(7001L, 10L, 1, 2L));
        Page<Comment> page = new Page<>(1, 10, 1);
        page.setRecords(List.of(comment(8001L, 7001L, 1L, "第一条评论", 1)));
        when(commentMapper.selectPage(any(Page.class), ArgumentMatchers.<Wrapper<Comment>>any()))
                .thenReturn(page);
        when(userMapper.selectById(1L)).thenReturn(user(1L, "alice"));

        mockMvc.perform(get("/api/articles/7001/comments?pageNum=1&pageSize=10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].id").value(8001))
                .andExpect(jsonPath("$.data.records[0].content").value("第一条评论"))
                .andExpect(jsonPath("$.data.records[0].userNickname").value("Nick1"))
                .andExpect(jsonPath("$.data.records[0].userAvatar").value("/avatar/1.png"))
                .andExpect(jsonPath("$.data.records[0].isDeleted").doesNotExist())
                .andExpect(jsonPath("$.data.records[0].deleteTime").doesNotExist());
    }

    @Test
    void loggedInUserCanCreateCommentAndArticleCountIncrements() throws Exception {
        mockCurrentUser(1L, "user");
        Article article = article(7001L, 10L, 1, 2L);
        when(articleMapper.selectOne(ArgumentMatchers.<Wrapper<Article>>any())).thenReturn(article);
        when(commentMapper.insert(any(Comment.class))).thenReturn(1);
        when(articleMapper.updateById(any(Article.class))).thenReturn(1);
        when(userMapper.selectById(1L)).thenReturn(user(1L, "alice"));

        mockMvc.perform(post("/api/articles/7001/comments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(1L, "alice"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "content": " 写得很好 "
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.articleId").value(7001))
                .andExpect(jsonPath("$.data.userId").value(1))
                .andExpect(jsonPath("$.data.content").value("写得很好"))
                .andExpect(jsonPath("$.data.isDeleted").doesNotExist())
                .andExpect(jsonPath("$.data.deleteTime").doesNotExist());

        ArgumentCaptor<Comment> commentCaptor = ArgumentCaptor.forClass(Comment.class);
        verify(commentMapper).insert(commentCaptor.capture());
        assertEquals(0L, commentCaptor.getValue().getParentId());
        assertEquals(0L, commentCaptor.getValue().getRootId());

        ArgumentCaptor<Article> articleCaptor = ArgumentCaptor.forClass(Article.class);
        verify(articleMapper).updateById(articleCaptor.capture());
        assertEquals(3L, articleCaptor.getValue().getCommentCount());
    }

    @Test
    void commentContentCannotBeBlank() throws Exception {
        mockCurrentUser(1L, "user");

        mockMvc.perform(post("/api/articles/7001/comments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(1L, "alice"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "content": "   "
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(40001))
                .andExpect(jsonPath("$.data.content").value("评论内容不能为空"));

        verify(commentMapper, never()).insert(any(Comment.class));
    }

    @Test
    void cannotCreateCommentForUnpublishedOrDeletedArticle() throws Exception {
        mockCurrentUser(1L, "user");
        when(articleMapper.selectOne(ArgumentMatchers.<Wrapper<Article>>any())).thenReturn(null);

        mockMvc.perform(post("/api/articles/7001/comments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(1L, "alice"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "content": "不能评论草稿"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(50001))
                .andExpect(jsonPath("$.message").value("文章不存在或未发布"));
    }

    @Test
    void commentAuthorCanDeleteOwnCommentAndCountDecrements() throws Exception {
        Comment comment = comment(8001L, 7001L, 1L, "自己的评论", 1);
        Article article = article(7001L, 10L, 1, 1L);
        mockCurrentUser(1L, "user");
        when(commentMapper.selectById(8001L)).thenReturn(comment);
        when(articleMapper.selectById(7001L)).thenReturn(article);
        when(commentMapper.updateById(any(Comment.class))).thenReturn(1);
        when(articleMapper.updateById(any(Article.class))).thenReturn(1);

        mockMvc.perform(delete("/api/comments/8001")
                        .header(HttpHeaders.AUTHORIZATION, bearer(1L, "alice")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value("评论删除成功"));

        ArgumentCaptor<Comment> commentCaptor = ArgumentCaptor.forClass(Comment.class);
        verify(commentMapper).updateById(commentCaptor.capture());
        assertEquals(1, commentCaptor.getValue().getIsDeleted());

        ArgumentCaptor<Article> articleCaptor = ArgumentCaptor.forClass(Article.class);
        verify(articleMapper).updateById(articleCaptor.capture());
        assertEquals(0L, articleCaptor.getValue().getCommentCount());
    }

    @Test
    void articleAuthorCanDeleteCommentUnderOwnArticle() throws Exception {
        Comment comment = comment(8001L, 7001L, 2L, "别人的评论", 1);
        Article article = article(7001L, 1L, 1, 4L);
        mockCurrentUser(1L, "user");
        when(commentMapper.selectById(8001L)).thenReturn(comment);
        when(articleMapper.selectById(7001L)).thenReturn(article);
        when(commentMapper.updateById(any(Comment.class))).thenReturn(1);
        when(articleMapper.updateById(any(Article.class))).thenReturn(1);

        mockMvc.perform(delete("/api/comments/8001")
                        .header(HttpHeaders.AUTHORIZATION, bearer(1L, "alice")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value("评论删除成功"));
    }

    @Test
    void normalUserCannotDeleteOthersComment() throws Exception {
        Comment comment = comment(8001L, 7001L, 2L, "别人的评论", 1);
        Article article = article(7001L, 10L, 1, 4L);
        mockCurrentUser(1L, "user");
        when(commentMapper.selectById(8001L)).thenReturn(comment);
        when(articleMapper.selectById(7001L)).thenReturn(article);

        mockMvc.perform(delete("/api/comments/8001")
                        .header(HttpHeaders.AUTHORIZATION, bearer(1L, "alice")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(50001))
                .andExpect(jsonPath("$.message").value("无权限删除该评论"));

        verify(commentMapper, never()).updateById(any(Comment.class));
    }

    @Test
    void adminCanDeleteAnyCommentAndCountNeverBelowZero() throws Exception {
        Comment comment = comment(8001L, 7001L, 2L, "任意评论", 1);
        Article article = article(7001L, 10L, 1, 0L);
        mockCurrentUser(1L, "admin");
        when(commentMapper.selectById(8001L)).thenReturn(comment);
        when(articleMapper.selectById(7001L)).thenReturn(article);
        when(commentMapper.updateById(any(Comment.class))).thenReturn(1);
        when(articleMapper.updateById(any(Article.class))).thenReturn(1);

        mockMvc.perform(delete("/api/admin/comments/8001")
                        .header(HttpHeaders.AUTHORIZATION, bearer(1L, "admin")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value("评论删除成功"));

        ArgumentCaptor<Article> articleCaptor = ArgumentCaptor.forClass(Article.class);
        verify(articleMapper).updateById(articleCaptor.capture());
        assertEquals(0L, articleCaptor.getValue().getCommentCount());
    }

    @Test
    void deletedCommentDoesNotAppearInPublicList() throws Exception {
        when(articleMapper.selectOne(ArgumentMatchers.<Wrapper<Article>>any()))
                .thenReturn(article(7001L, 10L, 1, 0L));
        Page<Comment> page = new Page<>(1, 10, 0);
        page.setRecords(List.of());
        when(commentMapper.selectPage(any(Page.class), ArgumentMatchers.<Wrapper<Comment>>any()))
                .thenReturn(page);

        mockMvc.perform(get("/api/articles/7001/comments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(0))
                .andExpect(jsonPath("$.data.records").isEmpty());
    }

    @Test
    void adminCanListComments() throws Exception {
        mockCurrentUser(1L, "admin");
        Page<Comment> page = new Page<>(1, 10, 1);
        page.setRecords(List.of(comment(8001L, 7001L, 2L, "后台评论", 1)));
        when(commentMapper.selectPage(any(Page.class), ArgumentMatchers.<Wrapper<Comment>>any()))
                .thenReturn(page);
        when(articleMapper.selectById(7001L)).thenReturn(article(7001L, 10L, 1, 1L));
        when(userMapper.selectById(2L)).thenReturn(user(2L, "bob"));

        mockMvc.perform(get("/api/admin/comments?pageNum=1&pageSize=10")
                        .header(HttpHeaders.AUTHORIZATION, bearer(1L, "admin")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].articleTitle").value("Article7001"))
                .andExpect(jsonPath("$.data.records[0].userNickname").value("Nick2"))
                .andExpect(jsonPath("$.data.records[0].isDeleted").doesNotExist())
                .andExpect(jsonPath("$.data.records[0].deleteTime").doesNotExist());
    }

    @Test
    void normalUserCannotAccessAdminCommentApi() throws Exception {
        mockCurrentUser(1L, "user");

        mockMvc.perform(get("/api/admin/comments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(1L, "alice")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(40300));
    }

    @Test
    void publicCommentListUsesPagedCommentMapper() throws Exception {
        when(articleMapper.selectOne(ArgumentMatchers.<Wrapper<Article>>any()))
                .thenReturn(article(7001L, 10L, 1, 0L));
        Page<Comment> page = new Page<>(2, 5, 0);
        page.setRecords(List.of());
        when(commentMapper.selectPage(any(Page.class), ArgumentMatchers.<Wrapper<Comment>>any()))
                .thenReturn(page);

        mockMvc.perform(get("/api/articles/7001/comments?pageNum=2&pageSize=5"))
                .andExpect(status().isOk());

        ArgumentCaptor<Page<Comment>> pageCaptor = ArgumentCaptor.forClass(Page.class);
        verify(commentMapper).selectPage(pageCaptor.capture(), ArgumentMatchers.<Wrapper<Comment>>any());
        assertEquals(2L, pageCaptor.getValue().getCurrent());
        assertEquals(5L, pageCaptor.getValue().getSize());
    }

    @Test
    void adminDeleteUsesSameLogicalDeleteRulesAsForeground() throws Exception {
        Comment comment = comment(8001L, 7001L, 2L, "待删评论", 1);
        Article article = article(7001L, 10L, 1, 2L);
        mockCurrentUser(1L, "super_admin");
        when(commentMapper.selectById(8001L)).thenReturn(comment);
        when(articleMapper.selectById(7001L)).thenReturn(article);
        when(commentMapper.updateById(any(Comment.class))).thenReturn(1);
        when(articleMapper.updateById(any(Article.class))).thenReturn(1);

        mockMvc.perform(delete("/api/admin/comments/8001")
                        .header(HttpHeaders.AUTHORIZATION, bearer(1L, "root")))
                .andExpect(status().isOk());

        ArgumentCaptor<Comment> commentCaptor = ArgumentCaptor.forClass(Comment.class);
        verify(commentMapper).updateById(commentCaptor.capture());
        assertEquals(1, commentCaptor.getValue().getIsDeleted());
        org.junit.jupiter.api.Assertions.assertNotNull(commentCaptor.getValue().getDeleteTime());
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
        article.setPublishTime(status == 1 ? LocalDateTime.of(2026, 5, 23, 12, 30) : null);
        article.setCreateTime(LocalDateTime.of(2026, 5, 23, 12, 0));
        article.setUpdateTime(LocalDateTime.of(2026, 5, 23, 12, 0));
        article.setIsDeleted(0);
        return article;
    }

    private Comment comment(Long id, Long articleId, Long userId, String content, Integer status) {
        Comment comment = new Comment();
        comment.setId(id);
        comment.setArticleId(articleId);
        comment.setUserId(userId);
        comment.setParentId(0L);
        comment.setRootId(0L);
        comment.setContent(content);
        comment.setStatus(status);
        comment.setCreateTime(LocalDateTime.of(2026, 5, 23, 13, 0));
        comment.setUpdateTime(LocalDateTime.of(2026, 5, 23, 13, 0));
        comment.setIsDeleted(0);
        return comment;
    }

    private User user(Long id, String username) {
        User user = new User();
        user.setId(id);
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode("12345678"));
        user.setNickname("Nick" + id);
        user.setAvatar("/avatar/" + id + ".png");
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

    private Long roleId(String roleKey) {
        return switch (roleKey) {
            case "admin" -> 1002L;
            case "super_admin" -> 1003L;
            default -> 1001L;
        };
    }
}
