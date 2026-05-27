package com.example.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.blog.common.constant.CommonConstants;
import com.example.blog.common.result.PageResult;
import com.example.blog.dto.AdminArticleQueryRequest;
import com.example.blog.entity.Article;
import com.example.blog.entity.Category;
import com.example.blog.entity.User;
import com.example.blog.exception.BusinessException;
import com.example.blog.mapper.ArticleMapper;
import com.example.blog.mapper.CategoryMapper;
import com.example.blog.mapper.UserMapper;
import com.example.blog.service.AdminArticleService;
import com.example.blog.vo.ArticleListVO;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class AdminArticleServiceImpl implements AdminArticleService {

    private static final int STATUS_PUBLISHED = 1;
    private static final int STATUS_OFFLINE = 2;

    private final ArticleMapper articleMapper;
    private final UserMapper userMapper;
    private final CategoryMapper categoryMapper;

    public AdminArticleServiceImpl(
            ArticleMapper articleMapper,
            UserMapper userMapper,
            CategoryMapper categoryMapper) {
        this.articleMapper = articleMapper;
        this.userMapper = userMapper;
        this.categoryMapper = categoryMapper;
    }

    @Override
    public PageResult<ArticleListVO> listArticles(AdminArticleQueryRequest request) {
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<Article>()
                .eq(Article::getIsDeleted, CommonConstants.NOT_DELETED)
                .orderByDesc(Article::getUpdateTime)
                .orderByDesc(Article::getId);
        if (StringUtils.hasText(request.getTitle())) {
            wrapper.like(Article::getTitle, request.getTitle().trim());
        }
        if (request.getAuthorId() != null) {
            wrapper.eq(Article::getAuthorId, request.getAuthorId());
        }
        if (request.getCategoryId() != null) {
            wrapper.eq(Article::getCategoryId, request.getCategoryId());
        }
        if (request.getStatus() != null) {
            wrapper.eq(Article::getStatus, request.getStatus());
        }

        Page<Article> page = articleMapper.selectPage(new Page<>(request.getPageNum(), request.getPageSize()), wrapper);
        return PageResult.of(page.getRecords().stream().map(this::toArticleListVO).toList(),
                page.getTotal(),
                page.getCurrent(),
                page.getSize());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void offlineArticle(Long id) {
        Article article = findActiveArticle(id);
        article.setStatus(STATUS_OFFLINE);
        article.setUpdateTime(LocalDateTime.now());
        articleMapper.updateById(article);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void restoreArticle(Long id) {
        Article article = findActiveArticle(id);
        article.setStatus(STATUS_PUBLISHED);
        if (article.getPublishTime() == null) {
            article.setPublishTime(LocalDateTime.now());
        }
        article.setUpdateTime(LocalDateTime.now());
        articleMapper.updateById(article);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteArticle(Long id) {
        Article article = findActiveArticle(id);
        article.setIsDeleted(CommonConstants.DELETED);
        article.setDeleteTime(LocalDateTime.now());
        article.setUpdateTime(LocalDateTime.now());
        articleMapper.updateById(article);
    }

    private Article findActiveArticle(Long id) {
        Article article = articleMapper.selectById(id);
        if (article == null || Integer.valueOf(CommonConstants.DELETED).equals(article.getIsDeleted())) {
            throw new BusinessException("文章不存在");
        }
        return article;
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
        return vo;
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

    private Long defaultLong(Long value) {
        return value == null ? 0L : value;
    }
}
