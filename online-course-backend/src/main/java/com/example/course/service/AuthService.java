package com.example.course.service;

import com.example.course.dto.LoginDTO;
import com.example.course.dto.LoginVO;
import com.example.course.entity.User;

public interface AuthService {

    /** 登录，成功返回 token 与用户信息 */
    LoginVO login(LoginDTO dto);

    /** 根据 UserContext 中的 userId 查当前用户（刷新页面后调用） */
    User currentUser();
}
