package com.example.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.blog.common.constant.CommonConstants;
import com.example.blog.common.result.PageResult;
import com.example.blog.dto.AdminTaxonomyQueryRequest;
import com.example.blog.dto.TagCreateRequest;
import com.example.blog.dto.TagUpdateRequest;
import com.example.blog.entity.Tag;
import com.example.blog.exception.BusinessException;
import com.example.blog.mapper.TagMapper;
import com.example.blog.service.TagService;
import com.example.blog.vo.TagVO;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class TagServiceImpl implements TagService {

    private static final int STATUS_ENABLED = 1;

    private final TagMapper tagMapper;

    public TagServiceImpl(TagMapper tagMapper) {
        this.tagMapper = tagMapper;
    }

    @Override
    public List<TagVO> listPublicTags() {
        return tagMapper.selectList(baseQuery()
                        .eq(Tag::getStatus, STATUS_ENABLED)
                        .orderByDesc(Tag::getArticleCount)
                        .orderByAsc(Tag::getCreateTime)
                        .orderByAsc(Tag::getId))
                .stream()
                .map(this::toVO)
                .toList();
    }

    @Override
    public TagVO getPublicTag(Long id) {
        Tag tag = tagMapper.selectOne(baseQuery()
                .eq(Tag::getId, id)
                .eq(Tag::getStatus, STATUS_ENABLED)
                .last("LIMIT 1"));
        if (tag == null) {
            throw new BusinessException("标签不存在或已禁用");
        }
        return toVO(tag);
    }

    @Override
    public List<TagVO> listAdminTags() {
        return tagMapper.selectList(baseQuery()
                        .orderByDesc(Tag::getArticleCount)
                        .orderByAsc(Tag::getCreateTime)
                        .orderByAsc(Tag::getId))
                .stream()
                .map(this::toVO)
                .toList();
    }

    @Override
    public PageResult<TagVO> pageAdminTags(AdminTaxonomyQueryRequest request) {
        LambdaQueryWrapper<Tag> wrapper = baseQuery();
        if (StringUtils.hasText(request.getKeyword())) {
            String keyword = request.getKeyword().trim();
            wrapper.and(w -> w.like(Tag::getTagName, keyword)
                    .or()
                    .like(Tag::getSlug, keyword)
                    .or()
                    .like(Tag::getDescription, keyword));
        }
        if (request.getStatus() != null) {
            wrapper.eq(Tag::getStatus, request.getStatus());
        }
        wrapper.orderByDesc(Tag::getArticleCount)
                .orderByAsc(Tag::getCreateTime)
                .orderByAsc(Tag::getId);
        Page<Tag> page = tagMapper.selectPage(new Page<>(request.getPageNum(), request.getPageSize()), wrapper);
        return PageResult.of(page.getRecords().stream().map(this::toVO).toList(),
                page.getTotal(),
                page.getCurrent(),
                page.getSize());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TagVO createTag(TagCreateRequest request) {
        String tagName = normalize(request.getTagName());
        String slug = normalize(request.getSlug());
        ensureNameUnique(tagName, null);
        ensureSlugUnique(slug, null);

        LocalDateTime now = LocalDateTime.now();
        Tag tag = new Tag();
        tag.setId(IdWorker.getId());
        tag.setTagName(tagName);
        tag.setSlug(slug);
        tag.setDescription(defaultString(request.getDescription()));
        tag.setArticleCount(0);
        tag.setStatus(request.getStatus());
        tag.setCreateTime(now);
        tag.setUpdateTime(now);
        tag.setIsDeleted(CommonConstants.NOT_DELETED);
        tagMapper.insert(tag);
        return toVO(tag);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TagVO updateTag(Long id, TagUpdateRequest request) {
        Tag tag = findAdminTag(id);
        String tagName = normalize(request.getTagName());
        String slug = normalize(request.getSlug());
        ensureNameUnique(tagName, id);
        ensureSlugUnique(slug, id);

        tag.setTagName(tagName);
        tag.setSlug(slug);
        tag.setDescription(defaultString(request.getDescription()));
        tag.setStatus(request.getStatus());
        tag.setUpdateTime(LocalDateTime.now());
        tagMapper.updateById(tag);
        return toVO(tag);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTag(Long id) {
        findAdminTag(id);
        tagMapper.deleteById(id);
    }

    private Tag findAdminTag(Long id) {
        Tag tag = tagMapper.selectById(id);
        if (tag == null || Integer.valueOf(CommonConstants.DELETED).equals(tag.getIsDeleted())) {
            throw new BusinessException("标签不存在");
        }
        return tag;
    }

    private LambdaQueryWrapper<Tag> baseQuery() {
        return new LambdaQueryWrapper<Tag>()
                .eq(Tag::getIsDeleted, CommonConstants.NOT_DELETED);
    }

    private void ensureNameUnique(String tagName, Long excludeId) {
        LambdaQueryWrapper<Tag> wrapper = baseQuery().eq(Tag::getTagName, tagName);
        if (excludeId != null) {
            wrapper.ne(Tag::getId, excludeId);
        }
        if (tagMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("标签名称已存在");
        }
    }

    private void ensureSlugUnique(String slug, Long excludeId) {
        LambdaQueryWrapper<Tag> wrapper = baseQuery().eq(Tag::getSlug, slug);
        if (excludeId != null) {
            wrapper.ne(Tag::getId, excludeId);
        }
        if (tagMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("标签别名已存在");
        }
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim();
    }

    private String defaultString(String value) {
        return value == null ? "" : value.trim();
    }

    private TagVO toVO(Tag tag) {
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
}
