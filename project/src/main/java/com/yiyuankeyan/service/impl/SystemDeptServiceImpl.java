package com.yiyuankeyan.service.impl;

import com.yiyuankeyan.domain.entity.SysDept;
import com.yiyuankeyan.exception.BizException;
import com.yiyuankeyan.repository.SysDeptRepository;
import com.yiyuankeyan.repository.SysUserRepository;
import com.yiyuankeyan.service.SystemDeptService;
import com.yiyuankeyan.service.SystemLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.*;

@Service
@RequiredArgsConstructor
public class SystemDeptServiceImpl implements SystemDeptService {

    private final SysDeptRepository sysDeptRepository;
    private final SysUserRepository sysUserRepository;
    private final SystemLogService systemLogService;

    @Override
    public List<Map<String, Object>> getDeptTree() {
        List<SysDept> all = sysDeptRepository.findByDeletedFalseOrderByParentIdAscSortAscIdAsc();
        Map<Long, Map<String, Object>> nodeMap = new LinkedHashMap<>();
        List<Map<String, Object>> roots = new ArrayList<>();
        for (SysDept dept : all) {
            Map<String, Object> node = toDeptMap(dept);
            node.put("children", new ArrayList<Map<String, Object>>());
            node.put("memberCount", sysUserRepository.countByDeptIdAndDeletedFalse(dept.getId()));
            nodeMap.put(dept.getId(), node);
        }
        for (SysDept dept : all) {
            Map<String, Object> node = nodeMap.get(dept.getId());
            Long parentId = dept.getParentId() == null ? 0L : dept.getParentId();
            if (parentId == 0L || !nodeMap.containsKey(parentId)) {
                roots.add(node);
            } else {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> children = (List<Map<String, Object>>) nodeMap.get(parentId).get("children");
                children.add(node);
            }
        }
        return roots;
    }

    @Override
    public Map<String, Object> getDept(Long id) {
        SysDept dept = sysDeptRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new BizException(404, "部门不存在"));
        return toDeptMap(dept);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> createDept(Map<String, Object> payload, String ip) {
        String code = asString(payload.get("code"));
        if (!StringUtils.hasText(code)) {
            throw new BizException(400, "机构编码不能为空");
        }
        sysDeptRepository.findByCodeAndDeletedFalse(code).ifPresent(item -> {
            throw new BizException(400, "机构编码已存在");
        });

        SysDept dept = new SysDept();
        fillDept(dept, payload, true);
        SysDept saved = sysDeptRepository.save(dept);
        systemLogService.recordOper("system", "create", "新增组织机构", 1, String.valueOf(payload), "{\"id\":" + saved.getId() + "}", ip);
        return toDeptMap(saved);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> updateDept(Map<String, Object> payload, String ip) {
        Long id = asLong(payload.get("id"));
        if (id == null) {
            throw new BizException(400, "ID不能为空");
        }
        SysDept dept = sysDeptRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new BizException(404, "部门不存在"));

        String code = asString(payload.get("code"));
        if (StringUtils.hasText(code) && !code.equals(dept.getCode())) {
            sysDeptRepository.findByCodeAndDeletedFalse(code).ifPresent(item -> {
                throw new BizException(400, "机构编码已存在");
            });
        }
        fillDept(dept, payload, false);
        SysDept saved = sysDeptRepository.save(dept);
        systemLogService.recordOper("system", "update", "修改组织机构", 1, String.valueOf(payload), "{\"id\":" + saved.getId() + "}", ip);
        return toDeptMap(saved);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDept(Long id, String ip) {
        SysDept dept = sysDeptRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new BizException(404, "部门不存在"));
        if (sysDeptRepository.countByParentIdAndDeletedFalse(id) > 0) {
            throw new BizException(400, "请先删除下级机构");
        }
        if (sysUserRepository.countByDeptIdAndDeletedFalse(id) > 0) {
            throw new BizException(400, "该机构下存在用户，无法删除");
        }
        dept.setDeleted(true);
        sysDeptRepository.save(dept);
        systemLogService.recordOper("system", "delete", "删除组织机构", 1, "{\"id\":" + id + "}", "{}", ip);
    }

    private void fillDept(SysDept dept, Map<String, Object> payload, boolean creating) {
        String name = asString(payload.get("name"));
        String code = asString(payload.get("code"));
        String type = asString(payload.get("type"));
        Long parentId = asLong(payload.get("parentId"));
        if (!StringUtils.hasText(name)) {
            throw new BizException(400, "机构名称不能为空");
        }
        if (!StringUtils.hasText(code)) {
            throw new BizException(400, "机构编码不能为空");
        }
        if (!StringUtils.hasText(type)) {
            throw new BizException(400, "机构类型不能为空");
        }
        dept.setName(name.trim());
        dept.setCode(code.trim());
        dept.setType(type.trim());
        dept.setParentId(parentId == null ? 0L : parentId);
        dept.setLeader(asString(payload.get("leader")));
        dept.setPhone(asString(payload.get("phone")));
        dept.setSort(asInt(payload.get("sort"), 0));
        dept.setStatus(asInt(payload.get("status"), 1));
        dept.setRemark(asString(payload.get("remark")));
        if (creating && dept.getDeleted() == null) {
            dept.setDeleted(false);
        }
    }

    private Map<String, Object> toDeptMap(SysDept dept) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", dept.getId());
        map.put("parentId", dept.getParentId());
        map.put("name", dept.getName());
        map.put("code", dept.getCode());
        map.put("type", dept.getType());
        map.put("leader", dept.getLeader());
        map.put("phone", dept.getPhone());
        map.put("sort", dept.getSort());
        map.put("status", dept.getStatus());
        map.put("remark", dept.getRemark());
        return map;
    }

    private String asString(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    private Long asLong(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return Long.parseLong(String.valueOf(value));
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private Integer asInt(Object value, int defaultVal) {
        if (value == null) {
            return defaultVal;
        }
        try {
            return Integer.parseInt(String.valueOf(value));
        } catch (NumberFormatException ex) {
            return defaultVal;
        }
    }
}
