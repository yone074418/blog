package com.example.blog.service;

import com.example.blog.common.result.PageResult;
import com.example.blog.dto.AdminTaxonomyQueryRequest;
import com.example.blog.dto.CategoryCreateRequest;
import com.example.blog.dto.CategoryUpdateRequest;
import com.example.blog.vo.CategoryVO;
import java.util.List;

public interface CategoryService {

    List<CategoryVO> listPublicCategories();

    CategoryVO getPublicCategory(Long id);

    List<CategoryVO> listAdminCategories();

    PageResult<CategoryVO> pageAdminCategories(AdminTaxonomyQueryRequest request);

    CategoryVO createCategory(CategoryCreateRequest request);

    CategoryVO updateCategory(Long id, CategoryUpdateRequest request);

    void deleteCategory(Long id);
}
