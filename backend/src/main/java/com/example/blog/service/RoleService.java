package com.example.blog.service;

import java.util.List;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

public interface RoleService {

    List<String> getRoleKeysByUserId(Long userId);

    List<SimpleGrantedAuthority> getAuthoritiesByUserId(Long userId);

    void bindDefaultUserRole(Long userId);
}
