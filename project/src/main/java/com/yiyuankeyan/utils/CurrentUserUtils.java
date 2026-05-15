package com.yiyuankeyan.utils;

import com.yiyuankeyan.domain.entity.SysUser;
import com.yiyuankeyan.repository.SysUserRepository;
import com.yiyuankeyan.security.JwtUserPrincipal;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class CurrentUserUtils {

    private CurrentUserUtils() {
    }

    public static JwtUserPrincipal currentPrincipal() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getPrincipal() == null) {
            return null;
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof JwtUserPrincipal jwtUserPrincipal) {
            return jwtUserPrincipal;
        }
        return null;
    }

    public static String currentUsername() {
        JwtUserPrincipal principal = currentPrincipal();
        return principal == null ? "system" : principal.username();
    }

    public static String currentRole() {
        JwtUserPrincipal principal = currentPrincipal();
        return principal == null ? "system" : principal.role();
    }

    public static String currentDisplayName(SysUserRepository sysUserRepository) {
        JwtUserPrincipal principal = currentPrincipal();
        if (principal == null) {
            return "system";
        }
        return sysUserRepository.findByIdAndDeletedFalse(principal.userId())
                .map(SysUser::getName)
                .orElse(principal.username());
    }
}
