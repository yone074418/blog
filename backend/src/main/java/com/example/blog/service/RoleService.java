package com.example.blog.service;

import com.example.blog.vo.PermissionVO;
import com.example.blog.vo.RoleVO;
import java.util.List;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

public interface RoleService {

    List<RoleVO> listRoles();

    List<PermissionVO> listPermissions();

    List<String> getRoleKeysByUserId(Long userId);

    List<SimpleGrantedAuthority> getAuthoritiesByUserId(Long userId);

    void bindDefaultUserRole(Long userId);

    void updateRolePermissions(Long roleId, List<Long> permissionIds);
}
