package com.yiyuankeyan.service.impl;

import com.yiyuankeyan.domain.entity.SysDept;
import com.yiyuankeyan.domain.entity.SysRole;
import com.yiyuankeyan.domain.entity.SysUser;
import com.yiyuankeyan.domain.vo.PageResult;
import com.yiyuankeyan.exception.BizException;
import com.yiyuankeyan.repository.SysDeptRepository;
import com.yiyuankeyan.repository.SysRoleRepository;
import com.yiyuankeyan.repository.SysUserRepository;
import com.yiyuankeyan.service.SystemLogService;
import com.yiyuankeyan.service.SystemUserService;
import com.yiyuankeyan.utils.ServiceValueParser;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class SystemUserServiceImpl implements SystemUserService {

    private static final String DEFAULT_PASSWORD = "123456";
    private static final String DEFAULT_ROLE_CODE = "researcher";
    private static final String ROLE_ADMIN = "admin";
    private static final String ROLE_DEPARTMENT_HEAD = "department_head";
    private static final String ROLE_RESEARCHER = "researcher";
    private static final String ROLE_ETHICS_COMMITTEE = "ethics_committee";
    private static final String ROLE_FINANCE_STAFF = "finance_staff";
    private static final String DEPT_SYSTEM_ADMIN = "\u7cfb\u7edf\u7ba1\u7406\u5458";
    private static final String DEPT_TYPE_DEPARTMENT = "department";
    private static final String DEPT_CODE_ETHICS = "ETHICS_COMMITTEE";
    private static final String DEPT_NAME_ETHICS = "\u4f26\u7406\u59d4\u5458\u4f1a";
    private static final String DEPT_CODE_FINANCE = "FINANCE_OFFICE";
    private static final String DEPT_NAME_FINANCE = "\u8d22\u52a1\u90e8";

    private final SysDeptRepository sysDeptRepository;
    private final SysUserRepository sysUserRepository;
    private final SysRoleRepository sysRoleRepository;
    private final PasswordEncoder passwordEncoder;
    private final SystemLogService systemLogService;

    @Override
    public PageResult<Map<String, Object>> listUsers(Map<String, String> queryParams) {
        Pageable pageable = buildPageable(queryParams);
        Specification<SysUser> specification = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.isFalse(root.get("deleted")));

            String username = queryParams.get("username");
            String name = queryParams.get("name");
            String department = queryParams.get("department");
            String role = queryParams.get("role");
            String status = queryParams.get("status");

            if (StringUtils.hasText(username)) {
                predicates.add(cb.like(root.get("username"), "%" + username.trim() + "%"));
            }
            if (StringUtils.hasText(name)) {
                predicates.add(cb.like(root.get("name"), "%" + name.trim() + "%"));
            }
            if (StringUtils.hasText(department)) {
                predicates.add(cb.equal(root.get("department"), department.trim()));
            }
            if (StringUtils.hasText(role)) {
                predicates.add(cb.equal(root.get("role"), role.trim()));
            }
            if (StringUtils.hasText(status)) {
                Integer statusValue = parseInteger(status);
                if (statusValue != null) {
                    predicates.add(cb.equal(root.get("status"), statusValue));
                }
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<SysUser> page = sysUserRepository.findAll(specification, pageable);
        List<Map<String, Object>> list = page.getContent().stream().map(this::toUserMap).toList();
        return new PageResult<>(list, page.getTotalElements());
    }

    @Override
    public Map<String, Object> getUser(Long id) {
        SysUser user = sysUserRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new BizException(404, "user not found"));
        return toUserMap(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> createUser(Map<String, Object> payload, String ip) {
        String username = requiredText(payload.get("username"), "username is required");
        String password = requiredText(payload.get("password"), "password is required");
        String roleCode = requiredText(payload.get("role"), "role is required");
        validateRoleCode(roleCode);

        DeptSelection deptSelection = validateAndResolveDepartment(
                roleCode,
                asString(payload.get("department")),
                asLong(payload.get("deptId"))
        );

        sysUserRepository.findByUsernameAndDeletedFalse(username).ifPresent(user -> {
            throw new BizException(400, "username already exists");
        });

        SysUser user = new SysUser();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setName(requiredText(payload.get("name"), "name is required"));
        user.setDepartment(deptSelection.department());
        user.setDeptId(deptSelection.deptId());
        user.setRole(roleCode);
        user.setPhone(asString(payload.get("phone")));
        user.setEmail(asString(payload.get("email")));
        user.setStatus(asInt(payload.get("status"), 1));
        user.setRemark(asString(payload.get("remark")));
        user.setEthicsSubRole(resolveEthicsSubRole(roleCode, payload.get("ethicsSubRole")));

        SysUser saved = sysUserRepository.save(user);
        systemLogService.recordOper("system", "create", "新增用户", 1,
                String.valueOf(payload), "{\"id\":" + saved.getId() + "}", ip);
        return toUserMap(saved);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> updateUser(Map<String, Object> payload, String ip) {
        Long id = asLong(payload.get("id"));
        if (id == null) {
            throw new BizException(400, "id is required");
        }

        SysUser user = sysUserRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new BizException(404, "user not found"));

        if (StringUtils.hasText(asString(payload.get("name")))) {
            user.setName(asString(payload.get("name")).trim());
        }

        String roleCode = asString(payload.get("role"));
        String nextRoleCode = StringUtils.hasText(roleCode) ? roleCode.trim() : user.getRole();
        if (StringUtils.hasText(roleCode)) {
            validateRoleCode(nextRoleCode);
        }

        boolean checkRoleDept = payload.containsKey("department") || payload.containsKey("deptId") || StringUtils.hasText(roleCode);
        if (checkRoleDept) {
            String nextDepartment = payload.containsKey("department") ? asString(payload.get("department")) : user.getDepartment();
            Long nextDeptId = payload.containsKey("deptId") ? asLong(payload.get("deptId")) : user.getDeptId();
            DeptSelection deptSelection = validateAndResolveDepartment(nextRoleCode, nextDepartment, nextDeptId);
            user.setDepartment(deptSelection.department());
            user.setDeptId(deptSelection.deptId());
        }

        if (StringUtils.hasText(roleCode)) {
            user.setRole(nextRoleCode);
            user.setEthicsSubRole(resolveEthicsSubRole(nextRoleCode, payload.get("ethicsSubRole")));
        }
        if (payload.containsKey("phone")) {
            user.setPhone(asString(payload.get("phone")));
        }
        if (payload.containsKey("email")) {
            user.setEmail(asString(payload.get("email")));
        }
        if (payload.containsKey("status")) {
            user.setStatus(asInt(payload.get("status"), 1));
        }
        if (payload.containsKey("remark")) {
            user.setRemark(asString(payload.get("remark")));
        }

        SysUser saved = sysUserRepository.save(user);
        systemLogService.recordOper("system", "update", "修改用户", 1,
                String.valueOf(payload), "{\"id\":" + saved.getId() + "}", ip);
        return toUserMap(saved);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUser(Long id, String ip) {
        SysUser user = sysUserRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new BizException(404, "user not found"));
        if (ROLE_ADMIN.equals(user.getUsername())) {
            throw new BizException(400, "cannot delete built-in admin user");
        }
        sysUserRepository.delete(user);
        systemLogService.recordOper("system", "delete", "删除用户", 1,
                "{\"id\":" + id + "}", "{}", ip);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resetUserPwd(Long id, String ip) {
        SysUser user = sysUserRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new BizException(404, "user not found"));
        user.setPassword(passwordEncoder.encode(DEFAULT_PASSWORD));
        sysUserRepository.save(user);
        systemLogService.recordOper("system", "update", "重置用户密码", 1,
                "{\"id\":" + id + "}", "{}", ip);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUserStatus(Long id, Integer status, String ip) {
        SysUser user = sysUserRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new BizException(404, "user not found"));
        user.setStatus(status == null ? 1 : status);
        sysUserRepository.save(user);
        systemLogService.recordOper("system", "update", "修改用户状态", 1,
                "{\"id\":" + id + ",\"status\":" + status + "}", "{}", ip);
    }

    @Override
    public List<Map<String, Object>> listUsersByRoleCode(String roleCode) {
        return sysUserRepository.findByRoleAndDeletedFalseOrderByIdDesc(roleCode)
                .stream()
                .map(this::toUserMap)
                .toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> assignUserRole(Long userId, String roleCode, String ip) {
        if (userId == null) {
            throw new BizException(400, "userId is required");
        }
        String targetRoleCode = requiredText(roleCode, "role is required");
        validateRoleCode(targetRoleCode);

        SysUser user = sysUserRepository.findByIdAndDeletedFalse(userId)
                .orElseThrow(() -> new BizException(404, "user not found"));

        DeptSelection deptSelection = validateAndResolveDepartment(targetRoleCode, user.getDepartment(), user.getDeptId());
        user.setRole(targetRoleCode);
        user.setDepartment(deptSelection.department());
        user.setDeptId(deptSelection.deptId());
        user.setEthicsSubRole(resolveEthicsSubRole(targetRoleCode, user.getEthicsSubRole()));

        SysUser saved = sysUserRepository.save(user);
        systemLogService.recordOper("system", "update", "分配用户角色", 1,
                "{\"userId\":" + userId + ",\"role\":\"" + targetRoleCode + "\"}", "{}", ip);
        return toUserMap(saved);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeUserFromRole(Long userId, String roleCode, String ip) {
        SysUser user = sysUserRepository.findByIdAndDeletedFalse(userId)
                .orElseThrow(() -> new BizException(404, "user not found"));

        if (!StringUtils.hasText(roleCode) || !roleCode.equals(user.getRole())) {
            throw new BizException(400, "user does not belong to this role");
        }
        throw new BizException(400, "please assign another role before removing this member");
    }

    private void validateRoleCode(String roleCode) {
        SysRole role = sysRoleRepository.findByCodeAndDeletedFalse(roleCode)
                .orElseThrow(() -> new BizException(400, "role not found"));
        if (role.getStatus() == null || role.getStatus() != 1) {
            throw new BizException(400, "role is disabled");
        }
    }

    private DeptSelection validateAndResolveDepartment(String roleCode, String department, Long deptId) {
        String normalizedRole = trimToNull(roleCode);
        String normalizedDepartment = trimToNull(department);

        if (ROLE_ADMIN.equals(normalizedRole)) {
            if (!DEPT_SYSTEM_ADMIN.equals(normalizedDepartment)) {
                throw new BizException(400, "admin role must use system admin department");
            }
            return new DeptSelection(DEPT_SYSTEM_ADMIN, 0L);
        }

        SysDept dept = resolveDepartment(normalizedDepartment, deptId);
        if (ROLE_DEPARTMENT_HEAD.equals(normalizedRole) || ROLE_RESEARCHER.equals(normalizedRole)) {
            if (dept == null || !DEPT_TYPE_DEPARTMENT.equalsIgnoreCase(trimToNull(dept.getType()))) {
                throw new BizException(400, "department_head/researcher must use department type");
            }
            return new DeptSelection(dept.getName(), dept.getId());
        }
        if (ROLE_ETHICS_COMMITTEE.equals(normalizedRole)) {
            if (dept == null || !(DEPT_CODE_ETHICS.equalsIgnoreCase(trimToNull(dept.getCode()))
                    || DEPT_NAME_ETHICS.equals(trimToNull(dept.getName())))) {
                throw new BizException(400, "ethics_committee must use ethics committee department");
            }
            return new DeptSelection(dept.getName(), dept.getId());
        }
        if (ROLE_FINANCE_STAFF.equals(normalizedRole)) {
            if (dept == null || !(DEPT_CODE_FINANCE.equalsIgnoreCase(trimToNull(dept.getCode()))
                    || DEPT_NAME_FINANCE.equals(trimToNull(dept.getName())))) {
                throw new BizException(400, "finance_staff must use finance office department");
            }
            return new DeptSelection(dept.getName(), dept.getId());
        }

        if (dept != null) {
            return new DeptSelection(dept.getName(), dept.getId());
        }
        return new DeptSelection(normalizedDepartment, deptId);
    }

    private SysDept resolveDepartment(String department, Long deptId) {
        if (deptId != null) {
            if (deptId <= 0) {
                throw new BizException(400, "department not found");
            }
            SysDept deptById = sysDeptRepository.findByIdAndDeletedFalse(deptId)
                    .orElseThrow(() -> new BizException(400, "department not found"));
            if (StringUtils.hasText(department) && !department.equals(trimToNull(deptById.getName()))) {
                throw new BizException(400, "department and deptId mismatch");
            }
            return deptById;
        }

        if (!StringUtils.hasText(department)) {
            return null;
        }
        return sysDeptRepository.findFirstByNameAndDeletedFalse(department)
                .orElseThrow(() -> new BizException(400, "department not found"));
    }

    @Override
    public List<Map<String, Object>> exportUsers(Map<String, String> queryParams) {
        Specification<SysUser> specification = buildUserSpec(queryParams);
        List<SysUser> users = sysUserRepository.findAll(specification, Sort.by(Sort.Direction.DESC, "id"));
        return users.stream().map(this::toUserMap).toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> importUsers(List<Map<String, Object>> userList, String ip) {
        List<Map<String, Object>> errors = new ArrayList<>();
        int successCount = 0;
        for (int i = 0; i < userList.size(); i++) {
            Map<String, Object> row = userList.get(i);
            int rowNum = i + 2; // Excel row number (1-based, header is row 1)
            try {
                createUser(row, ip);
                successCount++;
            } catch (BizException e) {
                Map<String, Object> err = new LinkedHashMap<>();
                err.put("row", rowNum);
                err.put("username", row.getOrDefault("username", ""));
                err.put("reason", e.getMessage());
                errors.add(err);
            } catch (Exception e) {
                Map<String, Object> err = new LinkedHashMap<>();
                err.put("row", rowNum);
                err.put("username", row.getOrDefault("username", ""));
                err.put("reason", "系统错误: " + e.getMessage());
                errors.add(err);
            }
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("total", userList.size());
        result.put("success", successCount);
        result.put("failure", errors.size());
        result.put("errors", errors);
        return result;
    }

    private Specification<SysUser> buildUserSpec(Map<String, String> queryParams) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.isFalse(root.get("deleted")));
            String username = queryParams.get("username");
            String name = queryParams.get("name");
            String department = queryParams.get("department");
            String role = queryParams.get("role");
            String status = queryParams.get("status");
            if (StringUtils.hasText(username)) {
                predicates.add(cb.like(root.get("username"), "%" + username.trim() + "%"));
            }
            if (StringUtils.hasText(name)) {
                predicates.add(cb.like(root.get("name"), "%" + name.trim() + "%"));
            }
            if (StringUtils.hasText(department)) {
                predicates.add(cb.equal(root.get("department"), department.trim()));
            }
            if (StringUtils.hasText(role)) {
                predicates.add(cb.equal(root.get("role"), role.trim()));
            }
            if (StringUtils.hasText(status)) {
                Integer statusValue = parseInteger(status);
                if (statusValue != null) {
                    predicates.add(cb.equal(root.get("status"), statusValue));
                }
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private String resolveEthicsSubRole(String roleCode, Object value) {
        if (!ROLE_ETHICS_COMMITTEE.equals(roleCode)) {
            return null;
        }
        String subRole = asString(value);
        if (!StringUtils.hasText(subRole)) {
            return "ethics_member";
        }
        return subRole.trim();
    }

    private Pageable buildPageable(Map<String, String> queryParams) {
        int page = parseInt(queryParams.get("page"), 1);
        int pageSize = parseInt(queryParams.get("pageSize"), 10);
        if (page < 1) {
            page = 1;
        }
        if (pageSize < 1) {
            pageSize = 10;
        }
        return PageRequest.of(page - 1, pageSize, Sort.by(Sort.Direction.DESC, "id"));
    }

    private int parseInt(String value, int defaultValue) {
        return ServiceValueParser.parseInt(value, defaultValue);
    }

    private Integer parseInteger(String value) {
        return ServiceValueParser.parseNullableInt(value);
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

    private String trimToNull(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        return value.trim();
    }

    private Map<String, Object> toUserMap(SysUser user) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", user.getId());
        map.put("username", user.getUsername());
        map.put("name", user.getName());
        map.put("department", user.getDepartment());
        map.put("deptId", user.getDeptId());
        map.put("role", user.getRole());
        map.put("phone", user.getPhone());
        map.put("email", user.getEmail());
        map.put("status", user.getStatus());
        map.put("remark", user.getRemark());
        map.put("ethicsSubRole", user.getEthicsSubRole());
        map.put("lastLogin", user.getLastLogin());
        return map;
    }

    private record DeptSelection(String department, Long deptId) {}
}
