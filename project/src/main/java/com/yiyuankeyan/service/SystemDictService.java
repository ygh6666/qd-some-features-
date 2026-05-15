package com.yiyuankeyan.service;

import java.util.List;
import java.util.Map;

public interface SystemDictService {

    List<Map<String, Object>> listDictTypes();

    Map<String, Object> getDictType(Long id);

    Map<String, Object> createDictType(Map<String, Object> payload, String ip);

    Map<String, Object> updateDictType(Map<String, Object> payload, String ip);

    void deleteDictType(Long id, String ip);

    List<Map<String, Object>> listDictData(Long dictTypeId);

    Map<String, Object> createDictData(Map<String, Object> payload, String ip);

    Map<String, Object> updateDictData(Map<String, Object> payload, String ip);

    void deleteDictData(Long id, String ip);
}
