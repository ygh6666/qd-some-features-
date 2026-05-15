package com.yiyuankeyan.controller;

import com.yiyuankeyan.service.SystemDictService;
import com.yiyuankeyan.utils.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/system/dict")
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
public class SystemDictController {

    private final SystemDictService systemDictService;

    @GetMapping("/type/list")
    public ApiResponse<List<Map<String, Object>>> listType() {
        return ApiResponse.success(systemDictService.listDictTypes());
    }

    @GetMapping("/type/{id}")
    public ApiResponse<Map<String, Object>> getType(@PathVariable Long id) {
        return ApiResponse.success(systemDictService.getDictType(id));
    }

    @PostMapping("/type")
    public ApiResponse<Map<String, Object>> createType(@RequestBody Map<String, Object> payload, HttpServletRequest request) {
        return ApiResponse.success(systemDictService.createDictType(payload, request.getRemoteAddr()));
    }

    @PutMapping("/type")
    public ApiResponse<Map<String, Object>> updateType(@RequestBody Map<String, Object> payload, HttpServletRequest request) {
        return ApiResponse.success(systemDictService.updateDictType(payload, request.getRemoteAddr()));
    }

    @DeleteMapping("/type/{id}")
    public ApiResponse<Void> deleteType(@PathVariable Long id, HttpServletRequest request) {
        systemDictService.deleteDictType(id, request.getRemoteAddr());
        return ApiResponse.success();
    }

    @GetMapping("/data/list/{dictTypeId}")
    public ApiResponse<List<Map<String, Object>>> listData(@PathVariable Long dictTypeId) {
        return ApiResponse.success(systemDictService.listDictData(dictTypeId));
    }

    @PostMapping("/data")
    public ApiResponse<Map<String, Object>> createData(@RequestBody Map<String, Object> payload, HttpServletRequest request) {
        return ApiResponse.success(systemDictService.createDictData(payload, request.getRemoteAddr()));
    }

    @PutMapping("/data")
    public ApiResponse<Map<String, Object>> updateData(@RequestBody Map<String, Object> payload, HttpServletRequest request) {
        return ApiResponse.success(systemDictService.updateDictData(payload, request.getRemoteAddr()));
    }

    @DeleteMapping("/data/{id}")
    public ApiResponse<Void> deleteData(@PathVariable Long id, HttpServletRequest request) {
        systemDictService.deleteDictData(id, request.getRemoteAddr());
        return ApiResponse.success();
    }
}
