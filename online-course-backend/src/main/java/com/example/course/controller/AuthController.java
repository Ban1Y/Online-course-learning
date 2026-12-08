package com.example.course.controller;

import com.example.course.common.Result;
import com.example.course.dto.LoginDTO;
import com.example.course.dto.LoginVO;
import com.example.course.entity.User;
import com.example.course.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "01. 认证")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "登录")
    @PostMapping("/login")
    public Result<LoginVO> login(@RequestBody @Valid LoginDTO dto) {
        return Result.ok(authService.login(dto));
    }

    @Operation(summary = "获取当前登录用户")
    @GetMapping("/me")
    public Result<User> me() {
        return Result.ok(authService.currentUser());
    }

    @Operation(summary = "退出登录（前端清 token 即可，此接口用于统一入口）")
    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.ok();
    }
}
