package com.yiyuankeyan.security;

import com.yiyuankeyan.cache.RedisCacheService;
import com.yiyuankeyan.domain.entity.SysRole;
import com.yiyuankeyan.domain.entity.SysUser;
import com.yiyuankeyan.repository.SysRoleRepository;
import com.yiyuankeyan.repository.SysUserRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String TOKEN_PREFIX = "auth:token:";
    private static final String SESSION_PREFIX = "auth:session:";
    private static final Set<String> TOKEN_REFRESH_EXCLUDE_PATHS = Set.of("/auth/logout", "/auth/password");

    private final JwtTokenProvider jwtTokenProvider;
    private final RedisCacheService redisCacheService;
    private final SysRoleRepository sysRoleRepository;
    private final SysUserRepository sysUserRepository;

    @Value("${security.jwt.expire-seconds}")
    private long jwtExpireSeconds;

    @Value("${security.jwt.refresh-before-expire-seconds:1800}")
    private long refreshBeforeExpireSeconds;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (!StringUtils.hasText(authorization) || !authorization.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authorization.substring(7).trim();
        if (!StringUtils.hasText(token)) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            Claims claims = jwtTokenProvider.parseClaims(token);
            String tokenId = claims.get("tokenId", String.class);
            String username = claims.get("username", String.class);
            String role = claims.get("role", String.class);
            Long userId = resolveUserId(claims.get("uid"));

            if (!StringUtils.hasText(tokenId) || !StringUtils.hasText(username) || userId == null) {
                filterChain.doFilter(request, response);
                return;
            }

            String userIdFromCache = redisCacheService.get(TOKEN_PREFIX + tokenId);
            if (!StringUtils.hasText(userIdFromCache) || !String.valueOf(userId).equals(userIdFromCache)) {
                filterChain.doFilter(request, response);
                return;
            }

            SysUser user = sysUserRepository.findByIdAndDeletedFalse(userId).orElse(null);
            if (user == null || user.getStatus() == null || user.getStatus() != 1) {
                clearLoginState(tokenId);
                filterChain.doFilter(request, response);
                return;
            }

            SysRole currentRole = sysRoleRepository.findByCodeAndDeletedFalse(user.getRole()).orElse(null);
            if (currentRole == null || currentRole.getStatus() == null || currentRole.getStatus() != 1) {
                clearLoginState(tokenId);
                filterChain.doFilter(request, response);
                return;
            }

            username = user.getUsername();
            role = user.getRole();

            JwtUserPrincipal principal = new JwtUserPrincipal(userId, username, role);
            List<GrantedAuthority> authorities = new ArrayList<>();
            if (StringUtils.hasText(role)) {
                authorities.add(new SimpleGrantedAuthority("ROLE_" + role.toUpperCase(Locale.ROOT)));
            }

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(principal, null, authorities);
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authentication);
            refreshLoginStateIfNecessary(request, response, claims, user, tokenId, userId);
        } catch (JwtException | IllegalArgumentException e) {
            log.debug("Invalid JWT token: {}", e.getMessage());
            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }

    private Long resolveUserId(Object uidObject) {
        if (uidObject instanceof Integer i) {
            return i.longValue();
        }
        if (uidObject instanceof Long l) {
            return l;
        }
        if (uidObject instanceof String s && StringUtils.hasText(s)) {
            return Long.parseLong(s);
        }
        return null;
    }

    private void refreshLoginStateIfNecessary(HttpServletRequest request,
                                              HttpServletResponse response,
                                              Claims claims,
                                              SysUser user,
                                              String tokenId,
                                              Long userId) {
        if (shouldSkipTokenRefresh(request) || claims.getExpiration() == null) {
            return;
        }

        long remainingMs = claims.getExpiration().getTime() - System.currentTimeMillis();
        long refreshWindowMs = TimeUnit.SECONDS.toMillis(Math.max(refreshBeforeExpireSeconds, 1));
        if (remainingMs > refreshWindowMs) {
            return;
        }

        redisCacheService.set(TOKEN_PREFIX + tokenId, String.valueOf(userId), jwtExpireSeconds);

        String sessionCacheKey = SESSION_PREFIX + tokenId;
        String session = redisCacheService.get(sessionCacheKey);
        if (StringUtils.hasText(session)) {
            redisCacheService.set(sessionCacheKey, session, jwtExpireSeconds);
        }

        String renewedToken = jwtTokenProvider.generateToken(user, tokenId);
        response.setHeader(HttpHeaders.AUTHORIZATION, "Bearer " + renewedToken);
    }

    private void clearLoginState(String tokenId) {
        if (!StringUtils.hasText(tokenId)) {
            return;
        }
        redisCacheService.delete(TOKEN_PREFIX + tokenId);
        redisCacheService.delete(SESSION_PREFIX + tokenId);
    }

    private boolean shouldSkipTokenRefresh(HttpServletRequest request) {
        String servletPath = request.getServletPath();
        if (!StringUtils.hasText(servletPath)) {
            return false;
        }
        return TOKEN_REFRESH_EXCLUDE_PATHS.stream().anyMatch(servletPath::endsWith);
    }
}
