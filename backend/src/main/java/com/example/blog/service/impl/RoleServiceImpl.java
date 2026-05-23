package com.example.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.example.blog.common.constant.CommonConstants;
import com.example.blog.entity.Role;
import com.example.blog.entity.UserRole;
import com.example.blog.exception.BusinessException;
import com.example.blog.mapper.RoleMapper;
import com.example.blog.mapper.UserRoleMapper;
import com.example.blog.service.RoleService;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

@Service
public class RoleServiceImpl implements RoleService {

    private static final int ROLE_STATUS_NORMAL = 1;
    private static final String DEFAULT_ROLE_KEY = "user";

    private final RoleMapper roleMapper;
    private final UserRoleMapper userRoleMapper;

    public RoleServiceImpl(RoleMapper roleMapper, UserRoleMapper userRoleMapper) {
        this.roleMapper = roleMapper;
        this.userRoleMapper = userRoleMapper;
    }

    @Override
    public List<String> getRoleKeysByUserId(Long userId) {
        List<UserRole> userRoles = userRoleMapper.selectList(new LambdaQueryWrapper<UserRole>()
                .eq(UserRole::getUserId, userId)
                .eq(UserRole::getIsDeleted, CommonConstants.NOT_DELETED));
        if (CollectionUtils.isEmpty(userRoles)) {
            return List.of();
        }

        List<Long> roleIds = userRoles.stream()
                .map(UserRole::getRoleId)
                .distinct()
                .toList();
        return selectActiveRoles(roleIds).stream()
                .map(Role::getRoleKey)
                .distinct()
                .toList();
    }

    @Override
    public List<SimpleGrantedAuthority> getAuthoritiesByUserId(Long userId) {
        return getRoleKeysByUserId(userId).stream()
                .map(this::toRoleAuthority)
                .map(SimpleGrantedAuthority::new)
                .toList();
    }

    @Override
    public void bindDefaultUserRole(Long userId) {
        Role role = roleMapper.selectOne(new LambdaQueryWrapper<Role>()
                .eq(Role::getRoleKey, DEFAULT_ROLE_KEY)
                .eq(Role::getStatus, ROLE_STATUS_NORMAL)
                .eq(Role::getIsDeleted, CommonConstants.NOT_DELETED)
                .last("LIMIT 1"));
        if (role == null) {
            throw new BusinessException("默认普通用户角色不存在");
        }

        LocalDateTime now = LocalDateTime.now();
        UserRole userRole = new UserRole();
        userRole.setId(IdWorker.getId());
        userRole.setUserId(userId);
        userRole.setRoleId(role.getId());
        userRole.setCreateTime(now);
        userRole.setUpdateTime(now);
        userRole.setIsDeleted(CommonConstants.NOT_DELETED);
        userRoleMapper.insert(userRole);
    }

    private List<Role> selectActiveRoles(Collection<Long> roleIds) {
        return roleMapper.selectBatchIds(roleIds).stream()
                .filter(role -> Integer.valueOf(ROLE_STATUS_NORMAL).equals(role.getStatus()))
                .filter(role -> Integer.valueOf(CommonConstants.NOT_DELETED).equals(role.getIsDeleted()))
                .toList();
    }

    private String toRoleAuthority(String roleKey) {
        return "ROLE_" + roleKey.toUpperCase(Locale.ROOT);
    }
}
