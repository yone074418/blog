package com.example.blog.service;

import com.example.blog.common.result.PageResult;
import com.example.blog.dto.ArticleDraftRequest;
import com.example.blog.dto.ArticlePreviewRequest;
import com.example.blog.dto.ArticleQueryRequest;
import com.example.blog.dto.ArticleUpdateRequest;
import com.example.blog.vo.ArticleDetailVO;
import com.example.blog.vo.ArticleListVO;
import com.example.blog.vo.ArticlePreviewVO;
import com.example.blog.vo.ArticleVO;

public interface ArticleService {

    ArticleVO saveDraft(ArticleDraftRequest request);

    ArticleVO updateArticle(Long id, ArticleUpdateRequest request);

    ArticlePreviewVO preview(ArticlePreviewRequest request);

    ArticleVO publish(Long id);

    void deleteArticle(Long id);

    PageResult<ArticleListVO> listMyArticles(ArticleQueryRequest request);

    PageResult<ArticleListVO> listPublicArticles(ArticleQueryRequest request);

    ArticleDetailVO getPublicArticleDetail(Long id);
}
