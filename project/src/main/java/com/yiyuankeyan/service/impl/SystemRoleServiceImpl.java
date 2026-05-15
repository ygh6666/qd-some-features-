package com.yiyuankeyan.service.impl;

import com.yiyuankeyan.domain.entity.SysMenu;
import com.yiyuankeyan.domain.entity.SysRole;
import com.yiyuankeyan.domain.entity.SysRoleMenu;
import com.yiyuankeyan.exception.BizException;
import com.yiyuankeyan.repository.SysMenuRepository;
import com.yiyuankeyan.repository.SysRoleMenuRepository;
import com.yiyuankeyan.repository.SysRoleRepository;
import com.yiyuankeyan.repository.SysUserRepository;
import com.yiyuankeyan.service.SystemLogService;
import com.yiyuankeyan.service.SystemRoleService;
import com.yiyuankeyan.utils.ServiceValueParser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SystemRoleServiceImpl implements SystemRoleService {

    private final SysRoleRepository sysRoleRepository;
    private final SysRoleMenuRepository sysRoleMenuRepository;
    private final SysMenuRepository sysMenuRepository;
    private final SysUserRepository sysUserRepository;
    private final SystemLogService systemLogService;

    @Override
    public List<Map<String, Object>> listRoles() {
        List<SysRole> roles = sysRoleRepository.findByDeletedFalseOrderBySortAscIdAsc();
        return roles.stream().map(this::toRoleMap).toList();
    }

    @Override
    public Map<String, Object> getRole(Long id) {
        SysRole role = sysRoleRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new BizException(404, "角色不存在"));
        return toRoleMap(role);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> createRole(Map<String, Object> payload, String ip) {
        String code = requiredText(payload.get("code"), "角色编码不能为空");
        String name = requiredText(payload.get("name"), "角色名称不能为空");
        sysRoleRepository.findByCodeAndDeletedFalse(code).ifPresent(item -> {
            throw new BizException(400, "角色编码已存在");
        });

        SysRole role = new SysRole();
        role.setCode(code);
        role.setName(name);
        role.setColor(defaultIfBlank(asString(payload.get("color")), "#409eff"));
        role.setSort(asInt(payload.get("sort"), 0));
        role.setStatus(asInt(payload.get("status"), 1));
        role.setRemark(asString(payload.get("remark")));
        role.setIsSystem(false);
        role.setDataScope(asInt(payload.get("dataScope"), 1));
        role.setDeptIds(joinDeptIds(payload.get("deptIds")));

        SysRole saved = sysRoleRepository.save(role);
        systemLogService.recordOper("system", "create", "新增角色", 1, String.valueOf(payload), "{\"id\":" + saved.getId() + "}", ip);
        return toRoleMap(saved);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> updateRole(Map<String, Object> payload, String ip) {
        Long id = asLong(payload.get("id"));
        if (id == null) {
            throw new BizException(400, "ID不能为空");
        }
        SysRole role = sysRoleRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new BizException(404, "角色不存在"));

        String oldCode = role.getCode();
        String newCode = oldCode;
        String payloadCode = asString(payload.get("code"));
        if (StringUtils.hasText(payloadCode) && !payloadCode.equals(role.getCode())) {
            final String candidateCode = payloadCode.trim();
            sysRoleRepository.findByCodeAndDeletedFalse(candidateCode).ifPresent(item -> {
                throw new BizException(400, "角色编码已存在");
            });
            newCode = candidateCode;
            role.setCode(newCode);
        }
        if (StringUtils.hasText(asString(payload.get("name")))) {
            role.setName(asString(payload.get("name")).trim());
        }
        if (payload.containsKey("color")) {
            role.setColor(defaultIfBlank(asString(payload.get("color")), "#409eff"));
        }
        if (payload.containsKey("sort")) {
            role.setSort(asInt(payload.get("sort"), 0));
        }
        if (payload.containsKey("status")) {
            role.setStatus(asInt(payload.get("status"), 1));
        }
        if (payload.containsKey("remark")) {
            role.setRemark(asString(payload.get("remark")));
        }
        if (payload.containsKey("dataScope")) {
            role.setDataScope(asInt(payload.get("dataScope"), 1));
        }
        if (payload.containsKey("deptIds")) {
            role.setDeptIds(joinDeptIds(payload.get("deptIds")));
        }

        SysRole saved = sysRoleRepository.save(role);

        if (!oldCode.equals(newCode)) {
            final String targetRoleCode = newCode;
            List<Long> menuIds = sysRoleMenuRepository.findMenuIdsByRoleCode(oldCode);
            sysRoleMenuRepository.deleteByRoleCode(oldCode);
            if (!menuIds.isEmpty()) {
                List<SysRoleMenu> relationList = menuIds.stream().map(menuId -> {
                    SysRoleMenu rm = new SysRoleMenu();
                    rm.setRoleCode(targetRoleCode);
                    rm.setMenuId(menuId);
                    return rm;
                }).toList();
                sysRoleMenuRepository.saveAll(relationList);
            }
            sysUserRepository.findByRoleAndDeletedFalseOrderByIdDesc(oldCode).forEach(user -> user.setRole(targetRoleCode));
        }
        systemLogService.recordOper("system", "update", "修改角色", 1, String.valueOf(payload), "{\"id\":" + saved.getId() + "}", ip);
        return toRoleMap(saved);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRole(Long id, String ip) {
        SysRole role = sysRoleRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new BizException(404, "角色不存在"));
        if (Boolean.TRUE.equals(role.getIsSystem())) {
            throw new BizException(400, "系统内置角色不可删除");
        }
        if (sysUserRepository.countByRoleAndDeletedFalse(role.getCode()) > 0) {
            throw new BizException(400, "角色下存在用户，无法删除");
        }
        role.setDeleted(true);
        sysRoleRepository.save(role);
        sysRoleMenuRepository.deleteByRoleCode(role.getCode());
        systemLogService.recordOper("system", "delete", "删除角色", 1, "{\"id\":" + id + "}", "{}", ip);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveRolePermission(Map<String, Object> payload, String ip) {
        Long id = asLong(payload.get("id"));
        if (id == null) {
            throw new BizException(400, "ID不能为空");
        }
        SysRole role = sysRoleRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new BizException(404, "角色不存在"));

        List<Long> menuIds = parseIdList(payload.get("menuIds"));
        List<Long> validMenuIds = menuIds.isEmpty() ? Collections.emptyList() : sysMenuRepository.findAllById(menuIds)
                .stream().map(SysMenu::getId).toList();

        sysRoleMenuRepository.deleteByRoleCode(role.getCode());
        if (!validMenuIds.isEmpty()) {
            List<SysRoleMenu> relationList = validMenuIds.stream().map(menuId -> {
                SysRoleMenu rm = new SysRoleMenu();
                rm.setRoleCode(role.getCode());
                rm.setMenuId(menuId);
                return rm;
            }).toList();
            sysRoleMenuRepository.saveAll(relationList);
        }

        if (payload.containsKey("dataScope")) {
            role.setDataScope(asInt(payload.get("dataScope"), 1));
        }
        if (payload.containsKey("deptIds")) {
            role.setDeptIds(joinDeptIds(payload.get("deptIds")));
        }
        sysRoleRepository.save(role);
        systemLogService.recordOper("system", "update", "保存角色权限", 1, String.valueOf(payload), "{}", ip);
    }

    @Override
    public List<Map<String, Object>> getMenuTree() {
        List<SysMenu> menus = sysMenuRepository.findByEnabledTrueOrderByParentIdAscSortOrderAscIdAsc();
        Map<Long, Map<String, Object>> map = new LinkedHashMap<>();
        List<Map<String, Object>> roots = new ArrayList<>();
        for (SysMenu menu : menus) {
            Map<String, Object> node = new LinkedHashMap<>();
            node.put("id", menu.getId());
            node.put("name", menu.getName());
            node.put("path", menu.getPath());
            node.put("icon", menu.getIcon());
            node.put("children", new ArrayList<Map<String, Object>>());
            map.put(menu.getId(), node);
        }
        for (SysMenu menu : menus) {
            Map<String, Object> node = map.get(menu.getId());
            Long parentId = menu.getParentId() == null ? 0L : menu.getParentId();
            if (parentId == 0L || !map.containsKey(parentId)) {
                roots.add(node);
            } else {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> children = (List<Map<String, Object>>) map.get(parentId).get("children");
                children.add(node);
            }
        }
        return roots;
    }

    @Override
    public String getRoleCodeById(Long roleId) {
        SysRole role = sysRoleRepository.findByIdAndDeletedFalse(roleId)
                .orElseThrow(() -> new BizException(404, "角色不存在"));
        return role.getCode();
    }

    private Map<String, Object> toRoleMap(SysRole role) {
        List<Long> menuIds = sysRoleMenuRepository.findMenuIdsByRoleCode(role.getCode());
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", role.getId());
        map.put("name", role.getName());
        map.put("code", role.getCode());
        map.put("color", role.getColor());
        map.put("sort", role.getSort());
        map.put("status", role.getStatus());
        map.put("remark", role.getRemark());
        map.put("isSystem", role.getIsSystem());
        map.put("dataScope", role.getDataScope());
        map.put("deptIds", splitDeptIds(role.getDeptIds()));
        map.put("menuIds", menuIds);
        map.put("userCount", sysUserRepository.countByRoleAndDeletedFalse(role.getCode()));
        return map;
    }

    private String joinDeptIds(Object value) {
        List<Long> ids = parseIdList(value);
        if (ids.isEmpty()) {
            return null;
        }
        return ids.stream().map(String::valueOf).collect(Collectors.joining(","));
    }

    private List<Long> splitDeptIds(String deptIds) {
        if (!StringUtils.hasText(deptIds)) {
            return new ArrayList<>();
        }
        return Arrays.stream(deptIds.split(","))
                .filter(StringUtils::hasText)
                .map(String::trim)
                .map(Long::valueOf)
                .toList();
    }

    private List<Long> parseIdList(Object value) {
        if (value == null) {
            return new ArrayList<>();
        }
        if (value instanceof List<?> list) {
            return list.stream()
                    .map(item -> {
                        try {
                            return Long.parseLong(String.valueOf(item));
                        } catch (NumberFormatException ex) {
                            return null;
                        }
                    })
                    .filter(Objects::nonNull)
                    .distinct()
                    .toList();
        }
        if (value instanceof String s && StringUtils.hasText(s)) {
            return Arrays.stream(s.split(","))
                    .filter(StringUtils::hasText)
                    .map(String::trim)
                    .map(Long::valueOf)
                    .toList();
        }
        return new ArrayList<>();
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

    private String defaultIfBlank(String value, String defaultValue) {
        return StringUtils.hasText(value) ? value.trim() : defaultValue;
    }
}
