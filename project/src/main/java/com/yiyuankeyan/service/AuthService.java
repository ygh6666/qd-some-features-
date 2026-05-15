package com.yiyuankeyan.service;

import com.yiyuankeyan.domain.dto.LoginRequest;
import com.yiyuankeyan.domain.dto.ChangePasswordRequest;
import com.yiyuankeyan.domain.vo.CaptchaVO;
import com.yiyuankeyan.domain.vo.LoginUserInfoVO;
import com.yiyuankeyan.domain.vo.LoginVO;
import com.yiyuankeyan.domain.vo.MenuPermissionVO;
import com.yiyuankeyan.domain.vo.PermissionFlagsVO;

public interface AuthService {

    CaptchaVO getCaptcha();

    LoginVO login(LoginRequest request, String ip, String userAgent);

    void logout(String authorizationHeader);

    LoginUserInfoVO getCurrentUserInfo();

    MenuPermissionVO getCurrentUserMenus();

    PermissionFlagsVO getCurrentUserPermissions();

    void changePassword(ChangePasswordRequest request, String authorizationHeader, String ip);
}
