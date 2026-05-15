package com.yiyuankeyan.utils;

import com.yiyuankeyan.exception.BizException;
import com.yiyuankeyan.security.JwtUserPrincipal;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getPrincipal() == null) {
            throw new BizException(401, "未登录或登录已过期");
        }
        Object principal = authentication.getPrincipal();
        if (!(principal instanceof JwtUserPrincipal jwtUserPrincipal)) {
            throw new BizException(401, "未登录或登录已过期");
        }
        return jwtUserPrincipal.userId();
    }
}
