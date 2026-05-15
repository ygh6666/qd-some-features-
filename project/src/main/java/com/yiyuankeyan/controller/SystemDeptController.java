package com.yiyuankeyan.controller;

import com.yiyuankeyan.service.SystemDeptService;
import com.yiyuankeyan.utils.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/system/dept")
public class SystemDeptController {

    private final SystemDeptService systemDeptService;

    @GetMapping("/tree")
    public ApiResponse<List<Map<String, Object>>> tree() {
        return ApiResponse.success(systemDeptService.getDeptTree());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ApiResponse<Map<String, Object>> get(@PathVariable Long id) {
        return ApiResponse.success(systemDeptService.getDept(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ApiResponse<Map<String, Object>> create(@RequestBody Map<String, Object> payload, HttpServletRequest request) {
        return ApiResponse.success(systemDeptService.createDept(payload, request.getRemoteAddr()));
    }

    @PutMapping
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ApiResponse<Map<String, Object>> update(@RequestBody Map<String, Object> payload, HttpServletRequest request) {
        return ApiResponse.success(systemDeptService.updateDept(payload, request.getRemoteAddr()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ApiResponse<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        systemDeptService.deleteDept(id, request.getRemoteAddr());
        return ApiResponse.success();
    }
}
