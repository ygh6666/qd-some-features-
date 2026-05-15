package com.yiyuankeyan.service;

import com.yiyuankeyan.domain.vo.PageResult;

import java.util.List;
import java.util.Map;

public interface SystemUserService {

    PageResult<Map<String, Object>> listUsers(Map<String, String> queryParams);

    Map<String, Object> getUser(Long id);

    Map<String, Object> createUser(Map<String, Object> payload, String ip);

    Map<String, Object> updateUser(Map<String, Object> payload, String ip);

    void deleteUser(Long id, String ip);

    void resetUserPwd(Long id, String ip);

    void updateUserStatus(Long id, Integer status, String ip);

    List<Map<String, Object>> listUsersByRoleCode(String roleCode);

    Map<String, Object> assignUserRole(Long userId, String roleCode, String ip);

    void removeUserFromRole(Long userId, String roleCode, String ip);

    List<Map<String, Object>> exportUsers(Map<String, String> queryParams);

    Map<String, Object> importUsers(List<Map<String, Object>> userList, String ip);
}
