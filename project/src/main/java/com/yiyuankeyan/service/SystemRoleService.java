package com.yiyuankeyan.service;

import java.util.List;
import java.util.Map;

public interface SystemRoleService {

    List<Map<String, Object>> listRoles();

    Map<String, Object> getRole(Long id);

    Map<String, Object> createRole(Map<String, Object> payload, String ip);

    Map<String, Object> updateRole(Map<String, Object> payload, String ip);

    void deleteRole(Long id, String ip);

    void saveRolePermission(Map<String, Object> payload, String ip);

    List<Map<String, Object>> getMenuTree();

    String getRoleCodeById(Long roleId);
}
