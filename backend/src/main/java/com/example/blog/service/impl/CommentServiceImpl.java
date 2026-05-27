package com.example.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.blog.common.constant.CommonConstants;
import com.example.blog.common.result.PageResult;
import com.example.blog.dto.CommentCreateRequest;
import com.example.blog.dto.CommentQueryRequest;
import com.example.blog.dto.PageQuery;
import com.example.blog.entity.Article;
import com.example.blog.entity.Comment;
import com.example.blog.entity.User;
import com.example.blog.exception.BusinessException;
import com.example.blog.mapper.ArticleMapper;
import com.example.blog.mapper.CommentMapper;
import com.example.blog.mapper.UserMapper;
import com.example.blog.security.CurrentUserContext;
import com.example.blog.security.LoginUser;
import com.example.blog.service.CommentService;
import com.example.blog.vo.AdminCommentVO;
import com.example.blog.vo.CommentVO;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class CommentServiceImpl implements CommentService {

    private static final int ARTICLE_STATUS_PUBLISHED = 1;
    private static final int ARTICLE_COMMENT_CLOSED = 0;
    private static final int COMMENT_STATUS_NORMAL = 1;
    private static final long TOP_LEVEL_COMMENT_ID = 0L;

    private final CommentMapper commentMapper;
    private final ArticleMapper articleMapper;
    private final UserMapper userMapper;
    private final CurrentUserContext currentUserContext;

    public CommentServiceImpl(
            CommentMapper commentMapper,
            ArticleMapper articleMapper,
            UserMapper userMapper,
            CurrentUserContext currentUserContext) {
        this.commentMapper = commentMapper;
        this.articleMapper = articleMapper;
        this.userMapper = userMapper;
        this.currentUserContext = currentUserContext;
    }

    @Override
    public PageResult<CommentVO> listArticleComments(Long articleId, PageQuery query) {
        ensurePublicArticleExists(articleId);
        Page<Comment> page = commentMapper.selectPage(
                new Page<>(query.getPageNum(), query.getPageSize()),
                new LambdaQueryWrapper<Comment>()
                                .eq(Comment::getArticleId, articleId)
                                .eq(Comment::getParentId, TOP_LEVEL_COMMENT_ID)
                                .eq(Comment::getStatus, COMMENT_STATUS_NORMAL)
                                .eq(Comment::getIsDeleted, CommonConstants.NOT_DELETED)
                                .orderByAsc(Comment::getCreateTime)
                                .orderByAsc(Comment::getId));
        return PageResult.of(page.getRecords().stream()
                        .map(this::toCommentVO)
                        .toList(),
                page.getTotal(),
                page.getCurrent(),
                page.getSize());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommentVO createComment(Long articleId, CommentCreateRequest request) {
        LoginUser loginUser = currentUserContext.requireLoginUser();
        Article article = ensureCommentableArticle(articleId);

        LocalDateTime now = LocalDateTime.now();
        Comment comment = new Comment();
        comment.setId(IdWorker.getId());
        comment.setArticleId(article.getId());
        comment.setUserId(loginUser.getUserId());
        comment.setParentId(TOP_LEVEL_COMMENT_ID);
        comment.setRootId(TOP_LEVEL_COMMENT_ID);
        comment.setContent(request.getContent().trim());
        comment.setStatus(COMMENT_STATUS_NORMAL);
        comment.setCreateTime(now);
        comment.setUpdateTime(now);
        comment.setIsDeleted(CommonConstants.NOT_DELETED);
        commentMapper.insert(comment);

        article.setCommentCount(defaultLong(article.getCommentCount()) + 1);
        article.setUpdateTime(now);
        articleMapper.updateById(article);
        return toCommentVO(comment);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteComment(Long id) {
        LoginUser loginUser = currentUserContext.requireLoginUser();
        Comment comment = findActiveComment(id);
        Article article = findArticleById(comment.getArticleId());
        if (!canDelete(comment, article, loginUser)) {
            throw new BusinessException("无权限删除该评论");
        }
        logicalDelete(comment, article);
    }

    @Override
    public PageResult<AdminCommentVO> listAdminComments(CommentQueryRequest request) {
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<Comment>()
                .eq(Comment::getIsDeleted, CommonConstants.NOT_DELETED)
                .orderByDesc(Comment::getCreateTime)
                .orderByDesc(Comment::getId);
        if (request.getArticleId() != null) {
            wrapper.eq(Comment::getArticleId, request.getArticleId());
        }
        if (request.getUserId() != null) {
            wrapper.eq(Comment::getUserId, request.getUserId());
        }
        if (request.getStatus() != null) {
            wrapper.eq(Comment::getStatus, request.getStatus());
        }

        Page<Comment> page = commentMapper.selectPage(
                new Page<>(request.getPageNum(), request.getPageSize()), wrapper);
        return PageResult.of(page.getRecords().stream()
                        .map(this::toAdminCommentVO)
                        .toList(),
                page.getTotal(),
                page.getCurrent(),
                page.getSize());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCommentByAdmin(Long id) {
        Comment comment = findActiveComment(id);
        Article article = findArticleById(comment.getArticleId());
        logicalDelete(comment, article);
    }

    private Article ensurePublicArticleExists(Long articleId) {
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

    private Article ensureCommentableArticle(Long articleId) {
        Article article = ensurePublicArticleExists(articleId);
        if (Integer.valueOf(ARTICLE_COMMENT_CLOSED).equals(article.getCommentStatus())) {
            throw new BusinessException("文章已关闭评论");
        }
        return article;
    }

    private Comment findActiveComment(Long id) {
        Comment comment = commentMapper.selectById(id);
        if (comment == null || Integer.valueOf(CommonConstants.DELETED).equals(comment.getIsDeleted())) {
            throw new BusinessException("评论不存在");
        }
        return comment;
    }

    private Article findArticleById(Long id) {
        Article article = articleMapper.selectById(id);
        if (article == null || Integer.valueOf(CommonConstants.DELETED).equals(article.getIsDeleted())) {
            throw new BusinessException("文章不存在");
        }
        return article;
    }

    private boolean canDelete(Comment comment, Article article, LoginUser loginUser) {
        return comment.getUserId().equals(loginUser.getUserId())
                || article.getAuthorId().equals(loginUser.getUserId())
                || isAdmin(loginUser);
    }

    private boolean isAdmin(LoginUser loginUser) {
        return loginUser.getRoles().stream()
                .map(role -> role.toLowerCase(Locale.ROOT))
                .anyMatch(role -> "admin".equals(role) || "super_admin".equals(role));
    }

    private void logicalDelete(Comment comment, Article article) {
        LocalDateTime now = LocalDateTime.now();
        comment.setIsDeleted(CommonConstants.DELETED);
        comment.setDeleteTime(now);
        comment.setUpdateTime(now);
        commentMapper.updateById(comment);

        article.setCommentCount(Math.max(0L, defaultLong(article.getCommentCount()) - 1));
        article.setUpdateTime(now);
        articleMapper.updateById(article);
    }

    private CommentVO toCommentVO(Comment comment) {
        User user = findUser(comment.getUserId());
        CommentVO vo = new CommentVO();
        vo.setId(comment.getId());
        vo.setArticleId(comment.getArticleId());
        vo.setUserId(comment.getUserId());
        vo.setUserNickname(toNickname(user));
        vo.setUserAvatar(user == null ? null : user.getAvatar());
        vo.setParentId(comment.getParentId());
        vo.setRootId(comment.getRootId());
        vo.setContent(comment.getContent());
        vo.setCreateTime(comment.getCreateTime());
        return vo;
    }

    private AdminCommentVO toAdminCommentVO(Comment comment) {
        User user = findUser(comment.getUserId());
        Article article = articleMapper.selectById(comment.getArticleId());
        AdminCommentVO vo = new AdminCommentVO();
        vo.setId(comment.getId());
        vo.setArticleId(comment.getArticleId());
        vo.setArticleTitle(article == null ? null : article.getTitle());
        vo.setUserId(comment.getUserId());
        vo.setUserNickname(toNickname(user));
        vo.setUserAvatar(user == null ? null : user.getAvatar());
        vo.setContent(comment.getContent());
        vo.setStatus(comment.getStatus());
        vo.setCreateTime(comment.getCreateTime());
        return vo;
    }

    private User findUser(Long userId) {
        if (userId == null) {
            return null;
        }
        return userMapper.selectById(userId);
    }

    private String toNickname(User user) {
        if (user == null) {
            return null;
        }
        return StringUtils.hasText(user.getNickname()) ? user.getNickname() : user.getUsername();
    }

    private Long defaultLong(Long value) {
        return value == null ? 0L : value;
    }

}
