package com.yiyuankeyan.service.impl;

import com.yiyuankeyan.domain.entity.SysLoginLog;
import com.yiyuankeyan.domain.entity.SysOperLog;
import com.yiyuankeyan.domain.vo.PageResult;
import com.yiyuankeyan.exception.BizException;
import com.yiyuankeyan.repository.SysLoginLogRepository;
import com.yiyuankeyan.repository.SysOperLogRepository;
import com.yiyuankeyan.security.JwtUserPrincipal;
import com.yiyuankeyan.service.SystemLogService;
import com.yiyuankeyan.utils.UserAgentUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class SystemLogServiceImpl implements SystemLogService {

    private final SysOperLogRepository sysOperLogRepository;
    private final SysLoginLogRepository sysLoginLogRepository;

    @Override
    public void recordOper(String module, String type, String description, Integer status, String params, String result, String ip) {
        SysOperLog log = new SysOperLog();
        log.setModule(module);
        log.setType(type);
        log.setDescription(description);
        log.setStatus(status == null ? 1 : status);
        log.setParams(params);
        log.setResult(result);
        log.setIp(ip);
        log.setOperator(resolveCurrentUsername());
        sysOperLogRepository.save(log);
    }

    @Override
    public void recordLogin(String username, String name, String ip, String userAgent, Integer status, String message, String tokenId) {
        SysLoginLog log = new SysLoginLog();
        log.setUsername(username);
        log.setName(name);
        log.setIp(ip);
        log.setLocation(resolveLocation(ip));
        log.setBrowser(UserAgentUtils.resolveBrowser(userAgent));
        log.setOs(UserAgentUtils.resolveOs(userAgent));
        log.setStatus(status == null ? 1 : status);
        log.setMessage(message);
        log.setTokenId(tokenId);
        sysLoginLogRepository.save(log);
    }

    @Override
    public PageResult<Map<String, Object>> listOperLogs(Map<String, String> queryParams) {
        Pageable pageable = buildPageable(queryParams);
        Specification<SysOperLog> specification = (root, query, cb) -> {
            var predicates = cb.conjunction();
            String operator = queryParams.get("operator");
            String module = queryParams.get("module");
            String type = queryParams.get("type");
            String status = queryParams.get("status");
            String startTime = queryParams.get("startTime");
            String endTime = queryParams.get("endTime");

            if (StringUtils.hasText(operator)) {
                predicates.getExpressions().add(cb.like(root.get("operator"), "%" + operator.trim() + "%"));
            }
            if (StringUtils.hasText(module)) {
                predicates.getExpressions().add(cb.equal(root.get("module"), module.trim()));
            }
            if (StringUtils.hasText(type)) {
                predicates.getExpressions().add(cb.equal(root.get("type"), type.trim()));
            }
            if (StringUtils.hasText(status)) {
                predicates.getExpressions().add(cb.equal(root.get("status"), Integer.valueOf(status)));
            }
            if (StringUtils.hasText(startTime)) {
                predicates.getExpressions().add(cb.greaterThanOrEqualTo(root.get("time"), parseDateTime(startTime)));
            }
            if (StringUtils.hasText(endTime)) {
                predicates.getExpressions().add(cb.lessThanOrEqualTo(root.get("time"), parseDateTime(endTime)));
            }
            return predicates;
        };

        Page<SysOperLog> page = sysOperLogRepository.findAll(specification, pageable);
        List<Map<String, Object>> list = page.getContent().stream().map(this::toOperLogMap).toList();
        return new PageResult<>(list, page.getTotalElements());
    }

    @Override
    public Map<String, Object> getOperLog(Long id) {
        SysOperLog log = sysOperLogRepository.findById(id)
                .orElseThrow(() -> new BizException(404, "日志不存在"));
        return toOperLogMap(log);
    }

    @Override
    public void clearOperLogs() {
        sysOperLogRepository.deleteAllInBatch();
    }

    @Override
    public PageResult<Map<String, Object>> listLoginLogs(Map<String, String> queryParams) {
        Pageable pageable = buildPageable(queryParams);
        Specification<SysLoginLog> specification = (root, query, cb) -> {
            var predicates = cb.conjunction();
            String username = queryParams.get("username");
            String ip = queryParams.get("ip");
            String status = queryParams.get("status");
            String startTime = queryParams.get("startTime");
            String endTime = queryParams.get("endTime");

            if (StringUtils.hasText(username)) {
                predicates.getExpressions().add(cb.like(root.get("username"), "%" + username.trim() + "%"));
            }
            if (StringUtils.hasText(ip)) {
                predicates.getExpressions().add(cb.like(root.get("ip"), "%" + ip.trim() + "%"));
            }
            if (StringUtils.hasText(status)) {
                predicates.getExpressions().add(cb.equal(root.get("status"), Integer.valueOf(status)));
            }
            if (StringUtils.hasText(startTime)) {
                predicates.getExpressions().add(cb.greaterThanOrEqualTo(root.get("time"), parseDateTime(startTime)));
            }
            if (StringUtils.hasText(endTime)) {
                predicates.getExpressions().add(cb.lessThanOrEqualTo(root.get("time"), parseDateTime(endTime)));
            }
            return predicates;
        };
        Page<SysLoginLog> page = sysLoginLogRepository.findAll(specification, pageable);
        List<Map<String, Object>> list = page.getContent().stream().map(this::toLoginLogMap).toList();
        return new PageResult<>(list, page.getTotalElements());
    }

    @Override
    public void clearLoginLogs() {
        sysLoginLogRepository.deleteAllInBatch();
    }

    @Override
    public List<Map<String, Object>> exportOperLogs(Map<String, String> queryParams) {
        Specification<SysOperLog> specification = buildOperLogSpec(queryParams);
        List<SysOperLog> logs = sysOperLogRepository.findAll(specification, Sort.by(Sort.Direction.DESC, "id"));
        return logs.stream().map(this::toOperLogMap).toList();
    }

    @Override
    public List<Map<String, Object>> exportLoginLogs(Map<String, String> queryParams) {
        Specification<SysLoginLog> specification = buildLoginLogSpec(queryParams);
        List<SysLoginLog> logs = sysLoginLogRepository.findAll(specification, Sort.by(Sort.Direction.DESC, "id"));
        return logs.stream().map(this::toLoginLogMap).toList();
    }

    private Specification<SysOperLog> buildOperLogSpec(Map<String, String> queryParams) {
        return (root, query, cb) -> {
            var predicates = cb.conjunction();
            String operator = queryParams.get("operator");
            String module = queryParams.get("module");
            String type = queryParams.get("type");
            String status = queryParams.get("status");
            String startTime = queryParams.get("startTime");
            String endTime = queryParams.get("endTime");
            if (StringUtils.hasText(operator)) {
                predicates.getExpressions().add(cb.like(root.get("operator"), "%" + operator.trim() + "%"));
            }
            if (StringUtils.hasText(module)) {
                predicates.getExpressions().add(cb.equal(root.get("module"), module.trim()));
            }
            if (StringUtils.hasText(type)) {
                predicates.getExpressions().add(cb.equal(root.get("type"), type.trim()));
            }
            if (StringUtils.hasText(status)) {
                predicates.getExpressions().add(cb.equal(root.get("status"), Integer.valueOf(status)));
            }
            if (StringUtils.hasText(startTime)) {
                predicates.getExpressions().add(cb.greaterThanOrEqualTo(root.get("time"), parseDateTime(startTime)));
            }
            if (StringUtils.hasText(endTime)) {
                predicates.getExpressions().add(cb.lessThanOrEqualTo(root.get("time"), parseDateTime(endTime)));
            }
            return predicates;
        };
    }

    private Specification<SysLoginLog> buildLoginLogSpec(Map<String, String> queryParams) {
        return (root, query, cb) -> {
            var predicates = cb.conjunction();
            String username = queryParams.get("username");
            String ip = queryParams.get("ip");
            String status = queryParams.get("status");
            String startTime = queryParams.get("startTime");
            String endTime = queryParams.get("endTime");
            if (StringUtils.hasText(username)) {
                predicates.getExpressions().add(cb.like(root.get("username"), "%" + username.trim() + "%"));
            }
            if (StringUtils.hasText(ip)) {
                predicates.getExpressions().add(cb.like(root.get("ip"), "%" + ip.trim() + "%"));
            }
            if (StringUtils.hasText(status)) {
                predicates.getExpressions().add(cb.equal(root.get("status"), Integer.valueOf(status)));
            }
            if (StringUtils.hasText(startTime)) {
                predicates.getExpressions().add(cb.greaterThanOrEqualTo(root.get("time"), parseDateTime(startTime)));
            }
            if (StringUtils.hasText(endTime)) {
                predicates.getExpressions().add(cb.lessThanOrEqualTo(root.get("time"), parseDateTime(endTime)));
            }
            return predicates;
        };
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
        if (!StringUtils.hasText(value)) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException ex) {
            return defaultValue;
        }
    }

    private LocalDateTime parseDateTime(String value) {
        return LocalDateTime.parse(value, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    private String resolveCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getPrincipal() == null) {
            return "anonymous";
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof JwtUserPrincipal jwtUserPrincipal) {
            return jwtUserPrincipal.username();
        }
        return String.valueOf(principal);
    }

    private String resolveLocation(String ip) {
        if (!StringUtils.hasText(ip)) {
            return "未知";
        }
        if (ip.startsWith("127.") || ip.startsWith("192.") || ip.startsWith("10.") || ip.startsWith("172.")) {
            return "内网";
        }
        if ("0:0:0:0:0:0:0:1".equals(ip) || "::1".equals(ip)) {
            return "本机";
        }
        return "外网";
    }

    private Map<String, Object> toOperLogMap(SysOperLog log) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", log.getId());
        map.put("module", log.getModule());
        map.put("type", log.getType());
        map.put("description", log.getDescription());
        map.put("operator", log.getOperator());
        map.put("ip", log.getIp());
        map.put("status", log.getStatus());
        map.put("params", log.getParams());
        map.put("result", log.getResult());
        map.put("time", log.getTime());
        return map;
    }

    private Map<String, Object> toLoginLogMap(SysLoginLog log) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", log.getId());
        map.put("username", log.getUsername());
        map.put("name", log.getName());
        map.put("ip", log.getIp());
        map.put("location", log.getLocation());
        map.put("browser", log.getBrowser());
        map.put("os", log.getOs());
        map.put("status", log.getStatus());
        map.put("message", log.getMessage());
        map.put("time", log.getTime());
        map.put("tokenId", log.getTokenId());
        return map;
    }
}
