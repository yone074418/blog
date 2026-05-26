package com.example.blog.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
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
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.blog.entity.Article;
import com.example.blog.entity.ArticleFavorite;
import com.example.blog.entity.ArticleLike;
import com.example.blog.entity.ArticleTag;
import com.example.blog.entity.Category;
import com.example.blog.entity.Role;
import com.example.blog.entity.Tag;
import com.example.blog.entity.User;
import com.example.blog.entity.UserRole;
import com.example.blog.mapper.ArticleFavoriteMapper;
import com.example.blog.mapper.ArticleLikeMapper;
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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ArticleInteractionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockBean
    private ArticleMapper articleMapper;

    @MockBean
    private ArticleLikeMapper articleLikeMapper;

    @MockBean
    private ArticleFavoriteMapper articleFavoriteMapper;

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
        reset(articleMapper, articleLikeMapper, articleFavoriteMapper, articleTagMapper, categoryMapper, tagMapper,
                userMapper, roleMapper, userRoleMapper, permissionMapper, rolePermissionMapper);
    }

    @Test
    void loggedInUserCanLikeArticleAndIncrementLikeCount() throws Exception {
        Article article = article(7001L, 2L, "Published", 1, 0, 2L, 0L);
        mockCurrentUser(1L);
        when(articleMapper.selectOne(ArgumentMatchers.<Wrapper<Article>>any())).thenReturn(article);
        when(articleLikeMapper.selectOne(ArgumentMatchers.<Wrapper<ArticleLike>>any())).thenReturn(null);
        when(articleLikeMapper.insert(any(ArticleLike.class))).thenReturn(1);
        when(articleMapper.updateById(any(Article.class))).thenReturn(1);

        mockMvc.perform(post("/api/articles/7001/like")
                        .header(HttpHeaders.AUTHORIZATION, bearer(1L, "alice")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value("点赞成功"));

        ArgumentCaptor<ArticleLike> likeCaptor = ArgumentCaptor.forClass(ArticleLike.class);
        verify(articleLikeMapper).insert(likeCaptor.capture());
        assertEquals(7001L, likeCaptor.getValue().getArticleId());
        assertEquals(1L, likeCaptor.getValue().getUserId());
        assertEquals(1, likeCaptor.getValue().getStatus());

        ArgumentCaptor<Article> articleCaptor = ArgumentCaptor.forClass(Article.class);
        verify(articleMapper).updateById(articleCaptor.capture());
        assertEquals(3L, articleCaptor.getValue().getLikeCount());
    }

    @Test
    void anonymousCannotLikeArticle() throws Exception {
        mockMvc.perform(post("/api/articles/7001/like"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(40100));
    }

    @Test
    void cannotLikeUnpublishedOrDeletedArticle() throws Exception {
        mockCurrentUser(1L);
        when(articleMapper.selectOne(ArgumentMatchers.<Wrapper<Article>>any())).thenReturn(null);

        mockMvc.perform(post("/api/articles/7001/like")
                        .header(HttpHeaders.AUTHORIZATION, bearer(1L, "alice")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(50001))
                .andExpect(jsonPath("$.message").value("文章不存在或未发布"));

        verify(articleLikeMapper, never()).insert(any(ArticleLike.class));
        verify(articleMapper, never()).updateById(any(Article.class));
    }

    @Test
    void repeatLikeDoesNotCreateDuplicateOrIncrementAgain() throws Exception {
        mockCurrentUser(1L);
        when(articleMapper.selectOne(ArgumentMatchers.<Wrapper<Article>>any()))
                .thenReturn(article(7001L, 2L, "Published", 1, 0, 2L, 0L));
        when(articleLikeMapper.selectOne(ArgumentMatchers.<Wrapper<ArticleLike>>any()))
                .thenReturn(articleLike(9001L, 7001L, 1L, 1));

        mockMvc.perform(post("/api/articles/7001/like")
                        .header(HttpHeaders.AUTHORIZATION, bearer(1L, "alice")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value("点赞成功"));

        verify(articleLikeMapper, never()).insert(any(ArticleLike.class));
        verify(articleMapper, never()).updateById(any(Article.class));
    }

    @Test
    void unlikeArticleDecrementsLikeCountAndNeverBelowZero() throws Exception {
        mockCurrentUser(1L);
        Article article = article(7001L, 2L, "Published", 1, 0, 1L, 0L);
        when(articleMapper.selectById(7001L)).thenReturn(article);
        when(articleLikeMapper.selectOne(ArgumentMatchers.<Wrapper<ArticleLike>>any()))
                .thenReturn(articleLike(9001L, 7001L, 1L, 1));
        when(articleLikeMapper.updateById(any(ArticleLike.class))).thenReturn(1);
        when(articleMapper.updateById(any(Article.class))).thenReturn(1);

        mockMvc.perform(delete("/api/articles/7001/like")
                        .header(HttpHeaders.AUTHORIZATION, bearer(1L, "alice")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value("取消点赞成功"));

        ArgumentCaptor<Article> articleCaptor = ArgumentCaptor.forClass(Article.class);
        verify(articleMapper).updateById(articleCaptor.capture());
        assertEquals(0L, articleCaptor.getValue().getLikeCount());

        article.setLikeCount(0L);
        when(articleLikeMapper.selectOne(ArgumentMatchers.<Wrapper<ArticleLike>>any()))
                .thenReturn(articleLike(9002L, 7001L, 1L, 1));

        mockMvc.perform(delete("/api/articles/7001/like")
                        .header(HttpHeaders.AUTHORIZATION, bearer(1L, "alice")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value("取消点赞成功"));

        verify(articleMapper, org.mockito.Mockito.times(2)).updateById(articleCaptor.capture());
        assertEquals(0L, articleCaptor.getValue().getLikeCount());
    }

    @Test
    void repeatUnlikeDoesNotFail() throws Exception {
        mockCurrentUser(1L);
        when(articleMapper.selectById(7001L)).thenReturn(article(7001L, 2L, "Published", 1, 0, 0L, 0L));
        when(articleLikeMapper.selectOne(ArgumentMatchers.<Wrapper<ArticleLike>>any())).thenReturn(null);

        mockMvc.perform(delete("/api/articles/7001/like")
                        .header(HttpHeaders.AUTHORIZATION, bearer(1L, "alice")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value("取消点赞成功"));

        verify(articleLikeMapper, never()).updateById(any(ArticleLike.class));
        verify(articleMapper, never()).updateById(any(Article.class));
    }

    @Test
    void loggedInUserCanFavoriteArticleAndIncrementFavoriteCount() throws Exception {
        Article article = article(7001L, 2L, "Published", 1, 0, 0L, 4L);
        mockCurrentUser(1L);
        when(articleMapper.selectOne(ArgumentMatchers.<Wrapper<Article>>any())).thenReturn(article);
        when(articleFavoriteMapper.selectOne(ArgumentMatchers.<Wrapper<ArticleFavorite>>any())).thenReturn(null);
        when(articleFavoriteMapper.insert(any(ArticleFavorite.class))).thenReturn(1);
        when(articleMapper.updateById(any(Article.class))).thenReturn(1);

        mockMvc.perform(post("/api/articles/7001/favorite")
                        .header(HttpHeaders.AUTHORIZATION, bearer(1L, "alice")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value("收藏成功"));

        ArgumentCaptor<ArticleFavorite> favoriteCaptor = ArgumentCaptor.forClass(ArticleFavorite.class);
        verify(articleFavoriteMapper).insert(favoriteCaptor.capture());
        assertEquals(7001L, favoriteCaptor.getValue().getArticleId());
        assertEquals(1L, favoriteCaptor.getValue().getUserId());
        assertEquals(1, favoriteCaptor.getValue().getStatus());

        ArgumentCaptor<Article> articleCaptor = ArgumentCaptor.forClass(Article.class);
        verify(articleMapper).updateById(articleCaptor.capture());
        assertEquals(5L, articleCaptor.getValue().getFavoriteCount());
    }

    @Test
    void anonymousCannotFavoriteArticle() throws Exception {
        mockMvc.perform(post("/api/articles/7001/favorite"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(40100));
    }

    @Test
    void cannotFavoriteUnpublishedOrDeletedArticle() throws Exception {
        mockCurrentUser(1L);
        when(articleMapper.selectOne(ArgumentMatchers.<Wrapper<Article>>any())).thenReturn(null);

        mockMvc.perform(post("/api/articles/7001/favorite")
                        .header(HttpHeaders.AUTHORIZATION, bearer(1L, "alice")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(50001))
                .andExpect(jsonPath("$.message").value("文章不存在或未发布"));

        verify(articleFavoriteMapper, never()).insert(any(ArticleFavorite.class));
        verify(articleMapper, never()).updateById(any(Article.class));
    }

    @Test
    void repeatFavoriteDoesNotCreateDuplicateOrIncrementAgain() throws Exception {
        mockCurrentUser(1L);
        when(articleMapper.selectOne(ArgumentMatchers.<Wrapper<Article>>any()))
                .thenReturn(article(7001L, 2L, "Published", 1, 0, 0L, 4L));
        when(articleFavoriteMapper.selectOne(ArgumentMatchers.<Wrapper<ArticleFavorite>>any()))
                .thenReturn(articleFavorite(9101L, 7001L, 1L, 1));

        mockMvc.perform(post("/api/articles/7001/favorite")
                        .header(HttpHeaders.AUTHORIZATION, bearer(1L, "alice")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value("收藏成功"));

        verify(articleFavoriteMapper, never()).insert(any(ArticleFavorite.class));
        verify(articleMapper, never()).updateById(any(Article.class));
    }

    @Test
    void unfavoriteArticleDecrementsFavoriteCountAndNeverBelowZero() throws Exception {
        mockCurrentUser(1L);
        Article article = article(7001L, 2L, "Published", 1, 0, 0L, 1L);
        when(articleMapper.selectById(7001L)).thenReturn(article);
        when(articleFavoriteMapper.selectOne(ArgumentMatchers.<Wrapper<ArticleFavorite>>any()))
                .thenReturn(articleFavorite(9101L, 7001L, 1L, 1));
        when(articleFavoriteMapper.updateById(any(ArticleFavorite.class))).thenReturn(1);
        when(articleMapper.updateById(any(Article.class))).thenReturn(1);

        mockMvc.perform(delete("/api/articles/7001/favorite")
                        .header(HttpHeaders.AUTHORIZATION, bearer(1L, "alice")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value("取消收藏成功"));

        ArgumentCaptor<Article> articleCaptor = ArgumentCaptor.forClass(Article.class);
        verify(articleMapper).updateById(articleCaptor.capture());
        assertEquals(0L, articleCaptor.getValue().getFavoriteCount());

        article.setFavoriteCount(0L);
        when(articleFavoriteMapper.selectOne(ArgumentMatchers.<Wrapper<ArticleFavorite>>any()))
                .thenReturn(articleFavorite(9102L, 7001L, 1L, 1));

        mockMvc.perform(delete("/api/articles/7001/favorite")
                        .header(HttpHeaders.AUTHORIZATION, bearer(1L, "alice")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value("取消收藏成功"));

        verify(articleMapper, org.mockito.Mockito.times(2)).updateById(articleCaptor.capture());
        assertEquals(0L, articleCaptor.getValue().getFavoriteCount());
    }

    @Test
    void repeatUnfavoriteDoesNotFail() throws Exception {
        mockCurrentUser(1L);
        when(articleMapper.selectById(7001L)).thenReturn(article(7001L, 2L, "Published", 1, 0, 0L, 0L));
        when(articleFavoriteMapper.selectOne(ArgumentMatchers.<Wrapper<ArticleFavorite>>any())).thenReturn(null);

        mockMvc.perform(delete("/api/articles/7001/favorite")
                        .header(HttpHeaders.AUTHORIZATION, bearer(1L, "alice")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value("取消收藏成功"));

        verify(articleFavoriteMapper, never()).updateById(any(ArticleFavorite.class));
        verify(articleMapper, never()).updateById(any(Article.class));
    }

    @Test
    void myFavoritesReturnsOnlyCurrentUsersPublishedAndNotDeletedArticlesWithoutInternalFields() throws Exception {
        mockCurrentUser(1L);
        Article published = article(7001L, 2L, "Published", 1, 0, 3L, 4L);
        Page<Article> page = new Page<>(1, 10, 1);
        page.setRecords(List.of(published));
        when(articleMapper.selectPage(any(Page.class), ArgumentMatchers.<Wrapper<Article>>any()))
                .thenReturn(page);
        when(userMapper.selectById(2L)).thenReturn(user(2L, "author"));
        when(categoryMapper.selectById(5001L)).thenReturn(category(5001L));
        when(articleTagMapper.selectList(ArgumentMatchers.<Wrapper<ArticleTag>>any()))
                .thenReturn(List.of(articleTag(7001L, 6001L)));
        when(tagMapper.selectBatchIds(List.of(6001L))).thenReturn(List.of(tag(6001L)));

        mockMvc.perform(get("/api/users/me/favorites?pageNum=1&pageSize=10")
                        .header(HttpHeaders.AUTHORIZATION, bearer(1L, "alice")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].id").value(7001))
                .andExpect(jsonPath("$.data.records[0].title").value("Published"))
                .andExpect(jsonPath("$.data.records[0].content").doesNotExist())
                .andExpect(jsonPath("$.data.records[0].isDeleted").doesNotExist())
                .andExpect(jsonPath("$.data.records[0].deleteTime").doesNotExist());
    }

    private void mockCurrentUser(Long userId) {
        when(userMapper.selectById(userId)).thenReturn(user(userId, "user" + userId));
        when(userRoleMapper.selectList(ArgumentMatchers.<Wrapper<UserRole>>any()))
                .thenReturn(List.of(userRole(userId, 1001L)));
        when(roleMapper.selectBatchIds(any())).thenReturn(List.of(role(1001L, "user")));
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

    private Article article(Long id, Long authorId, String title, Integer status, Integer isDeleted,
            Long likeCount, Long favoriteCount) {
        Article article = new Article();
        article.setId(id);
        article.setAuthorId(authorId);
        article.setCategoryId(5001L);
        article.setTitle(title);
        article.setSummary("Summary");
        article.setContent("Body");
        article.setCoverImage("");
        article.setStatus(status);
        article.setIsTop(0);
        article.setCommentStatus(1);
        article.setViewCount(0L);
        article.setLikeCount(likeCount);
        article.setFavoriteCount(favoriteCount);
        article.setCommentCount(0L);
        article.setPublishTime(status == 1 ? LocalDateTime.of(2026, 5, 23, 12, 30) : null);
        article.setCreateTime(LocalDateTime.of(2026, 5, 23, 12, 0));
        article.setUpdateTime(LocalDateTime.of(2026, 5, 23, 12, 0));
        article.setIsDeleted(isDeleted);
        return article;
    }

    private ArticleLike articleLike(Long id, Long articleId, Long userId, Integer status) {
        ArticleLike like = new ArticleLike();
        like.setId(id);
        like.setArticleId(articleId);
        like.setUserId(userId);
        like.setStatus(status);
        like.setIsDeleted(0);
        return like;
    }

    private ArticleFavorite articleFavorite(Long id, Long articleId, Long userId, Integer status) {
        ArticleFavorite favorite = new ArticleFavorite();
        favorite.setId(id);
        favorite.setArticleId(articleId);
        favorite.setUserId(userId);
        favorite.setStatus(status);
        favorite.setIsDeleted(0);
        return favorite;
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
}
