package com.yiyuankeyan.controller;

import com.yiyuankeyan.service.SystemRoleService;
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
@RequestMapping("/system/role")
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
public class SystemRoleController {

    private final SystemRoleService systemRoleService;
    private final SystemUserService systemUserService;

    @GetMapping("/list")
    public ApiResponse<List<Map<String, Object>>> list() {
        return ApiResponse.success(systemRoleService.listRoles());
    }

    @GetMapping("/{id}")
    public ApiResponse<Map<String, Object>> get(@PathVariable Long id) {
        return ApiResponse.success(systemRoleService.getRole(id));
    }

    @PostMapping
    public ApiResponse<Map<String, Object>> create(@RequestBody Map<String, Object> payload, HttpServletRequest request) {
        return ApiResponse.success(systemRoleService.createRole(payload, request.getRemoteAddr()));
    }

    @PutMapping
    public ApiResponse<Map<String, Object>> update(@RequestBody Map<String, Object> payload, HttpServletRequest request) {
        return ApiResponse.success(systemRoleService.updateRole(payload, request.getRemoteAddr()));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        systemRoleService.deleteRole(id, request.getRemoteAddr());
        return ApiResponse.success();
    }

    @PutMapping("/permission")
    public ApiResponse<Void> savePermission(@RequestBody Map<String, Object> payload, HttpServletRequest request) {
        systemRoleService.saveRolePermission(payload, request.getRemoteAddr());
        return ApiResponse.success();
    }

    @GetMapping("/menuTree")
    public ApiResponse<List<Map<String, Object>>> menuTree() {
        return ApiResponse.success(systemRoleService.getMenuTree());
    }

    @GetMapping("/{roleId}/users")
    public ApiResponse<List<Map<String, Object>>> roleUsers(@PathVariable Long roleId) {
        String roleCode = systemRoleService.getRoleCodeById(roleId);
        return ApiResponse.success(systemUserService.listUsersByRoleCode(roleCode));
    }

    @PostMapping("/{roleId}/users")
    public ApiResponse<Map<String, Object>> addRoleUser(@PathVariable Long roleId,
                                                        @RequestBody Map<String, Object> payload,
                                                        HttpServletRequest request) {
        String roleCode = systemRoleService.getRoleCodeById(roleId);
        Object userIdValue = payload == null ? null : payload.get("userId");
        Long userId;
        try {
            userId = userIdValue == null ? null : Long.parseLong(String.valueOf(userIdValue));
        } catch (NumberFormatException ex) {
            userId = null;
        }
        return ApiResponse.success(systemUserService.assignUserRole(userId, roleCode, request.getRemoteAddr()));
    }

    @DeleteMapping("/{roleId}/users/{userId}")
    public ApiResponse<Void> removeRoleUser(@PathVariable Long roleId, @PathVariable Long userId, HttpServletRequest request) {
        String roleCode = systemRoleService.getRoleCodeById(roleId);
        systemUserService.removeUserFromRole(userId, roleCode, request.getRemoteAddr());
        return ApiResponse.success();
    }
}
