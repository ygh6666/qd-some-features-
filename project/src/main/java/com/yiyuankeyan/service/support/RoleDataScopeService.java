package com.yiyuankeyan.service.support;

import com.yiyuankeyan.domain.entity.SysDept;
import com.yiyuankeyan.domain.entity.SysRole;
import com.yiyuankeyan.domain.entity.SysUser;
import com.yiyuankeyan.repository.SysDeptRepository;
import com.yiyuankeyan.repository.SysRoleRepository;
import com.yiyuankeyan.repository.SysUserRepository;
import com.yiyuankeyan.utils.CurrentUserUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Resolve role-based data scope and check whether current user can access target department data.
 */
@Service
@RequiredArgsConstructor
public class RoleDataScopeService {

    private static final String REQUEST_CACHE_KEY = RoleDataScopeService.class.getName() + ".context";

    private static final int SCOPE_ALL = 1;
    private static final int SCOPE_CURRENT_DEPT = 2;
    private static final int SCOPE_CURRENT_AND_CHILD = 3;
    private static final int SCOPE_SELF = 4;
    private static final int SCOPE_CUSTOM = 5;

    private final SysRoleRepository sysRoleRepository;
    private final SysDeptRepository sysDeptRepository;
    private final SysUserRepository sysUserRepository;

    public boolean canAccessDepartment(String targetDepartment, boolean owner) {
        return currentContext().canAccessDepartment(targetDepartment, owner);
    }

    private DataScopeContext currentContext() {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return resolveContext();
        }
        Object cached = attributes.getAttribute(REQUEST_CACHE_KEY, RequestAttributes.SCOPE_REQUEST);
        if (cached instanceof DataScopeContext context) {
            return context;
        }
        DataScopeContext resolved = resolveContext();
        attributes.setAttribute(REQUEST_CACHE_KEY, resolved, RequestAttributes.SCOPE_REQUEST);
        return resolved;
    }

    private DataScopeContext resolveContext() {
        String roleCode = trimToNull(CurrentUserUtils.currentRole());
        String username = trimToNull(CurrentUserUtils.currentUsername());

        if (!StringUtils.hasText(roleCode) || "system".equals(roleCode)) {
            return DataScopeContext.all();
        }

        SysRole role = sysRoleRepository.findByCodeAndDeletedFalse(roleCode).orElse(null);
        if (role == null) {
            return DataScopeContext.all();
        }

        int scope = normalizeScope(role.getDataScope());
        if (scope == SCOPE_ALL) {
            return DataScopeContext.all();
        }

        Optional<SysUser> currentUser = resolveCurrentUser(username);
        String currentDepartment = currentUser.map(SysUser::getDepartment)
                .map(this::trimToNull)
                .orElse(null);

        if (scope == SCOPE_SELF) {
            return new DataScopeContext(SCOPE_SELF, Collections.emptySet(), currentDepartment);
        }

        Set<String> allowedDepartments = switch (scope) {
            case SCOPE_CURRENT_DEPT -> resolveCurrentDepartmentScope(currentUser, currentDepartment);
            case SCOPE_CURRENT_AND_CHILD -> resolveCurrentWithChildrenScope(currentUser, currentDepartment);
            case SCOPE_CUSTOM -> resolveCustomScope(role.getDeptIds());
            default -> Collections.emptySet();
        };
        return new DataScopeContext(scope, allowedDepartments, currentDepartment);
    }

    private Optional<SysUser> resolveCurrentUser(String username) {
        if (!StringUtils.hasText(username)) {
            return Optional.empty();
        }
        return sysUserRepository.findByUsernameAndDeletedFalse(username);
    }

    private Set<String> resolveCurrentDepartmentScope(Optional<SysUser> currentUser, String currentDepartment) {
        if (StringUtils.hasText(currentDepartment)) {
            return Set.of(currentDepartment);
        }
        if (currentUser.isPresent() && currentUser.get().getDeptId() != null) {
            return resolveDepartmentNamesByIds(Set.of(currentUser.get().getDeptId()), false);
        }
        return Collections.emptySet();
    }

    private Set<String> resolveCurrentWithChildrenScope(Optional<SysUser> currentUser, String currentDepartment) {
        if (currentUser.isPresent() && currentUser.get().getDeptId() != null) {
            return resolveDepartmentNamesByIds(Set.of(currentUser.get().getDeptId()), true);
        }
        if (StringUtils.hasText(currentDepartment)) {
            Long deptId = sysDeptRepository.findFirstByNameAndDeletedFalse(currentDepartment)
                    .map(SysDept::getId)
                    .orElse(null);
            if (deptId != null) {
                return resolveDepartmentNamesByIds(Set.of(deptId), true);
            }
            return Set.of(currentDepartment);
        }
        return Collections.emptySet();
    }

    private Set<String> resolveCustomScope(String deptIdsText) {
        Set<Long> deptIds = parseDeptIds(deptIdsText);
        if (deptIds.isEmpty()) {
            return Collections.emptySet();
        }
        return resolveDepartmentNamesByIds(deptIds, true);
    }

    private Set<Long> parseDeptIds(String text) {
        if (!StringUtils.hasText(text)) {
            return Collections.emptySet();
        }
        Set<Long> ids = new LinkedHashSet<>();
        Arrays.stream(text.split(","))
                .map(String::trim)
                .filter(StringUtils::hasText)
                .forEach(item -> {
                    try {
                        ids.add(Long.parseLong(item));
                    } catch (NumberFormatException ignored) {
                        // ignore invalid ID
                    }
                });
        return ids;
    }

    private Set<String> resolveDepartmentNamesByIds(Set<Long> rootIds, boolean includeChildren) {
        if (rootIds == null || rootIds.isEmpty()) {
            return Collections.emptySet();
        }
        List<SysDept> allDepts = sysDeptRepository.findByDeletedFalseOrderByParentIdAscSortAscIdAsc();
        if (allDepts.isEmpty()) {
            return Collections.emptySet();
        }

        Map<Long, SysDept> deptById = new HashMap<>();
        Map<Long, List<Long>> childrenByParent = new HashMap<>();
        for (SysDept dept : allDepts) {
            deptById.put(dept.getId(), dept);
            Long parentId = dept.getParentId() == null ? 0L : dept.getParentId();
            childrenByParent.computeIfAbsent(parentId, key -> new ArrayList<>()).add(dept.getId());
        }

        Set<Long> deptIds = new LinkedHashSet<>();
        for (Long rootId : rootIds) {
            if (rootId == null || !deptById.containsKey(rootId)) {
                continue;
            }
            deptIds.add(rootId);
            if (!includeChildren) {
                continue;
            }
            ArrayDeque<Long> queue = new ArrayDeque<>();
            queue.offer(rootId);
            while (!queue.isEmpty()) {
                Long current = queue.poll();
                List<Long> children = childrenByParent.getOrDefault(current, Collections.emptyList());
                for (Long childId : children) {
                    if (deptIds.add(childId)) {
                        queue.offer(childId);
                    }
                }
            }
        }

        Set<String> names = new LinkedHashSet<>();
        for (Long deptId : deptIds) {
            SysDept dept = deptById.get(deptId);
            if (dept == null) {
                continue;
            }
            String name = trimToNull(dept.getName());
            if (StringUtils.hasText(name)) {
                names.add(name);
            }
        }
        return names;
    }

    private int normalizeScope(Integer scope) {
        if (scope == null) {
            return SCOPE_ALL;
        }
        return switch (scope) {
            case SCOPE_ALL, SCOPE_CURRENT_DEPT, SCOPE_CURRENT_AND_CHILD, SCOPE_SELF, SCOPE_CUSTOM -> scope;
            default -> SCOPE_ALL;
        };
    }

    private String trimToNull(String text) {
        if (!StringUtils.hasText(text)) {
            return null;
        }
        return text.trim();
    }

    private static final class DataScopeContext {

        private final int scope;
        private final Set<String> allowedDepartments;
        private final String currentDepartment;

        private DataScopeContext(int scope, Set<String> allowedDepartments, String currentDepartment) {
            this.scope = scope;
            this.allowedDepartments = allowedDepartments == null ? Collections.emptySet() : allowedDepartments;
            this.currentDepartment = currentDepartment;
        }

        private static DataScopeContext all() {
            return new DataScopeContext(SCOPE_ALL, Collections.emptySet(), null);
        }

        private boolean canAccessDepartment(String targetDepartment, boolean owner) {
            if (scope == SCOPE_ALL) {
                return true;
            }
            if (scope == SCOPE_SELF) {
                return owner;
            }
            String department = normalizeDepartment(targetDepartment);
            if (!StringUtils.hasText(department)) {
                return false;
            }
            return allowedDepartments.contains(department);
        }

        @SuppressWarnings("unused")
        private String currentDepartment() {
            return currentDepartment;
        }

        private String normalizeDepartment(String value) {
            if (!StringUtils.hasText(value)) {
                return null;
            }
            return value.trim();
        }
    }
}

