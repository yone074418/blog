package com.example.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.blog.common.constant.CommonConstants;
import com.example.blog.entity.Article;
import com.example.blog.entity.ArticleFavorite;
import com.example.blog.entity.ArticleLike;
import com.example.blog.entity.Category;
import com.example.blog.entity.Comment;
import com.example.blog.entity.Tag;
import com.example.blog.entity.User;
import com.example.blog.mapper.ArticleFavoriteMapper;
import com.example.blog.mapper.ArticleLikeMapper;
import com.example.blog.mapper.ArticleMapper;
import com.example.blog.mapper.CategoryMapper;
import com.example.blog.mapper.CommentMapper;
import com.example.blog.mapper.TagMapper;
import com.example.blog.mapper.UserMapper;
import com.example.blog.service.AdminDashboardService;
import com.example.blog.vo.DashboardVO;
import org.springframework.stereotype.Service;

@Service
public class AdminDashboardServiceImpl implements AdminDashboardService {

    private static final int ARTICLE_STATUS_DRAFT = 0;
    private static final int ARTICLE_STATUS_PUBLISHED = 1;
    private static final int ACTIVE_INTERACTION_STATUS = 1;

    private final UserMapper userMapper;
    private final ArticleMapper articleMapper;
    private final CommentMapper commentMapper;
    private final CategoryMapper categoryMapper;
    private final TagMapper tagMapper;
    private final ArticleLikeMapper articleLikeMapper;
    private final ArticleFavoriteMapper articleFavoriteMapper;

    public AdminDashboardServiceImpl(
            UserMapper userMapper,
            ArticleMapper articleMapper,
            CommentMapper commentMapper,
            CategoryMapper categoryMapper,
            TagMapper tagMapper,
            ArticleLikeMapper articleLikeMapper,
            ArticleFavoriteMapper articleFavoriteMapper) {
        this.userMapper = userMapper;
        this.articleMapper = articleMapper;
        this.commentMapper = commentMapper;
        this.categoryMapper = categoryMapper;
        this.tagMapper = tagMapper;
        this.articleLikeMapper = articleLikeMapper;
        this.articleFavoriteMapper = articleFavoriteMapper;
    }

    @Override
    public DashboardVO getDashboard() {
        DashboardVO vo = new DashboardVO();
        vo.setUserTotal(userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getIsDeleted, CommonConstants.NOT_DELETED)));
        vo.setArticleTotal(articleMapper.selectCount(articleBase()));
        vo.setPublishedArticleTotal(articleMapper.selectCount(articleBase()
                .eq(Article::getStatus, ARTICLE_STATUS_PUBLISHED)));
        vo.setDraftArticleTotal(articleMapper.selectCount(articleBase()
                .eq(Article::getStatus, ARTICLE_STATUS_DRAFT)));
        vo.setCommentTotal(commentMapper.selectCount(new LambdaQueryWrapper<Comment>()
                .eq(Comment::getIsDeleted, CommonConstants.NOT_DELETED)));
        vo.setCategoryTotal(categoryMapper.selectCount(new LambdaQueryWrapper<Category>()
                .eq(Category::getIsDeleted, CommonConstants.NOT_DELETED)));
        vo.setTagTotal(tagMapper.selectCount(new LambdaQueryWrapper<Tag>()
                .eq(Tag::getIsDeleted, CommonConstants.NOT_DELETED)));
        vo.setLikeTotal(articleLikeMapper.selectCount(new LambdaQueryWrapper<ArticleLike>()
                .eq(ArticleLike::getStatus, ACTIVE_INTERACTION_STATUS)
                .eq(ArticleLike::getIsDeleted, CommonConstants.NOT_DELETED)));
        vo.setFavoriteTotal(articleFavoriteMapper.selectCount(new LambdaQueryWrapper<ArticleFavorite>()
                .eq(ArticleFavorite::getStatus, ACTIVE_INTERACTION_STATUS)
                .eq(ArticleFavorite::getIsDeleted, CommonConstants.NOT_DELETED)));
        return vo;
    }

    private LambdaQueryWrapper<Article> articleBase() {
        return new LambdaQueryWrapper<Article>()
                .eq(Article::getIsDeleted, CommonConstants.NOT_DELETED);
    }
}
