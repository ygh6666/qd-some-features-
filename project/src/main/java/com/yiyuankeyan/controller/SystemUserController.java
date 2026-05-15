package com.yiyuankeyan.controller;

import com.yiyuankeyan.domain.vo.PageResult;
import com.yiyuankeyan.service.SystemUserService;
import com.yiyuankeyan.utils.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/system/user")
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
public class SystemUserController {

    private final SystemUserService systemUserService;

    @GetMapping("/list")
    public ApiResponse<PageResult<Map<String, Object>>> list(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.success(systemUserService.listUsers(queryParams));
    }

    @GetMapping("/{id}")
    public ApiResponse<Map<String, Object>> get(@PathVariable Long id) {
        return ApiResponse.success(systemUserService.getUser(id));
    }

    @PostMapping
    public ApiResponse<Map<String, Object>> create(@RequestBody Map<String, Object> payload, HttpServletRequest request) {
        return ApiResponse.success(systemUserService.createUser(payload, request.getRemoteAddr()));
    }

    @PutMapping
    public ApiResponse<Map<String, Object>> update(@RequestBody Map<String, Object> payload, HttpServletRequest request) {
        return ApiResponse.success(systemUserService.updateUser(payload, request.getRemoteAddr()));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        systemUserService.deleteUser(id, request.getRemoteAddr());
        return ApiResponse.success();
    }

    @PutMapping("/{id}/resetPwd")
    public ApiResponse<Void> resetPwd(@PathVariable Long id, HttpServletRequest request) {
        systemUserService.resetUserPwd(id, request.getRemoteAddr());
        return ApiResponse.success();
    }

    @PutMapping("/{id}/status/{status}")
    public ApiResponse<Void> updateStatus(@PathVariable Long id, @PathVariable Integer status, HttpServletRequest request) {
        systemUserService.updateUserStatus(id, status, request.getRemoteAddr());
        return ApiResponse.success();
    }

    @GetMapping("/export")
    public ApiResponse<List<Map<String, Object>>> exportUsers(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.success(systemUserService.exportUsers(queryParams));
    }

    @PostMapping("/import")
    public ApiResponse<Map<String, Object>> importUsers(@RequestBody List<Map<String, Object>> userList, HttpServletRequest request) {
        return ApiResponse.success(systemUserService.importUsers(userList, request.getRemoteAddr()));
    }
}
