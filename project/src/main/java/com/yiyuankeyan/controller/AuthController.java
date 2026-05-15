package com.yiyuankeyan.controller;

import com.yiyuankeyan.domain.dto.LoginRequest;
import com.yiyuankeyan.domain.dto.ChangePasswordRequest;
import com.yiyuankeyan.domain.vo.CaptchaVO;
import com.yiyuankeyan.domain.vo.LoginUserInfoVO;
import com.yiyuankeyan.domain.vo.LoginVO;
import com.yiyuankeyan.domain.vo.MenuPermissionVO;
import com.yiyuankeyan.domain.vo.PermissionFlagsVO;
import com.yiyuankeyan.service.AuthService;
import com.yiyuankeyan.utils.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    @GetMapping("/captcha")
    public ApiResponse<CaptchaVO> captcha() {
        return ApiResponse.success(authService.getCaptcha());
    }

    @PostMapping("/login")
    public ApiResponse<LoginVO> login(@Valid @RequestBody LoginRequest request, HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getRemoteAddr();
        String userAgent = httpServletRequest.getHeader(HttpHeaders.USER_AGENT);
        return ApiResponse.success(authService.login(request, ip, userAgent));
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
        authService.logout(authorization);
        return ApiResponse.success();
    }

    @GetMapping("/info")
    public ApiResponse<LoginUserInfoVO> info() {
        return ApiResponse.success(authService.getCurrentUserInfo());
    }

    @GetMapping("/menus")
    public ApiResponse<MenuPermissionVO> menus() {
        return ApiResponse.success(authService.getCurrentUserMenus());
    }

    @GetMapping("/permissions")
    public ApiResponse<PermissionFlagsVO> permissions() {
        return ApiResponse.success(authService.getCurrentUserPermissions());
    }

    @PutMapping("/password")
    public ApiResponse<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request,
                                            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
                                            HttpServletRequest httpServletRequest) {
        authService.changePassword(request, authorization, httpServletRequest.getRemoteAddr());
        return ApiResponse.success();
    }
}
