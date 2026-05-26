package com.example.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.blog.common.constant.CommonConstants;
import com.example.blog.common.result.PageResult;
import com.example.blog.dto.ArticleDraftRequest;
import com.example.blog.dto.ArticlePreviewRequest;
import com.example.blog.dto.ArticleQueryRequest;
import com.example.blog.dto.ArticleUpdateRequest;
import com.example.blog.entity.Article;
import com.example.blog.entity.ArticleTag;
import com.example.blog.entity.Category;
import com.example.blog.entity.Tag;
import com.example.blog.entity.User;
import com.example.blog.exception.BusinessException;
import com.example.blog.mapper.ArticleMapper;
import com.example.blog.mapper.ArticleTagMapper;
import com.example.blog.mapper.CategoryMapper;
import com.example.blog.mapper.TagMapper;
import com.example.blog.mapper.UserMapper;
import com.example.blog.security.CurrentUserContext;
import com.example.blog.security.LoginUser;
import com.example.blog.service.ArticleService;
import com.example.blog.vo.ArticleDetailVO;
import com.example.blog.vo.ArticleListVO;
import com.example.blog.vo.ArticlePreviewVO;
import com.example.blog.vo.ArticleVO;
import com.example.blog.vo.TagVO;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

@Service
public class ArticleServiceImpl implements ArticleService {

    private static final int STATUS_DRAFT = 0;
    private static final int STATUS_PUBLISHED = 1;
    private static final int STATUS_ENABLED = 1;
    private static final int COMMENT_CLOSED = 0;
    private static final int COMMENT_OPEN = 1;

    private final ArticleMapper articleMapper;
    private final ArticleTagMapper articleTagMapper;
    private final CategoryMapper categoryMapper;
    private final TagMapper tagMapper;
    private final UserMapper userMapper;
    private final CurrentUserContext currentUserContext;

    public ArticleServiceImpl(
            ArticleMapper articleMapper,
            ArticleTagMapper articleTagMapper,
            CategoryMapper categoryMapper,
            TagMapper tagMapper,
            UserMapper userMapper,
            CurrentUserContext currentUserContext) {
        this.articleMapper = articleMapper;
        this.articleTagMapper = articleTagMapper;
        this.categoryMapper = categoryMapper;
        this.tagMapper = tagMapper;
        this.userMapper = userMapper;
        this.currentUserContext = currentUserContext;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ArticleVO saveDraft(ArticleDraftRequest request) {
        LoginUser loginUser = currentUserContext.requireLoginUser();
        Long categoryId = normalizeCategoryId(request.getCategoryId(), false);
        List<Tag> tags = validateTags(request.getTagIds());

        LocalDateTime now = LocalDateTime.now();
        Article article = new Article();
        article.setId(IdWorker.getId());
        article.setAuthorId(loginUser.getUserId());
        article.setCategoryId(categoryId);
        article.setTitle(normalizeRequired(request.getTitle()));
        article.setSummary(defaultString(request.getSummary()));
        article.setContent(defaultString(request.getContent()));
        article.setCoverImage(defaultString(request.getCoverImage()));
        article.setStatus(STATUS_DRAFT);
        article.setIsTop(0);
        article.setCommentStatus(normalizeCommentStatus(request.getCommentStatus()));
        article.setViewCount(0L);
        article.setLikeCount(0L);
        article.setFavoriteCount(0L);
        article.setCommentCount(0L);
        article.setCreateTime(now);
        article.setUpdateTime(now);
        article.setIsDeleted(CommonConstants.NOT_DELETED);
        articleMapper.insert(article);
        saveTagBindings(article.getId(), tags);
        return toArticleVO(article, tags);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ArticleVO updateArticle(Long id, ArticleUpdateRequest request) {
        LoginUser loginUser = currentUserContext.requireLoginUser();
        Article article = findArticleById(id);
        ensureCanEdit(article, loginUser);

        Long categoryId = normalizeCategoryId(request.getCategoryId(), false);
        List<Tag> tags = validateTags(request.getTagIds());
        article.setTitle(normalizeRequired(request.getTitle()));
        article.setSummary(defaultString(request.getSummary()));
        article.setContent(defaultString(request.getContent()));
        article.setCoverImage(defaultString(request.getCoverImage()));
        article.setCategoryId(categoryId);
        article.setCommentStatus(normalizeCommentStatus(request.getCommentStatus()));
        article.setUpdateTime(LocalDateTime.now());
        articleMapper.updateById(article);
        replaceTagBindings(article.getId(), tags);
        return toArticleVO(article, tags);
    }

    @Override
    public ArticlePreviewVO preview(ArticlePreviewRequest request) {
        currentUserContext.requireLoginUser();
        Category category = request.getCategoryId() == null ? null : validateCategory(request.getCategoryId());
        List<Tag> tags = validateTags(request.getTagIds());

        Article article = new Article();
        article.setTitle(normalizeRequired(request.getTitle()));
        article.setSummary(defaultString(request.getSummary()));
        article.setContent(defaultString(request.getContent()));
        article.setCoverImage(defaultString(request.getCoverImage()));
        article.setCategoryId(category == null ? null : category.getId());
        article.setStatus(STATUS_DRAFT);
        article.setCommentStatus(normalizeCommentStatus(request.getCommentStatus()));
        article.setViewCount(0L);
        article.setLikeCount(0L);
        article.setFavoriteCount(0L);
        article.setCommentCount(0L);

        ArticlePreviewVO vo = new ArticlePreviewVO();
        fillArticleVO(vo, article, tags);
        if (category != null) {
            vo.setCategoryName(category.getCategoryName());
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ArticleVO publish(Long id) {
        LoginUser loginUser = currentUserContext.requireLoginUser();
        Article article = findArticleById(id);
        ensureCanEdit(article, loginUser);
        validatePublishFields(article);

        article.setStatus(STATUS_PUBLISHED);
        if (article.getPublishTime() == null) {
            article.setPublishTime(LocalDateTime.now());
        }
        article.setUpdateTime(LocalDateTime.now());
        articleMapper.updateById(article);
        return toArticleVO(article, findTagsByArticleId(article.getId()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteArticle(Long id) {
        LoginUser loginUser = currentUserContext.requireLoginUser();
        Article article = findArticleById(id);
        ensureCanDelete(article, loginUser);
        article.setIsDeleted(CommonConstants.DELETED);
        article.setDeleteTime(LocalDateTime.now());
        article.setUpdateTime(LocalDateTime.now());
        articleMapper.updateById(article);
    }

    @Override
    public PageResult<ArticleListVO> listMyArticles(ArticleQueryRequest request) {
        LoginUser loginUser = currentUserContext.requireLoginUser();
        Page<Article> page = articleMapper.selectPage(toPage(request), queryBase(request)
                .eq(Article::getAuthorId, loginUser.getUserId())
                .orderByDesc(Article::getUpdateTime)
                .orderByDesc(Article::getId));
        return toPageResult(page, page.getRecords().stream()
                .map(this::toArticleListVO)
                .toList());
    }

    @Override
    public PageResult<ArticleListVO> listPublicArticles(ArticleQueryRequest request) {
        List<Long> articleIds = findArticleIdsByTag(request.getTagId());
        if (articleIds != null && articleIds.isEmpty()) {
            return PageResult.of(Collections.emptyList(), 0, request.getPageNum(), request.getPageSize());
        }

        LambdaQueryWrapper<Article> wrapper = queryBase(request)
                .eq(Article::getStatus, STATUS_PUBLISHED)
                .orderByDesc(Article::getIsTop)
                .orderByDesc(Article::getPublishTime)
                .orderByDesc(Article::getId);
        if (articleIds != null) {
            wrapper.in(Article::getId, articleIds);
        }

        Page<Article> page = articleMapper.selectPage(toPage(request), wrapper);
        return toPageResult(page, page.getRecords().stream()
                .map(this::toArticleListVO)
                .toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ArticleDetailVO getPublicArticleDetail(Long id) {
        Article article = articleMapper.selectOne(new LambdaQueryWrapper<Article>()
                .eq(Article::getId, id)
                .eq(Article::getStatus, STATUS_PUBLISHED)
                .eq(Article::getIsDeleted, CommonConstants.NOT_DELETED)
                .last("LIMIT 1"));
        if (article == null) {
            throw new BusinessException("文章不存在或未发布");
        }
        article.setViewCount(defaultLong(article.getViewCount()) + 1);
        article.setUpdateTime(LocalDateTime.now());
        articleMapper.updateById(article);

        ArticleDetailVO vo = new ArticleDetailVO();
        fillArticleVO(vo, article, findTagsByArticleId(article.getId()));
        return vo;
    }

    private LambdaQueryWrapper<Article> queryBase(ArticleQueryRequest request) {
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<Article>()
                .eq(Article::getIsDeleted, CommonConstants.NOT_DELETED);
        if (request.getCategoryId() != null) {
            wrapper.eq(Article::getCategoryId, request.getCategoryId());
        }
        if (StringUtils.hasText(request.getKeyword())) {
            String keyword = request.getKeyword().trim();
            wrapper.and(w -> w.like(Article::getTitle, keyword).or().like(Article::getSummary, keyword));
        }
        return wrapper;
    }

    private Page<Article> toPage(ArticleQueryRequest request) {
        return new Page<>(request.getPageNum(), request.getPageSize());
    }

    private PageResult<ArticleListVO> toPageResult(Page<Article> page, List<ArticleListVO> records) {
        return PageResult.of(records, page.getTotal(), page.getCurrent(), page.getSize());
    }

    private Article findArticleById(Long id) {
        Article article = articleMapper.selectById(id);
        if (article == null || Integer.valueOf(CommonConstants.DELETED).equals(article.getIsDeleted())) {
            throw new BusinessException("文章不存在");
        }
        return article;
    }

    private void ensureCanEdit(Article article, LoginUser loginUser) {
        if (!article.getAuthorId().equals(loginUser.getUserId()) && !isAdmin(loginUser)) {
            throw new BusinessException("无权限编辑该文章");
        }
    }

    private void ensureCanDelete(Article article, LoginUser loginUser) {
        if (!article.getAuthorId().equals(loginUser.getUserId()) && !isAdmin(loginUser)) {
            throw new BusinessException("无权限删除该文章");
        }
    }

    private boolean isAdmin(LoginUser loginUser) {
        return loginUser.getRoles().stream()
                .map(role -> role.toLowerCase(Locale.ROOT))
                .anyMatch(role -> "admin".equals(role) || "super_admin".equals(role));
    }

    private void validatePublishFields(Article article) {
        if (!StringUtils.hasText(article.getTitle())) {
            throw new BusinessException("文章标题不能为空");
        }
        if (!StringUtils.hasText(article.getContent())) {
            throw new BusinessException("文章正文不能为空");
        }
        if (article.getCategoryId() == null) {
            throw new BusinessException("文章分类不能为空");
        }
        validateCategory(article.getCategoryId());
    }

    private Long normalizeCategoryId(Long categoryId, boolean required) {
        if (categoryId == null) {
            if (required) {
                throw new BusinessException("文章分类不能为空");
            }
            return null;
        }
        return validateCategory(categoryId).getId();
    }

    private Category validateCategory(Long categoryId) {
        Category category = categoryMapper.selectById(categoryId);
        if (category == null
                || !Integer.valueOf(STATUS_ENABLED).equals(category.getStatus())
                || Integer.valueOf(CommonConstants.DELETED).equals(category.getIsDeleted())) {
            throw new BusinessException("文章分类不存在或已禁用");
        }
        return category;
    }

    private List<Tag> validateTags(List<Long> tagIds) {
        List<Long> distinctIds = distinctIds(tagIds);
        if (distinctIds.isEmpty()) {
            return Collections.emptyList();
        }
        List<Tag> tags = tagMapper.selectBatchIds(distinctIds).stream()
                .filter(tag -> Integer.valueOf(STATUS_ENABLED).equals(tag.getStatus()))
                .filter(tag -> Integer.valueOf(CommonConstants.NOT_DELETED).equals(tag.getIsDeleted()))
                .toList();
        if (tags.size() != distinctIds.size()) {
            throw new BusinessException("文章标签不存在或已禁用");
        }
        return tags;
    }

    private List<Long> distinctIds(List<Long> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            return Collections.emptyList();
        }
        Set<Long> distinct = new LinkedHashSet<>();
        for (Long id : ids) {
            if (id != null) {
                distinct.add(id);
            }
        }
        return new ArrayList<>(distinct);
    }

    private void replaceTagBindings(Long articleId, List<Tag> tags) {
        articleTagMapper.deleteByArticleId(articleId);
        saveTagBindings(articleId, tags);
    }

    private void saveTagBindings(Long articleId, List<Tag> tags) {
        LocalDateTime now = LocalDateTime.now();
        for (Tag tag : tags) {
            ArticleTag articleTag = new ArticleTag();
            articleTag.setId(IdWorker.getId());
            articleTag.setArticleId(articleId);
            articleTag.setTagId(tag.getId());
            articleTag.setCreateTime(now);
            articleTag.setUpdateTime(now);
            articleTag.setIsDeleted(CommonConstants.NOT_DELETED);
            articleTagMapper.insert(articleTag);
        }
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

    private List<Long> findArticleIdsByTag(Long tagId) {
        if (tagId == null) {
            return null;
        }
        List<ArticleTag> articleTags = articleTagMapper.selectList(new LambdaQueryWrapper<ArticleTag>()
                .eq(ArticleTag::getTagId, tagId)
                .eq(ArticleTag::getIsDeleted, CommonConstants.NOT_DELETED));
        return articleTags.stream().map(ArticleTag::getArticleId).distinct().toList();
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

    private ArticleVO toArticleVO(Article article, List<Tag> tags) {
        ArticleVO vo = new ArticleVO();
        fillArticleVO(vo, article, tags);
        return vo;
    }

    private void fillArticleVO(ArticleVO vo, Article article, List<Tag> tags) {
        vo.setId(article.getId());
        vo.setAuthorId(article.getAuthorId());
        vo.setAuthorNickname(findAuthorNickname(article.getAuthorId()));
        vo.setCategoryId(article.getCategoryId());
        vo.setCategoryName(findCategoryName(article.getCategoryId()));
        vo.setTitle(article.getTitle());
        vo.setSummary(article.getSummary());
        vo.setContent(article.getContent());
        vo.setCoverImage(article.getCoverImage());
        vo.setStatus(article.getStatus());
        vo.setCommentStatus(article.getCommentStatus());
        vo.setViewCount(defaultLong(article.getViewCount()));
        vo.setLikeCount(defaultLong(article.getLikeCount()));
        vo.setFavoriteCount(defaultLong(article.getFavoriteCount()));
        vo.setCommentCount(defaultLong(article.getCommentCount()));
        vo.setPublishTime(article.getPublishTime());
        vo.setCreateTime(article.getCreateTime());
        vo.setUpdateTime(article.getUpdateTime());
        vo.setTags(toTagVOs(tags));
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

    private Integer normalizeCommentStatus(Integer commentStatus) {
        if (commentStatus == null) {
            return COMMENT_OPEN;
        }
        if (commentStatus != COMMENT_OPEN && commentStatus != COMMENT_CLOSED) {
            throw new BusinessException("评论状态不正确");
        }
        return commentStatus;
    }

    private String normalizeRequired(String value) {
        return value == null ? "" : value.trim();
    }

    private String defaultString(String value) {
        return value == null ? "" : value.trim();
    }

    private Long defaultLong(Long value) {
        return value == null ? 0L : value;
    }
}
