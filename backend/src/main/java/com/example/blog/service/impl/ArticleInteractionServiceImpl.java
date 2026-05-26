package com.example.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.blog.common.constant.CommonConstants;
import com.example.blog.common.result.PageResult;
import com.example.blog.dto.PageQuery;
import com.example.blog.entity.Article;
import com.example.blog.entity.ArticleFavorite;
import com.example.blog.entity.ArticleLike;
import com.example.blog.entity.ArticleTag;
import com.example.blog.entity.Category;
import com.example.blog.entity.Tag;
import com.example.blog.entity.User;
import com.example.blog.exception.BusinessException;
import com.example.blog.mapper.ArticleFavoriteMapper;
import com.example.blog.mapper.ArticleLikeMapper;
import com.example.blog.mapper.ArticleMapper;
import com.example.blog.mapper.ArticleTagMapper;
import com.example.blog.mapper.CategoryMapper;
import com.example.blog.mapper.TagMapper;
import com.example.blog.mapper.UserMapper;
import com.example.blog.security.CurrentUserContext;
import com.example.blog.security.LoginUser;
import com.example.blog.service.ArticleInteractionService;
import com.example.blog.vo.ArticleListVO;
import com.example.blog.vo.TagVO;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class ArticleInteractionServiceImpl implements ArticleInteractionService {

    private static final int ARTICLE_STATUS_PUBLISHED = 1;
    private static final int INTERACTION_STATUS_CANCELED = 0;
    private static final int INTERACTION_STATUS_ACTIVE = 1;

    private final ArticleMapper articleMapper;
    private final ArticleLikeMapper articleLikeMapper;
    private final ArticleFavoriteMapper articleFavoriteMapper;
    private final ArticleTagMapper articleTagMapper;
    private final TagMapper tagMapper;
    private final CategoryMapper categoryMapper;
    private final UserMapper userMapper;
    private final CurrentUserContext currentUserContext;

    public ArticleInteractionServiceImpl(
            ArticleMapper articleMapper,
            ArticleLikeMapper articleLikeMapper,
            ArticleFavoriteMapper articleFavoriteMapper,
            ArticleTagMapper articleTagMapper,
            TagMapper tagMapper,
            CategoryMapper categoryMapper,
            UserMapper userMapper,
            CurrentUserContext currentUserContext) {
        this.articleMapper = articleMapper;
        this.articleLikeMapper = articleLikeMapper;
        this.articleFavoriteMapper = articleFavoriteMapper;
        this.articleTagMapper = articleTagMapper;
        this.tagMapper = tagMapper;
        this.categoryMapper = categoryMapper;
        this.userMapper = userMapper;
        this.currentUserContext = currentUserContext;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void likeArticle(Long articleId) {
        LoginUser loginUser = currentUserContext.requireLoginUser();
        Article article = ensurePublishedArticle(articleId);
        ArticleLike like = findLike(articleId, loginUser.getUserId());
        if (like != null && Integer.valueOf(INTERACTION_STATUS_ACTIVE).equals(like.getStatus())) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        if (like == null) {
            like = new ArticleLike();
            like.setId(IdWorker.getId());
            like.setArticleId(articleId);
            like.setUserId(loginUser.getUserId());
            like.setCreateTime(now);
            like.setIsDeleted(CommonConstants.NOT_DELETED);
            like.setStatus(INTERACTION_STATUS_ACTIVE);
            like.setUpdateTime(now);
            articleLikeMapper.insert(like);
        } else {
            like.setStatus(INTERACTION_STATUS_ACTIVE);
            like.setDeleteTime(null);
            like.setUpdateTime(now);
            articleLikeMapper.updateById(like);
        }

        article.setLikeCount(defaultLong(article.getLikeCount()) + 1);
        article.setUpdateTime(now);
        articleMapper.updateById(article);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unlikeArticle(Long articleId) {
        LoginUser loginUser = currentUserContext.requireLoginUser();
        Article article = findArticleById(articleId);
        ArticleLike like = findActiveLike(articleId, loginUser.getUserId());
        if (like == null) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        like.setStatus(INTERACTION_STATUS_CANCELED);
        like.setDeleteTime(now);
        like.setUpdateTime(now);
        articleLikeMapper.updateById(like);

        article.setLikeCount(Math.max(0L, defaultLong(article.getLikeCount()) - 1));
        article.setUpdateTime(now);
        articleMapper.updateById(article);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void favoriteArticle(Long articleId) {
        LoginUser loginUser = currentUserContext.requireLoginUser();
        Article article = ensurePublishedArticle(articleId);
        ArticleFavorite favorite = findFavorite(articleId, loginUser.getUserId());
        if (favorite != null && Integer.valueOf(INTERACTION_STATUS_ACTIVE).equals(favorite.getStatus())) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        if (favorite == null) {
            favorite = new ArticleFavorite();
            favorite.setId(IdWorker.getId());
            favorite.setArticleId(articleId);
            favorite.setUserId(loginUser.getUserId());
            favorite.setCreateTime(now);
            favorite.setIsDeleted(CommonConstants.NOT_DELETED);
            favorite.setStatus(INTERACTION_STATUS_ACTIVE);
            favorite.setUpdateTime(now);
            articleFavoriteMapper.insert(favorite);
        } else {
            favorite.setStatus(INTERACTION_STATUS_ACTIVE);
            favorite.setDeleteTime(null);
            favorite.setUpdateTime(now);
            articleFavoriteMapper.updateById(favorite);
        }

        article.setFavoriteCount(defaultLong(article.getFavoriteCount()) + 1);
        article.setUpdateTime(now);
        articleMapper.updateById(article);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unfavoriteArticle(Long articleId) {
        LoginUser loginUser = currentUserContext.requireLoginUser();
        Article article = findArticleById(articleId);
        ArticleFavorite favorite = findActiveFavorite(articleId, loginUser.getUserId());
        if (favorite == null) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        favorite.setStatus(INTERACTION_STATUS_CANCELED);
        favorite.setDeleteTime(now);
        favorite.setUpdateTime(now);
        articleFavoriteMapper.updateById(favorite);

        article.setFavoriteCount(Math.max(0L, defaultLong(article.getFavoriteCount()) - 1));
        article.setUpdateTime(now);
        articleMapper.updateById(article);
    }

    @Override
    public PageResult<ArticleListVO> listMyFavorites(PageQuery query) {
        LoginUser loginUser = currentUserContext.requireLoginUser();
        Page<Article> page = articleMapper.selectPage(new Page<>(query.getPageNum(), query.getPageSize()),
                new LambdaQueryWrapper<Article>()
                        .eq(Article::getStatus, ARTICLE_STATUS_PUBLISHED)
                        .eq(Article::getIsDeleted, CommonConstants.NOT_DELETED)
                        .inSql(Article::getId, "SELECT article_id FROM blog_article_favorite WHERE user_id = "
                                + loginUser.getUserId()
                                + " AND status = 1 AND is_deleted = 0")
                        .orderByDesc(Article::getPublishTime)
                        .orderByDesc(Article::getId));
        return PageResult.of(page.getRecords().stream().map(this::toArticleListVO).toList(),
                page.getTotal(),
                page.getCurrent(),
                page.getSize());
    }

    private Article ensurePublishedArticle(Long articleId) {
        Article article = articleMapper.selectOne(new LambdaQueryWrapper<Article>()
                .eq(Article::getId, articleId)
                .eq(Article::getStatus, ARTICLE_STATUS_PUBLISHED)
                .eq(Article::getIsDeleted, CommonConstants.NOT_DELETED)
                .last("LIMIT 1"));
        if (article == null) {
            throw new BusinessException("文章不存在或未发布");
        }
        return article;
    }

    private Article findArticleById(Long articleId) {
        Article article = articleMapper.selectById(articleId);
        if (article == null || Integer.valueOf(CommonConstants.DELETED).equals(article.getIsDeleted())) {
            throw new BusinessException("文章不存在");
        }
        return article;
    }

    private ArticleLike findLike(Long articleId, Long userId) {
        return articleLikeMapper.selectOne(new LambdaQueryWrapper<ArticleLike>()
                .eq(ArticleLike::getArticleId, articleId)
                .eq(ArticleLike::getUserId, userId)
                .eq(ArticleLike::getIsDeleted, CommonConstants.NOT_DELETED)
                .last("LIMIT 1"));
    }

    private ArticleLike findActiveLike(Long articleId, Long userId) {
        return articleLikeMapper.selectOne(new LambdaQueryWrapper<ArticleLike>()
                .eq(ArticleLike::getArticleId, articleId)
                .eq(ArticleLike::getUserId, userId)
                .eq(ArticleLike::getStatus, INTERACTION_STATUS_ACTIVE)
                .eq(ArticleLike::getIsDeleted, CommonConstants.NOT_DELETED)
                .last("LIMIT 1"));
    }

    private ArticleFavorite findFavorite(Long articleId, Long userId) {
        return articleFavoriteMapper.selectOne(new LambdaQueryWrapper<ArticleFavorite>()
                .eq(ArticleFavorite::getArticleId, articleId)
                .eq(ArticleFavorite::getUserId, userId)
                .eq(ArticleFavorite::getIsDeleted, CommonConstants.NOT_DELETED)
                .last("LIMIT 1"));
    }

    private ArticleFavorite findActiveFavorite(Long articleId, Long userId) {
        return articleFavoriteMapper.selectOne(new LambdaQueryWrapper<ArticleFavorite>()
                .eq(ArticleFavorite::getArticleId, articleId)
                .eq(ArticleFavorite::getUserId, userId)
                .eq(ArticleFavorite::getStatus, INTERACTION_STATUS_ACTIVE)
                .eq(ArticleFavorite::getIsDeleted, CommonConstants.NOT_DELETED)
                .last("LIMIT 1"));
    }

    private ArticleListVO toArticleListVO(Article article) {
        ArticleListVO vo = new ArticleListVO();
        vo.setId(article.getId());
        vo.setAuthorId(article.getAuthorId());
        vo.setAuthorNickname(findAuthorNickname(article.getAuthorId()));
        vo.setCategoryId(article.getCategoryId());
        vo.setCategoryName(findCategoryName(article.getCategoryId()));
        vo.setTitle(article.getTitle());
        vo.setSummary(article.getSummary());
        vo.setCoverImage(article.getCoverImage());
        vo.setStatus(article.getStatus());
        vo.setViewCount(defaultLong(article.getViewCount()));
        vo.setLikeCount(defaultLong(article.getLikeCount()));
        vo.setFavoriteCount(defaultLong(article.getFavoriteCount()));
        vo.setCommentCount(defaultLong(article.getCommentCount()));
        vo.setPublishTime(article.getPublishTime());
        vo.setCreateTime(article.getCreateTime());
        vo.setUpdateTime(article.getUpdateTime());
        vo.setTags(toTagVOs(findTagsByArticleId(article.getId())));
        return vo;
    }

    private List<Tag> findTagsByArticleId(Long articleId) {
        List<ArticleTag> articleTags = articleTagMapper.selectList(new LambdaQueryWrapper<ArticleTag>()
                .eq(ArticleTag::getArticleId, articleId)
                .eq(ArticleTag::getIsDeleted, CommonConstants.NOT_DELETED));
        List<Long> tagIds = articleTags.stream().map(ArticleTag::getTagId).distinct().toList();
        if (tagIds.isEmpty()) {
            return Collections.emptyList();
        }
        return tagMapper.selectBatchIds(tagIds).stream()
                .filter(tag -> Integer.valueOf(CommonConstants.NOT_DELETED).equals(tag.getIsDeleted()))
                .toList();
    }

    private String findAuthorNickname(Long authorId) {
        if (authorId == null) {
            return null;
        }
        User user = userMapper.selectById(authorId);
        if (user == null) {
            return null;
        }
        return StringUtils.hasText(user.getNickname()) ? user.getNickname() : user.getUsername();
    }

    private String findCategoryName(Long categoryId) {
        if (categoryId == null) {
            return null;
        }
        Category category = categoryMapper.selectById(categoryId);
        return category == null ? null : category.getCategoryName();
    }

    private List<TagVO> toTagVOs(List<Tag> tags) {
        return tags.stream().map(this::toTagVO).toList();
    }

    private TagVO toTagVO(Tag tag) {
        TagVO vo = new TagVO();
        vo.setId(tag.getId());
        vo.setTagName(tag.getTagName());
        vo.setSlug(tag.getSlug());
        vo.setDescription(tag.getDescription());
        vo.setArticleCount(tag.getArticleCount());
        vo.setStatus(tag.getStatus());
        vo.setCreateTime(tag.getCreateTime());
        return vo;
    }

    private Long defaultLong(Long value) {
        return value == null ? 0L : value;
    }
}
