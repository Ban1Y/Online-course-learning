package com.example.course.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.course.common.BizException;
import com.example.course.common.UserContext;
import com.example.course.dto.LoginDTO;
import com.example.course.dto.LoginVO;
import com.example.course.entity.User;
import com.example.course.mapper.UserMapper;
import com.example.course.security.JwtUtil;
import com.example.course.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Override
    public LoginVO login(LoginDTO dto) {
        User user = userMapper.selectOne(Wrappers.<User>lambdaQuery()
                .eq(User::getUsername, dto.getUsername()));
        // 用户不存在和密码错误返回同样的提示，避免被枚举账号
        if (user == null || !passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BizException(400, "用户名或密码错误");
        }
        String token = jwtUtil.generate(user.getId(), user.getUsername(), user.getRealName(), user.getRole());
        return new LoginVO(token, user);
    }

    @Override
    public User currentUser() {
        User user = userMapper.selectById(UserContext.userId());
        if (user == null) {
            throw new BizException(401, "用户不存在");
        }
        return user;
    }
}
