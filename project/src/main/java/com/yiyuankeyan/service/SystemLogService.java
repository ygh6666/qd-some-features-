package com.yiyuankeyan.service;

import com.yiyuankeyan.domain.vo.PageResult;

import java.util.List;
import java.util.Map;

public interface SystemLogService {

    void recordOper(String module, String type, String description, Integer status, String params, String result, String ip);

    void recordLogin(String username, String name, String ip, String userAgent, Integer status, String message, String tokenId);

    PageResult<Map<String, Object>> listOperLogs(Map<String, String> queryParams);

    Map<String, Object> getOperLog(Long id);

    void clearOperLogs();

    PageResult<Map<String, Object>> listLoginLogs(Map<String, String> queryParams);

    void clearLoginLogs();

    List<Map<String, Object>> exportOperLogs(Map<String, String> queryParams);

    List<Map<String, Object>> exportLoginLogs(Map<String, String> queryParams);
}
