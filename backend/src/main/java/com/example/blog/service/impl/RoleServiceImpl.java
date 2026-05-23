package com.example.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.example.blog.common.constant.CommonConstants;
import com.example.blog.entity.Permission;
import com.example.blog.entity.Role;
import com.example.blog.entity.RolePermission;
import com.example.blog.entity.UserRole;
import com.example.blog.exception.BusinessException;
import com.example.blog.mapper.PermissionMapper;
import com.example.blog.mapper.RoleMapper;
import com.example.blog.mapper.RolePermissionMapper;
import com.example.blog.mapper.UserRoleMapper;
import com.example.blog.service.RoleService;
import com.example.blog.vo.PermissionVO;
import com.example.blog.vo.RoleVO;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

@Service
public class RoleServiceImpl implements RoleService {

    private static final int ROLE_STATUS_NORMAL = 1;
    private static final String DEFAULT_ROLE_KEY = "user";

    private final RoleMapper roleMapper;
    private final UserRoleMapper userRoleMapper;
    private final PermissionMapper permissionMapper;
    private final RolePermissionMapper rolePermissionMapper;

    public RoleServiceImpl(
            RoleMapper roleMapper,
            UserRoleMapper userRoleMapper,
            PermissionMapper permissionMapper,
            RolePermissionMapper rolePermissionMapper) {
        this.roleMapper = roleMapper;
        this.userRoleMapper = userRoleMapper;
        this.permissionMapper = permissionMapper;
        this.rolePermissionMapper = rolePermissionMapper;
    }

    @Override
    public List<RoleVO> listRoles() {
        return roleMapper.selectList(new LambdaQueryWrapper<Role>()
                        .eq(Role::getIsDeleted, CommonConstants.NOT_DELETED)
                        .orderByAsc(Role::getCreateTime)
                        .orderByAsc(Role::getId))
                .stream()
                .map(this::toRoleVO)
                .toList();
    }

    @Override
    public List<PermissionVO> listPermissions() {
        return permissionMapper.selectList(new LambdaQueryWrapper<Permission>()
                        .eq(Permission::getIsDeleted, CommonConstants.NOT_DELETED)
                        .orderByAsc(Permission::getSortOrder)
                        .orderByAsc(Permission::getCreateTime)
                        .orderByAsc(Permission::getId))
                .stream()
                .map(this::toPermissionVO)
                .toList();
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

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRolePermissions(Long roleId, List<Long> permissionIds) {
        Role role = roleMapper.selectById(roleId);
        if (role == null || Integer.valueOf(CommonConstants.DELETED).equals(role.getIsDeleted())) {
            throw new BusinessException("角色不存在");
        }

        List<Long> distinctPermissionIds = permissionIds.stream()
                .distinct()
                .toList();
        List<Permission> permissions = permissionMapper.selectBatchIds(distinctPermissionIds).stream()
                .filter(permission -> Integer.valueOf(ROLE_STATUS_NORMAL).equals(permission.getStatus()))
                .filter(permission -> Integer.valueOf(CommonConstants.NOT_DELETED).equals(permission.getIsDeleted()))
                .toList();
        if (permissions.size() != distinctPermissionIds.size()) {
            throw new BusinessException("权限不存在或已被禁用");
        }

        rolePermissionMapper.delete(new LambdaQueryWrapper<RolePermission>()
                .eq(RolePermission::getRoleId, roleId)
                .eq(RolePermission::getIsDeleted, CommonConstants.NOT_DELETED));

        LocalDateTime now = LocalDateTime.now();
        for (Long permissionId : distinctPermissionIds) {
            RolePermission rolePermission = new RolePermission();
            rolePermission.setId(IdWorker.getId());
            rolePermission.setRoleId(roleId);
            rolePermission.setPermissionId(permissionId);
            rolePermission.setCreateTime(now);
            rolePermission.setUpdateTime(now);
            rolePermission.setIsDeleted(CommonConstants.NOT_DELETED);
            rolePermissionMapper.insert(rolePermission);
        }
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

    private PermissionVO toPermissionVO(Permission permission) {
        PermissionVO vo = new PermissionVO();
        vo.setId(permission.getId());
        vo.setPermissionName(permission.getPermissionName());
        vo.setPermissionKey(permission.getPermissionKey());
        vo.setPermissionType(permission.getPermissionType());
        vo.setParentId(permission.getParentId());
        vo.setPath(permission.getPath());
        vo.setMethod(permission.getMethod());
        vo.setSortOrder(permission.getSortOrder());
        vo.setStatus(permission.getStatus());
        vo.setCreateTime(permission.getCreateTime());
        return vo;
    }
}
