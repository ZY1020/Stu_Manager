package com.student.management.controller;

import com.student.management.common.ApiResponse;
import com.student.management.dto.LoginRequest;
import com.student.management.dto.LoginResponse;
import com.student.management.model.SessionUser;
import com.student.management.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.success("登录成功", authService.login(request));
    }

    @GetMapping("/profile")
    public ApiResponse<SessionUser> profile() {
        return ApiResponse.success(authService.currentUser());
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(@RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        authService.logout(authorizationHeader);
        return ApiResponse.success("退出成功", null);
    }

    @GetMapping("/accounts")
    public ApiResponse<Object> accounts(HttpServletRequest request) {
        return ApiResponse.success(java.util.List.of(
            java.util.Map.of("username", "admin", "password", "admin123", "role", "管理员"),
            java.util.Map.of("username", "staff", "password", "staff123", "role", "教务"),
            java.util.Map.of("username", "teacher", "password", "teacher123", "role", "教师"),
            java.util.Map.of("username", "student", "password", "student123", "role", "学生")
        ));
    }
}
