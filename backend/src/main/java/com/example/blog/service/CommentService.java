package com.example.blog.service;

import com.example.blog.common.result.PageResult;
import com.example.blog.dto.CommentCreateRequest;
import com.example.blog.dto.CommentQueryRequest;
import com.example.blog.dto.PageQuery;
import com.example.blog.vo.AdminCommentVO;
import com.example.blog.vo.CommentVO;

public interface CommentService {

    PageResult<CommentVO> listArticleComments(Long articleId, PageQuery query);

    CommentVO createComment(Long articleId, CommentCreateRequest request);

    void deleteComment(Long id);

    PageResult<AdminCommentVO> listAdminComments(CommentQueryRequest request);

    void deleteCommentByAdmin(Long id);
}
