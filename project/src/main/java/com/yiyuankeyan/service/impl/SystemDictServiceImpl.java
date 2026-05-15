package com.yiyuankeyan.service.impl;

import com.yiyuankeyan.domain.entity.SysDictData;
import com.yiyuankeyan.domain.entity.SysDictType;
import com.yiyuankeyan.exception.BizException;
import com.yiyuankeyan.repository.SysDictDataRepository;
import com.yiyuankeyan.repository.SysDictTypeRepository;
import com.yiyuankeyan.service.SystemDictService;
import com.yiyuankeyan.service.SystemLogService;
import com.yiyuankeyan.utils.ServiceValueParser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class SystemDictServiceImpl implements SystemDictService {

    private final SysDictTypeRepository sysDictTypeRepository;
    private final SysDictDataRepository sysDictDataRepository;
    private final SystemLogService systemLogService;

    @Override
    public List<Map<String, Object>> listDictTypes() {
        return sysDictTypeRepository.findByDeletedFalseOrderByIdDesc().stream().map(this::toDictTypeMap).toList();
    }

    @Override
    public Map<String, Object> getDictType(Long id) {
        SysDictType type = sysDictTypeRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new BizException(404, "字典类型不存在"));
        return toDictTypeMap(type);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> createDictType(Map<String, Object> payload, String ip) {
        String name = requiredText(payload.get("name"), "类型名称不能为空");
        String code = requiredText(payload.get("code"), "类型编码不能为空");
        sysDictTypeRepository.findByCodeAndDeletedFalse(code).ifPresent(item -> {
            throw new BizException(400, "类型编码已存在");
        });

        SysDictType type = new SysDictType();
        type.setName(name);
        type.setCode(code);
        type.setStatus(asInt(payload.get("status"), 1));
        type.setRemark(asString(payload.get("remark")));
        SysDictType saved = sysDictTypeRepository.save(type);
        systemLogService.recordOper("system", "create", "新增字典类型", 1, String.valueOf(payload), "{\"id\":" + saved.getId() + "}", ip);
        return toDictTypeMap(saved);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> updateDictType(Map<String, Object> payload, String ip) {
        Long id = asLong(payload.get("id"));
        if (id == null) {
            throw new BizException(400, "ID不能为空");
        }
        SysDictType type = sysDictTypeRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new BizException(404, "字典类型不存在"));

        String code = asString(payload.get("code"));
        if (StringUtils.hasText(code) && !code.equals(type.getCode())) {
            sysDictTypeRepository.findByCodeAndDeletedFalse(code).ifPresent(item -> {
                throw new BizException(400, "类型编码已存在");
            });
            type.setCode(code.trim());
        }
        if (StringUtils.hasText(asString(payload.get("name")))) {
            type.setName(asString(payload.get("name")).trim());
        }
        if (payload.containsKey("status")) {
            type.setStatus(asInt(payload.get("status"), 1));
        }
        if (payload.containsKey("remark")) {
            type.setRemark(asString(payload.get("remark")));
        }
        SysDictType saved = sysDictTypeRepository.save(type);
        systemLogService.recordOper("system", "update", "修改字典类型", 1, String.valueOf(payload), "{\"id\":" + saved.getId() + "}", ip);
        return toDictTypeMap(saved);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDictType(Long id, String ip) {
        SysDictType type = sysDictTypeRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new BizException(404, "字典类型不存在"));
        if (sysDictDataRepository.countByDictTypeIdAndDeletedFalse(id) > 0) {
            throw new BizException(400, "请先删除该类型下的字典数据");
        }
        type.setDeleted(true);
        sysDictTypeRepository.save(type);
        systemLogService.recordOper("system", "delete", "删除字典类型", 1, "{\"id\":" + id + "}", "{}", ip);
    }

    @Override
    public List<Map<String, Object>> listDictData(Long dictTypeId) {
        return sysDictDataRepository.findByDictTypeIdAndDeletedFalseOrderBySortAscIdAsc(dictTypeId)
                .stream()
                .map(this::toDictDataMap)
                .toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> createDictData(Map<String, Object> payload, String ip) {
        Long dictTypeId = asLong(payload.get("dictTypeId"));
        if (dictTypeId == null) {
            throw new BizException(400, "字典类型ID不能为空");
        }
        sysDictTypeRepository.findByIdAndDeletedFalse(dictTypeId)
                .orElseThrow(() -> new BizException(404, "字典类型不存在"));

        SysDictData data = new SysDictData();
        data.setDictTypeId(dictTypeId);
        data.setLabel(requiredText(payload.get("label"), "字典标签不能为空"));
        data.setValue(requiredText(payload.get("value"), "字典键值不能为空"));
        data.setSort(asInt(payload.get("sort"), 0));
        data.setStatus(asInt(payload.get("status"), 1));
        data.setRemark(asString(payload.get("remark")));

        SysDictData saved = sysDictDataRepository.save(data);
        systemLogService.recordOper("system", "create", "新增字典数据", 1, String.valueOf(payload), "{\"id\":" + saved.getId() + "}", ip);
        return toDictDataMap(saved);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> updateDictData(Map<String, Object> payload, String ip) {
        Long id = asLong(payload.get("id"));
        if (id == null) {
            throw new BizException(400, "ID不能为空");
        }
        SysDictData data = sysDictDataRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new BizException(404, "字典数据不存在"));

        if (payload.containsKey("dictTypeId")) {
            Long dictTypeId = asLong(payload.get("dictTypeId"));
            if (dictTypeId != null) {
                sysDictTypeRepository.findByIdAndDeletedFalse(dictTypeId)
                        .orElseThrow(() -> new BizException(404, "字典类型不存在"));
                data.setDictTypeId(dictTypeId);
            }
        }
        if (StringUtils.hasText(asString(payload.get("label")))) {
            data.setLabel(asString(payload.get("label")).trim());
        }
        if (StringUtils.hasText(asString(payload.get("value")))) {
            data.setValue(asString(payload.get("value")).trim());
        }
        if (payload.containsKey("sort")) {
            data.setSort(asInt(payload.get("sort"), 0));
        }
        if (payload.containsKey("status")) {
            data.setStatus(asInt(payload.get("status"), 1));
        }
        if (payload.containsKey("remark")) {
            data.setRemark(asString(payload.get("remark")));
        }

        SysDictData saved = sysDictDataRepository.save(data);
        systemLogService.recordOper("system", "update", "修改字典数据", 1, String.valueOf(payload), "{\"id\":" + saved.getId() + "}", ip);
        return toDictDataMap(saved);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDictData(Long id, String ip) {
        SysDictData data = sysDictDataRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new BizException(404, "字典数据不存在"));
        data.setDeleted(true);
        sysDictDataRepository.save(data);
        systemLogService.recordOper("system", "delete", "删除字典数据", 1, "{\"id\":" + id + "}", "{}", ip);
    }

    private Map<String, Object> toDictTypeMap(SysDictType type) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", type.getId());
        map.put("name", type.getName());
        map.put("code", type.getCode());
        map.put("status", type.getStatus());
        map.put("remark", type.getRemark());
        return map;
    }

    private Map<String, Object> toDictDataMap(SysDictData data) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", data.getId());
        map.put("dictTypeId", data.getDictTypeId());
        map.put("label", data.getLabel());
        map.put("value", data.getValue());
        map.put("sort", data.getSort());
        map.put("status", data.getStatus());
        map.put("remark", data.getRemark());
        return map;
    }

    private String requiredText(Object value, String message) {
        String text = asString(value);
        if (!StringUtils.hasText(text)) {
            throw new BizException(400, message);
        }
        return text.trim();
    }

    private String asString(Object value) {
        return ServiceValueParser.asString(value);
    }

    private Long asLong(Object value) {
        return ServiceValueParser.asLong(value);
    }

    private Integer asInt(Object value, int defaultVal) {
        return ServiceValueParser.asInt(value, defaultVal);
    }
}
