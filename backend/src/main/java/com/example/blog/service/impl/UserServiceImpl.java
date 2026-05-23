package com.example.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.blog.common.constant.CommonConstants;
import com.example.blog.dto.UserLoginRequest;
import com.example.blog.dto.UserRegisterRequest;
import com.example.blog.entity.User;
import com.example.blog.exception.BusinessException;
import com.example.blog.mapper.UserMapper;
import com.example.blog.security.JwtTokenProvider;
import com.example.blog.security.LoginUser;
import com.example.blog.service.RoleService;
import com.example.blog.service.UserService;
import com.example.blog.vo.UserLoginVO;
import com.example.blog.vo.UserVO;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private static final int USER_STATUS_NORMAL = 1;

    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final RoleService roleService;

    public UserServiceImpl(PasswordEncoder passwordEncoder, JwtTokenProvider jwtTokenProvider, RoleService roleService) {
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
        this.roleService = roleService;
    }

    @Override
    public UserVO register(UserRegisterRequest request) {
        if (existsByUsername(request.getUsername())) {
            throw new BusinessException("用户名已存在");
        }

        LocalDateTime now = LocalDateTime.now();
        User user = new User();
        user.setId(IdWorker.getId());
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(StringUtils.hasText(request.getNickname()) ? request.getNickname() : request.getUsername());
        user.setEmail(request.getEmail());
        user.setAvatar("");
        user.setBio("");
        user.setStatus(USER_STATUS_NORMAL);
        user.setCreateTime(now);
        user.setUpdateTime(now);
        user.setIsDeleted(CommonConstants.NOT_DELETED);
        baseMapper.insert(user);
        roleService.bindDefaultUserRole(user.getId());
        return toUserVO(user, List.of("user"));
    }

    @Override
    public UserLoginVO login(UserLoginRequest request) {
        User user = getByUsername(request.getUsername());
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }
        if (!Integer.valueOf(USER_STATUS_NORMAL).equals(user.getStatus())) {
            throw new BusinessException("用户已被禁用");
        }

        String token = jwtTokenProvider.generateToken(user.getId(), user.getUsername());
        return new UserLoginVO(token, "Bearer", toUserVO(user, roleService.getRoleKeysByUserId(user.getId())));
    }

    @Override
    public UserVO getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof LoginUser loginUser)) {
            throw new BusinessException("用户未登录");
        }

        User user = baseMapper.selectById(loginUser.getUserId());
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (!Integer.valueOf(USER_STATUS_NORMAL).equals(user.getStatus())) {
            throw new BusinessException("用户已被禁用");
        }
        return toUserVO(user, roleService.getRoleKeysByUserId(user.getId()));
    }

    private boolean existsByUsername(String username) {
        Long count = baseMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username)
                .eq(User::getIsDeleted, CommonConstants.NOT_DELETED));
        return count != null && count > 0;
    }

    private User getByUsername(String username) {
        return baseMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username)
                .eq(User::getIsDeleted, CommonConstants.NOT_DELETED)
                .last("LIMIT 1"));
    }

    private UserVO toUserVO(User user, List<String> roles) {
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setEmail(user.getEmail());
        vo.setAvatar(user.getAvatar());
        vo.setStatus(user.getStatus());
        vo.setRoles(roles);
        vo.setCreateTime(user.getCreateTime());
        return vo;
    }
}
