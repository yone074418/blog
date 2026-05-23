package com.example.blog.security;

import java.util.List;

public class LoginUser {

    private final Long userId;
    private final String username;
    private final List<String> roles;

    public LoginUser(Long userId, String username, List<String> roles) {
        this.userId = userId;
        this.username = username;
        this.roles = roles;
    }

    public Long getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public List<String> getRoles() {
        return roles;
    }
}
