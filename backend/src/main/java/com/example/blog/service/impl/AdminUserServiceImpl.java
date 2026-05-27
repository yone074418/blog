package com.example.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.blog.common.constant.CommonConstants;
import com.example.blog.common.result.PageResult;
import com.example.blog.dto.AdminUserQueryRequest;
import com.example.blog.dto.AdminUserRoleUpdateRequest;
import com.example.blog.dto.AdminUserStatusUpdateRequest;
import com.example.blog.entity.Role;
import com.example.blog.entity.User;
import com.example.blog.entity.UserRole;
import com.example.blog.exception.BusinessException;
import com.example.blog.mapper.RoleMapper;
import com.example.blog.mapper.UserMapper;
import com.example.blog.mapper.UserRoleMapper;
import com.example.blog.security.CurrentUserContext;
import com.example.blog.security.LoginUser;
import com.example.blog.service.AdminUserService;
import com.example.blog.vo.AdminUserDetailVO;
import com.example.blog.vo.AdminUserVO;
import com.example.blog.vo.RoleVO;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

@Service
public class AdminUserServiceImpl implements AdminUserService {

    private static final int STATUS_DISABLED = 0;
    private static final int STATUS_NORMAL = 1;
    private static final String SUPER_ADMIN_ROLE = "super_admin";

    private final UserMapper userMapper;
    private final RoleMapper roleMapper;
    private final UserRoleMapper userRoleMapper;
    private final CurrentUserContext currentUserContext;

    public AdminUserServiceImpl(
            UserMapper userMapper,
            RoleMapper roleMapper,
            UserRoleMapper userRoleMapper,
            CurrentUserContext currentUserContext) {
        this.userMapper = userMapper;
        this.roleMapper = roleMapper;
        this.userRoleMapper = userRoleMapper;
        this.currentUserContext = currentUserContext;
    }

    @Override
    public PageResult<AdminUserVO> listUsers(AdminUserQueryRequest request) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<User>()
                .eq(User::getIsDeleted, CommonConstants.NOT_DELETED)
                .orderByDesc(User::getCreateTime)
                .orderByDesc(User::getId);
        if (StringUtils.hasText(request.getUsername())) {
            wrapper.like(User::getUsername, request.getUsername().trim());
        }
        if (StringUtils.hasText(request.getNickname())) {
            wrapper.like(User::getNickname, request.getNickname().trim());
        }
        if (request.getStatus() != null) {
            wrapper.eq(User::getStatus, request.getStatus());
        }

        Page<User> page = userMapper.selectPage(new Page<>(request.getPageNum(), request.getPageSize()), wrapper);
        return PageResult.of(page.getRecords().stream().map(this::toAdminUserVO).toList(),
                page.getTotal(),
                page.getCurrent(),
                page.getSize());
    }

    @Override
    public AdminUserDetailVO getUserDetail(Long id) {
        User user = findActiveUser(id);
        AdminUserDetailVO vo = new AdminUserDetailVO();
        fillAdminUserVO(vo, user);
        vo.setRoles(findActiveRolesByUserId(id).stream().map(this::toRoleVO).toList());
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUserStatus(Long id, AdminUserStatusUpdateRequest request) {
        if (!Integer.valueOf(STATUS_DISABLED).equals(request.getStatus())
                && !Integer.valueOf(STATUS_NORMAL).equals(request.getStatus())) {
            throw new BusinessException("用户状态不正确");
        }
        User user = findActiveUser(id);
        ensureCurrentAdminCanOperate(user.getId());
        user.setStatus(request.getStatus());
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUserRoles(Long id, AdminUserRoleUpdateRequest request) {
        findActiveUser(id);
        List<Long> distinctRoleIds = distinctIds(request.getRoleIds());
        List<Role> roles = roleMapper.selectBatchIds(distinctRoleIds).stream()
                .filter(role -> Integer.valueOf(STATUS_NORMAL).equals(role.getStatus()))
                .filter(role -> Integer.valueOf(CommonConstants.NOT_DELETED).equals(role.getIsDeleted()))
                .toList();
        if (roles.size() != distinctRoleIds.size()) {
            throw new BusinessException("角色不存在或已被禁用");
        }

        userRoleMapper.delete(new LambdaQueryWrapper<UserRole>()
                .eq(UserRole::getUserId, id)
                .eq(UserRole::getIsDeleted, CommonConstants.NOT_DELETED));

        LocalDateTime now = LocalDateTime.now();
        for (Long roleId : distinctRoleIds) {
            UserRole userRole = new UserRole();
            userRole.setId(IdWorker.getId());
            userRole.setUserId(id);
            userRole.setRoleId(roleId);
            userRole.setCreateTime(now);
            userRole.setUpdateTime(now);
            userRole.setIsDeleted(CommonConstants.NOT_DELETED);
            userRoleMapper.insert(userRole);
        }
    }

    private User findActiveUser(Long id) {
        User user = userMapper.selectById(id);
        if (user == null || Integer.valueOf(CommonConstants.DELETED).equals(user.getIsDeleted())) {
            throw new BusinessException("用户不存在");
        }
        return user;
    }

    private void ensureCurrentAdminCanOperate(Long targetUserId) {
        LoginUser loginUser = currentUserContext.requireLoginUser();
        if (!isSuperAdmin(loginUser) && hasSuperAdminRole(targetUserId)) {
            throw new BusinessException("普通管理员不能操作超级管理员");
        }
    }

    private boolean isSuperAdmin(LoginUser loginUser) {
        return loginUser.getRoles().stream()
                .map(role -> role.toLowerCase(Locale.ROOT))
                .anyMatch(SUPER_ADMIN_ROLE::equals);
    }

    private boolean hasSuperAdminRole(Long userId) {
        return findActiveRolesByUserId(userId).stream()
                .map(Role::getRoleKey)
                .filter(StringUtils::hasText)
                .map(roleKey -> roleKey.toLowerCase(Locale.ROOT))
                .anyMatch(SUPER_ADMIN_ROLE::equals);
    }

    private List<Role> findActiveRolesByUserId(Long userId) {
        List<UserRole> userRoles = userRoleMapper.selectList(new LambdaQueryWrapper<UserRole>()
                .eq(UserRole::getUserId, userId)
                .eq(UserRole::getIsDeleted, CommonConstants.NOT_DELETED));
        if (CollectionUtils.isEmpty(userRoles)) {
            return List.of();
        }
        List<Long> roleIds = userRoles.stream().map(UserRole::getRoleId).distinct().toList();
        return roleMapper.selectBatchIds(roleIds).stream()
                .filter(role -> Integer.valueOf(CommonConstants.NOT_DELETED).equals(role.getIsDeleted()))
                .toList();
    }

    private List<Long> distinctIds(List<Long> ids) {
        Set<Long> distinct = new LinkedHashSet<>();
        if (ids != null) {
            for (Long id : ids) {
                if (id != null) {
                    distinct.add(id);
                }
            }
        }
        if (distinct.isEmpty()) {
            throw new BusinessException("角色列表不能为空");
        }
        return new ArrayList<>(distinct);
    }

    private AdminUserVO toAdminUserVO(User user) {
        AdminUserVO vo = new AdminUserVO();
        fillAdminUserVO(vo, user);
        return vo;
    }

    private void fillAdminUserVO(AdminUserVO vo, User user) {
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setEmail(user.getEmail());
        vo.setPhone(user.getPhone());
        vo.setAvatar(user.getAvatar());
        vo.setBio(user.getBio());
        vo.setStatus(user.getStatus());
        vo.setLastLoginTime(user.getLastLoginTime());
        vo.setCreateTime(user.getCreateTime());
        vo.setUpdateTime(user.getUpdateTime());
    }

    private RoleVO toRoleVO(Role role) {
        RoleVO vo = new RoleVO();
        vo.setId(role.getId());
        vo.setRoleName(role.getRoleName());
        vo.setRoleKey(role.getRoleKey());
        vo.setDescription(role.getDescription());
        vo.setStatus(role.getStatus());
        vo.setCreateTime(role.getCreateTime());
        return vo;
    }
}
