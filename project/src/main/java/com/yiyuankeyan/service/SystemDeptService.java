package com.yiyuankeyan.service;

import java.util.List;
import java.util.Map;

public interface SystemDeptService {

    List<Map<String, Object>> getDeptTree();

    Map<String, Object> getDept(Long id);

    Map<String, Object> createDept(Map<String, Object> payload, String ip);

    Map<String, Object> updateDept(Map<String, Object> payload, String ip);

    void deleteDept(Long id, String ip);
}
