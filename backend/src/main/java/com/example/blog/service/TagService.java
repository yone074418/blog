package com.example.blog.service;

import com.example.blog.common.result.PageResult;
import com.example.blog.dto.AdminTaxonomyQueryRequest;
import com.example.blog.dto.TagCreateRequest;
import com.example.blog.dto.TagUpdateRequest;
import com.example.blog.vo.TagVO;
import java.util.List;

public interface TagService {

    List<TagVO> listPublicTags();

    TagVO getPublicTag(Long id);

    List<TagVO> listAdminTags();

    PageResult<TagVO> pageAdminTags(AdminTaxonomyQueryRequest request);

    TagVO createTag(TagCreateRequest request);

    TagVO updateTag(Long id, TagUpdateRequest request);

    void deleteTag(Long id);
}
