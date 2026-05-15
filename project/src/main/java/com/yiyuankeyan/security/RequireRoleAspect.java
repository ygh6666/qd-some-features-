package com.yiyuankeyan.security;

import com.yiyuankeyan.utils.CurrentUserUtils;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.core.annotation.Order;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Set;

@Slf4j
@Aspect
@Component
@Order(1)
public class RequireRoleAspect {

    @Before("@within(requireRole) || @annotation(requireRole)")
    public void checkRole(JoinPoint joinPoint, RequireRole requireRole) {
        String[] allowedRoles = requireRole.value();
        if (allowedRoles.length == 0) {
            return;
        }
        String currentRole = CurrentUserUtils.currentRole();
        if (!StringUtils.hasText(currentRole)) {
            throw new AccessDeniedException("未分配角色，访问被拒绝");
        }
        String normalizedRole = currentRole.trim().toLowerCase();
        if (RoleConstants.ADMIN.equals(normalizedRole)) {
            return;
        }
        Set<String> allowedSet = Set.of(allowedRoles);
        if (!allowedSet.contains(normalizedRole)) {
            String methodName = joinPoint.getSignature().toShortString();
            log.warn("Access denied for role={} to method={}. Allowed: {}", normalizedRole, methodName, allowedSet);
            throw new AccessDeniedException("当前角色无权限执行此操作");
        }
    }
}
