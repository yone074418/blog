package com.example.blog.service;

import com.example.blog.common.result.PageResult;
import com.example.blog.dto.AdminArticleQueryRequest;
import com.example.blog.vo.ArticleListVO;

public interface AdminArticleService {

    PageResult<ArticleListVO> listArticles(AdminArticleQueryRequest request);

    void offlineArticle(Long id);

    void restoreArticle(Long id);

    void deleteArticle(Long id);
}
