package com.yiyuankeyan.controller;

import com.yiyuankeyan.service.SystemMonitorService;
import com.yiyuankeyan.utils.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/system/monitor")
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
public class SystemMonitorController {

    private final SystemMonitorService systemMonitorService;

    @GetMapping("/server")
    public ApiResponse<Map<String, Object>> serverInfo() {
        return ApiResponse.success(systemMonitorService.getServerInfo());
    }

    @GetMapping("/jvm")
    public ApiResponse<Map<String, Object>> jvmInfo() {
        return ApiResponse.success(systemMonitorService.getJvmInfo());
    }

    @GetMapping("/cache")
    public ApiResponse<Map<String, Object>> cacheInfo() {
        return ApiResponse.success(systemMonitorService.getCacheInfo());
    }

    @GetMapping("/cache/keys")
    public ApiResponse<List<String>> cacheKeys(@RequestParam(required = false) String pattern) {
        return ApiResponse.success(systemMonitorService.getCacheKeys(pattern));
    }

    @DeleteMapping("/cache/key")
    public ApiResponse<Void> deleteCacheKey(@RequestParam String key) {
        systemMonitorService.deleteCacheKey(key);
        return ApiResponse.success();
    }

    @DeleteMapping("/cache/clean")
    public ApiResponse<Void> clearCache() {
        systemMonitorService.clearCache();
        return ApiResponse.success();
    }

    @GetMapping("/online/users")
    public ApiResponse<List<Map<String, Object>>> onlineUsers() {
        return ApiResponse.success(systemMonitorService.getOnlineUsers());
    }

    @DeleteMapping("/online/force-logout")
    public ApiResponse<Void> forceLogout(@RequestParam String tokenId) {
        systemMonitorService.forceLogout(tokenId);
        return ApiResponse.success();
    }

    @DeleteMapping("/online/force-logout-all")
    public ApiResponse<Void> forceLogoutAll() {
        systemMonitorService.forceLogoutAll();
        return ApiResponse.success();
    }
}
