package com.yiyuankeyan.service;

import java.util.List;
import java.util.Map;

public interface SystemMonitorService {

    Map<String, Object> getServerInfo();

    Map<String, Object> getJvmInfo();

    Map<String, Object> getCacheInfo();

    List<String> getCacheKeys(String pattern);

    void deleteCacheKey(String key);

    void clearCache();

    List<Map<String, Object>> getOnlineUsers();

    void forceLogout(String tokenId);

    void forceLogoutAll();
}
