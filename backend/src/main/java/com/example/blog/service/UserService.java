package com.example.blog.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.blog.dto.UserLoginRequest;
import com.example.blog.dto.UserPasswordUpdateRequest;
import com.example.blog.dto.UserProfileUpdateRequest;
import com.example.blog.dto.UserRegisterRequest;
import com.example.blog.entity.User;
import com.example.blog.vo.UserLoginVO;
import com.example.blog.vo.UserVO;

public interface UserService extends IService<User> {

    UserVO register(UserRegisterRequest request);

    UserLoginVO login(UserLoginRequest request);

    UserVO getCurrentUser();

    UserVO updateCurrentUser(UserProfileUpdateRequest request);

    void updateCurrentUserPassword(UserPasswordUpdateRequest request);
}
