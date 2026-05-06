package com.ai.controller;

import com.ai.common.Result;
import com.ai.dto.LoginRequest;
import com.ai.dto.RegisterRequest;
import com.ai.dto.UserResponse;
import com.ai.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@Tag(name = "认证管理")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @Operation(summary = "用户注册")
    @PostMapping("/register")
    public Result register(@Valid @RequestBody RegisterRequest request) {
        UserResponse response = authService.register(request);
        return Result.success(response);
    }

    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public Result login(@Valid @RequestBody LoginRequest request) {
        String token = authService.login(request);
        return Result.success(token);
    }

    @Operation(summary = "用户退出登录")
    @PostMapping("/logout")
    public Result logout() {
        authService.logout();
        return Result.success();
    }
}
