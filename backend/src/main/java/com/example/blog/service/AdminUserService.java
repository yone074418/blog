package com.example.blog.service;

import com.example.blog.common.result.PageResult;
import com.example.blog.dto.AdminUserQueryRequest;
import com.example.blog.dto.AdminUserRoleUpdateRequest;
import com.example.blog.dto.AdminUserStatusUpdateRequest;
import com.example.blog.vo.AdminUserDetailVO;
import com.example.blog.vo.AdminUserVO;

public interface AdminUserService {

    PageResult<AdminUserVO> listUsers(AdminUserQueryRequest request);

    AdminUserDetailVO getUserDetail(Long id);

    void updateUserStatus(Long id, AdminUserStatusUpdateRequest request);

    void updateUserRoles(Long id, AdminUserRoleUpdateRequest request);
}
