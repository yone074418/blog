package com.example.blog.service;

import com.example.blog.common.result.PageResult;
import com.example.blog.dto.PageQuery;
import com.example.blog.vo.ArticleListVO;

public interface ArticleInteractionService {

    void likeArticle(Long articleId);

    void unlikeArticle(Long articleId);

    void favoriteArticle(Long articleId);

    void unfavoriteArticle(Long articleId);

    PageResult<ArticleListVO> listMyFavorites(PageQuery query);
}
