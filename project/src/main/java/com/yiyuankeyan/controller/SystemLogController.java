package com.yiyuankeyan.controller;

import com.yiyuankeyan.domain.vo.PageResult;
import com.yiyuankeyan.service.SystemLogService;
import com.yiyuankeyan.utils.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/system/log")
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
public class SystemLogController {

    private final SystemLogService systemLogService;

    @GetMapping("/oper/list")
    public ApiResponse<PageResult<Map<String, Object>>> operList(@RequestParam Map<String, String> params) {
        return ApiResponse.success(systemLogService.listOperLogs(params));
    }

    @GetMapping("/oper/{id}")
    public ApiResponse<Map<String, Object>> getOper(@PathVariable Long id) {
        return ApiResponse.success(systemLogService.getOperLog(id));
    }

    @DeleteMapping("/oper/clean")
    public ApiResponse<Void> clearOper() {
        systemLogService.clearOperLogs();
        return ApiResponse.success();
    }

    @GetMapping("/login/list")
    public ApiResponse<PageResult<Map<String, Object>>> loginList(@RequestParam Map<String, String> params) {
        return ApiResponse.success(systemLogService.listLoginLogs(params));
    }

    @DeleteMapping("/login/clean")
    public ApiResponse<Void> clearLogin() {
        systemLogService.clearLoginLogs();
        return ApiResponse.success();
    }

    @GetMapping("/oper/export")
    public ApiResponse<List<Map<String, Object>>> exportOper(@RequestParam Map<String, String> params) {
        return ApiResponse.success(systemLogService.exportOperLogs(params));
    }

    @GetMapping("/login/export")
    public ApiResponse<List<Map<String, Object>>> exportLogin(@RequestParam Map<String, String> params) {
        return ApiResponse.success(systemLogService.exportLoginLogs(params));
    }
}
