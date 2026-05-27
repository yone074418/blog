package com.example.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.blog.common.constant.CommonConstants;
import com.example.blog.common.result.PageResult;
import com.example.blog.dto.AdminTaxonomyQueryRequest;
import com.example.blog.dto.CategoryCreateRequest;
import com.example.blog.dto.CategoryUpdateRequest;
import com.example.blog.entity.Category;
import com.example.blog.exception.BusinessException;
import com.example.blog.mapper.CategoryMapper;
import com.example.blog.service.CategoryService;
import com.example.blog.vo.CategoryVO;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class CategoryServiceImpl implements CategoryService {

    private static final int STATUS_ENABLED = 1;

    private final CategoryMapper categoryMapper;

    public CategoryServiceImpl(CategoryMapper categoryMapper) {
        this.categoryMapper = categoryMapper;
    }

    @Override
    public List<CategoryVO> listPublicCategories() {
        return categoryMapper.selectList(baseQuery()
                        .eq(Category::getStatus, STATUS_ENABLED)
                        .orderByAsc(Category::getSortOrder)
                        .orderByAsc(Category::getCreateTime)
                        .orderByAsc(Category::getId))
                .stream()
                .map(this::toVO)
                .toList();
    }

    @Override
    public CategoryVO getPublicCategory(Long id) {
        Category category = categoryMapper.selectOne(baseQuery()
                .eq(Category::getId, id)
                .eq(Category::getStatus, STATUS_ENABLED)
                .last("LIMIT 1"));
        if (category == null) {
            throw new BusinessException("分类不存在或已禁用");
        }
        return toVO(category);
    }

    @Override
    public List<CategoryVO> listAdminCategories() {
        return categoryMapper.selectList(baseQuery()
                        .orderByAsc(Category::getSortOrder)
                        .orderByAsc(Category::getCreateTime)
                        .orderByAsc(Category::getId))
                .stream()
                .map(this::toVO)
                .toList();
    }

    @Override
    public PageResult<CategoryVO> pageAdminCategories(AdminTaxonomyQueryRequest request) {
        LambdaQueryWrapper<Category> wrapper = baseQuery();
        if (StringUtils.hasText(request.getKeyword())) {
            String keyword = request.getKeyword().trim();
            wrapper.and(w -> w.like(Category::getCategoryName, keyword)
                    .or()
                    .like(Category::getSlug, keyword)
                    .or()
                    .like(Category::getDescription, keyword));
        }
        if (request.getStatus() != null) {
            wrapper.eq(Category::getStatus, request.getStatus());
        }
        wrapper.orderByAsc(Category::getSortOrder)
                .orderByAsc(Category::getCreateTime)
                .orderByAsc(Category::getId);
        Page<Category> page = categoryMapper.selectPage(
                new Page<>(request.getPageNum(), request.getPageSize()), wrapper);
        return PageResult.of(page.getRecords().stream().map(this::toVO).toList(),
                page.getTotal(),
                page.getCurrent(),
                page.getSize());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CategoryVO createCategory(CategoryCreateRequest request) {
        String categoryName = normalize(request.getCategoryName());
        String slug = normalize(request.getSlug());
        ensureNameUnique(categoryName, null);
        ensureSlugUnique(slug, null);

        LocalDateTime now = LocalDateTime.now();
        Category category = new Category();
        category.setId(IdWorker.getId());
        category.setCategoryName(categoryName);
        category.setSlug(slug);
        category.setDescription(defaultString(request.getDescription()));
        category.setSortOrder(request.getSortOrder());
        category.setStatus(request.getStatus());
        category.setCreateTime(now);
        category.setUpdateTime(now);
        category.setIsDeleted(CommonConstants.NOT_DELETED);
        categoryMapper.insert(category);
        return toVO(category);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CategoryVO updateCategory(Long id, CategoryUpdateRequest request) {
        Category category = findAdminCategory(id);
        String categoryName = normalize(request.getCategoryName());
        String slug = normalize(request.getSlug());
        ensureNameUnique(categoryName, id);
        ensureSlugUnique(slug, id);

        category.setCategoryName(categoryName);
        category.setSlug(slug);
        category.setDescription(defaultString(request.getDescription()));
        category.setSortOrder(request.getSortOrder());
        category.setStatus(request.getStatus());
        category.setUpdateTime(LocalDateTime.now());
        categoryMapper.updateById(category);
        return toVO(category);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCategory(Long id) {
        findAdminCategory(id);
        categoryMapper.deleteById(id);
    }

    private Category findAdminCategory(Long id) {
        Category category = categoryMapper.selectById(id);
        if (category == null || Integer.valueOf(CommonConstants.DELETED).equals(category.getIsDeleted())) {
            throw new BusinessException("分类不存在");
        }
        return category;
    }

    private LambdaQueryWrapper<Category> baseQuery() {
        return new LambdaQueryWrapper<Category>()
                .eq(Category::getIsDeleted, CommonConstants.NOT_DELETED);
    }

    private void ensureNameUnique(String categoryName, Long excludeId) {
        LambdaQueryWrapper<Category> wrapper = baseQuery().eq(Category::getCategoryName, categoryName);
        if (excludeId != null) {
            wrapper.ne(Category::getId, excludeId);
        }
        if (categoryMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("分类名称已存在");
        }
    }

    private void ensureSlugUnique(String slug, Long excludeId) {
        LambdaQueryWrapper<Category> wrapper = baseQuery().eq(Category::getSlug, slug);
        if (excludeId != null) {
            wrapper.ne(Category::getId, excludeId);
        }
        if (categoryMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("分类别名已存在");
        }
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim();
    }

    private String defaultString(String value) {
        return value == null ? "" : value.trim();
    }

    private CategoryVO toVO(Category category) {
        CategoryVO vo = new CategoryVO();
        vo.setId(category.getId());
        vo.setCategoryName(category.getCategoryName());
        vo.setSlug(category.getSlug());
        vo.setDescription(category.getDescription());
        vo.setSortOrder(category.getSortOrder());
        vo.setStatus(category.getStatus());
        vo.setCreateTime(category.getCreateTime());
        return vo;
    }
}
