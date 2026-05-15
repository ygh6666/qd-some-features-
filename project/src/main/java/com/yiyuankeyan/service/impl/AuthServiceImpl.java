package com.yiyuankeyan.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yiyuankeyan.cache.RedisCacheService;
import com.yiyuankeyan.domain.dto.ChangePasswordRequest;
import com.yiyuankeyan.domain.dto.LoginRequest;
import com.yiyuankeyan.domain.entity.SysMenu;
import com.yiyuankeyan.domain.entity.SysRole;
import com.yiyuankeyan.domain.entity.SysUser;
import com.yiyuankeyan.domain.vo.CaptchaVO;
import com.yiyuankeyan.domain.vo.LoginUserInfoVO;
import com.yiyuankeyan.domain.vo.LoginVO;
import com.yiyuankeyan.domain.vo.MenuPermissionVO;
import com.yiyuankeyan.domain.vo.MenuVO;
import com.yiyuankeyan.domain.vo.PermissionFlagsVO;
import com.yiyuankeyan.exception.BizException;
import com.yiyuankeyan.repository.SysMenuRepository;
import com.yiyuankeyan.repository.SysRoleMenuRepository;
import com.yiyuankeyan.repository.SysRoleRepository;
import com.yiyuankeyan.repository.SysUserRepository;
import com.yiyuankeyan.security.JwtTokenProvider;
import com.yiyuankeyan.security.RoleConstants;
import com.yiyuankeyan.service.AuthService;
import com.yiyuankeyan.service.SystemLogService;
import com.yiyuankeyan.utils.CaptchaUtils;
import com.yiyuankeyan.utils.CurrentUserUtils;
import com.yiyuankeyan.utils.SecurityUtils;
import com.yiyuankeyan.utils.UserAgentUtils;
import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final String CAPTCHA_PREFIX = "auth:captcha:";
    private static final String TOKEN_PREFIX = "auth:token:";
    private static final String SESSION_PREFIX = "auth:session:";
    private static final Long FUND_MENU_ID = 3L;
    private static final Long FUND_STATISTICS_MENU_ID = 38L;
    private static final String FUND_STATISTICS_PATH = "/statistics";
    private static final String FUND_STATISTICS_PERMISSION = "fund:statistics:view";
    private static final Set<String> FUND_STATISTICS_VISIBLE_ROLES = Set.of(RoleConstants.DEPARTMENT_HEAD, RoleConstants.RESEARCHER);
    private static final Set<String> DEPARTMENT_HEAD_BLOCKED_PROJECT_ROUTES = Set.of(
            "/department/project/report-review",
            "/department/project/midterm-list",
            "/department/project/change-approval",
            "/department/project/finish-acceptance",
            "/department/project/midterm",
            "/department/project/change",
            "/department/project/finish"
    );

    private final SysUserRepository sysUserRepository;
    private final SysMenuRepository sysMenuRepository;
    private final SysRoleMenuRepository sysRoleMenuRepository;
    private final SysRoleRepository sysRoleRepository;
    private final RedisCacheService redisCacheService;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;
    private final SystemLogService systemLogService;
    private final ObjectMapper objectMapper;

    @Value("${security.jwt.expire-seconds}")
    private long jwtExpireSeconds;

    @Value("${security.captcha.expire-seconds}")
    private long captchaExpireSeconds;

    @Override
    public CaptchaVO getCaptcha() {
        CaptchaUtils.CaptchaImage captchaImage = CaptchaUtils.generate(120, 40, 4);
        String captchaId = UUID.randomUUID().toString().replace("-", "");
        redisCacheService.set(CAPTCHA_PREFIX + captchaId, captchaImage.getCode().toLowerCase(Locale.ROOT), captchaExpireSeconds);
        return new CaptchaVO(captchaId, captchaImage.getImageBase64());
    }

    @Override
    public LoginVO login(LoginRequest request, String ip, String userAgent) {
        try {
            validateCaptcha(request.getCaptchaId(), request.getCaptcha());

            SysUser user = sysUserRepository.findByUsernameAndDeletedFalse(request.getUsername())
                    .orElseThrow(() -> new BizException(401, "用户名或密码错误"));

            if (user.getStatus() == null || user.getStatus() != 1) {
                throw new BizException(403, "账号已被禁用");
            }

            if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
                throw new BizException(401, "用户名或密码错误");
            }

            String tokenId = UUID.randomUUID().toString().replace("-", "");
            assertRoleEnabled(user.getRole());
            String token = jwtTokenProvider.generateToken(user, tokenId);
            redisCacheService.set(TOKEN_PREFIX + tokenId, String.valueOf(user.getId()), jwtExpireSeconds);

            Map<String, Object> session = buildSession(user, ip, userAgent);
            redisCacheService.set(SESSION_PREFIX + tokenId, objectMapper.writeValueAsString(session), jwtExpireSeconds);

            user.setLastLogin(LocalDateTime.now());
            sysUserRepository.save(user);

            systemLogService.recordLogin(user.getUsername(), user.getName(), ip, userAgent, 1, "登录成功", tokenId);
            log.info("User login success: username={}, role={}, ip={}", user.getUsername(), user.getRole(), ip);
            return new LoginVO(token, toUserInfo(user));
        } catch (BizException e) {
            systemLogService.recordLogin(request.getUsername(), null, ip, userAgent, 0, e.getMessage(), null);
            throw e;
        } catch (Exception e) {
            log.error("Login failed", e);
            systemLogService.recordLogin(request.getUsername(), null, ip, userAgent, 0, "系统异常", null);
            throw new BizException(500, "登录失败，请稍后重试");
        }
    }

    @Override
    public void logout(String authorizationHeader) {
        String token = removeBearerPrefix(authorizationHeader);
        if (!StringUtils.hasText(token)) {
            return;
        }
        try {
            String tokenId = jwtTokenProvider.getTokenId(token);
            if (StringUtils.hasText(tokenId)) {
                redisCacheService.delete(TOKEN_PREFIX + tokenId);
                redisCacheService.delete(SESSION_PREFIX + tokenId);
            }
        } catch (JwtException | IllegalArgumentException ignored) {
        }
    }

    @Override
    public LoginUserInfoVO getCurrentUserInfo() {
        Long userId = SecurityUtils.getCurrentUserId();
        SysUser user = sysUserRepository.findByIdAndDeletedFalse(userId)
                .orElseThrow(() -> new BizException(401, "登录信息已失效"));
        return toUserInfo(user);
    }

    @Override
    public MenuPermissionVO getCurrentUserMenus() {
        Long userId = SecurityUtils.getCurrentUserId();
        SysUser user = sysUserRepository.findByIdAndDeletedFalse(userId)
                .orElseThrow(() -> new BizException(401, "登录信息已失效"));

        List<SysMenu> menus = loadEffectiveMenus(user.getRole());
        if (menus.isEmpty()) {
            return new MenuPermissionVO(Collections.emptyList(), Collections.emptyList());
        }

        List<MenuVO> menuTree = buildMenuTree(menus);

        List<String> perms = menus.stream()
                .map(SysMenu::getPermission)
                .filter(StringUtils::hasText)
                .distinct()
                .toList();

        List<String> resultPerms = new ArrayList<>(perms);
        if (RoleConstants.ADMIN.equals(user.getRole()) && !resultPerms.contains("*:*:*")) {
            resultPerms.add("*:*:*");
        }
        return new MenuPermissionVO(menuTree, resultPerms);
    }

    @Override
    public PermissionFlagsVO getCurrentUserPermissions() {
        String role = CurrentUserUtils.currentRole();
        if (!StringUtils.hasText(role)) {
            return buildEmptyPermissions();
        }
        String normalizedRole = role.trim().toLowerCase();
        boolean isAdmin = RoleConstants.ADMIN.equals(normalizedRole);

        Map<String, Boolean> routeAccess = buildRouteAccess(normalizedRole);

        return PermissionFlagsVO.builder()
                .projectRead(isAdmin || RoleConstants.PROJECT_READ.contains(normalizedRole))
                .projectCreate(isAdmin || RoleConstants.PROJECT_CREATE.contains(normalizedRole))
                .projectUpdate(isAdmin || RoleConstants.PROJECT_UPDATE.contains(normalizedRole))
                .projectDelete(isAdmin || RoleConstants.PROJECT_DELETE.contains(normalizedRole))
                .projectSubmit(isAdmin || RoleConstants.PROJECT_SUBMIT.contains(normalizedRole))
                .projectReview(isAdmin || RoleConstants.PROJECT_REVIEW.contains(normalizedRole))
                .projectArchive(isAdmin || RoleConstants.PROJECT_ARCHIVE.contains(normalizedRole))
                .projectTerminate(isAdmin || RoleConstants.PROJECT_TERMINATE.contains(normalizedRole))
                .projectReportSubmit(isAdmin || RoleConstants.PROJECT_REPORT_SUBMIT.contains(normalizedRole))
                .projectReportReview(isAdmin || RoleConstants.PROJECT_REPORT_REVIEW.contains(normalizedRole))
                .projectLifecycleReview(isAdmin || RoleConstants.PROJECT_LIFECYCLE_REVIEW.contains(normalizedRole))
                .projectDocumentUpload(isAdmin || RoleConstants.PROJECT_DOCUMENT_MANAGE.contains(normalizedRole))
                .projectMemberManage(isAdmin || RoleConstants.PROJECT_MEMBER_MANAGE.contains(normalizedRole))
                .fundRead(isAdmin || RoleConstants.FUND_READ.contains(normalizedRole))
                .fundBudgetCreate(isAdmin || RoleConstants.FUND_BUDGET_MANAGE.contains(normalizedRole))
                .fundBudgetReview(isAdmin || RoleConstants.FUND_BUDGET_REVIEW.contains(normalizedRole))
                .fundArrivalCreate(isAdmin || RoleConstants.FUND_ARRIVAL_CREATE.contains(normalizedRole))
                .fundArrivalConfirm(isAdmin || RoleConstants.FUND_ARRIVAL_CONFIRM.contains(normalizedRole))
                .fundReimbursementCreate(isAdmin || RoleConstants.FUND_REIMBURSEMENT_CREATE.contains(normalizedRole))
                .fundReimbursementReview(isAdmin || RoleConstants.FUND_REIMBURSEMENT_REVIEW.contains(normalizedRole))
                .fundWarningAdvanced(isAdmin || RoleConstants.FUND_WARNING_ADVANCED.contains(normalizedRole))
                .fundStatistics(isAdmin || RoleConstants.FUND_STATISTICS.contains(normalizedRole))
                .achievementRead(isAdmin || RoleConstants.ACHIEVEMENT_READ.contains(normalizedRole))
                .achievementCreate(isAdmin || RoleConstants.ACHIEVEMENT_CREATE.contains(normalizedRole))
                .achievementUpdate(isAdmin || RoleConstants.ACHIEVEMENT_UPDATE.contains(normalizedRole))
                .achievementDelete(isAdmin || RoleConstants.ACHIEVEMENT_DELETE.contains(normalizedRole))
                .achievementSubmit(isAdmin || RoleConstants.ACHIEVEMENT_SUBMIT.contains(normalizedRole))
                .achievementReview(isAdmin || RoleConstants.ACHIEVEMENT_REVIEW.contains(normalizedRole))
                .achievementArchive(isAdmin || RoleConstants.ACHIEVEMENT_ARCHIVE.contains(normalizedRole))
                .achievementBatch(isAdmin || RoleConstants.ACHIEVEMENT_BATCH.contains(normalizedRole))
                .ethicsRead(isAdmin || RoleConstants.ETHICS_READ.contains(normalizedRole))
                .ethicsApplicationSubmit(isAdmin || RoleConstants.ETHICS_APPLICATION_SUBMIT.contains(normalizedRole))
                .ethicsPrecheck(isAdmin || RoleConstants.ETHICS_PRECHECK.contains(normalizedRole))
                .ethicsAssign(isAdmin || RoleConstants.ETHICS_ASSIGN.contains(normalizedRole))
                .ethicsReview(isAdmin || RoleConstants.ETHICS_REVIEW_TASK.contains(normalizedRole))
                .ethicsDecision(isAdmin || RoleConstants.ETHICS_DECISION.contains(normalizedRole))
                .ethicsCertificate(isAdmin || RoleConstants.ETHICS_CERTIFICATE.contains(normalizedRole))
                .ethicsCommitteeManage(isAdmin || RoleConstants.ETHICS_COMMITTEE_MANAGE.contains(normalizedRole))
                .ethicsArchive(isAdmin || RoleConstants.ETHICS_ARCHIVE.contains(normalizedRole))
                .ethicsStats(isAdmin || RoleConstants.ETHICS_STATS.contains(normalizedRole))
                .systemAdmin(isAdmin || RoleConstants.SYSTEM_ADMIN.contains(normalizedRole))
                .dashboardView(true)
                .routeAccess(routeAccess)
                .build();
    }

    @Override
    public void changePassword(ChangePasswordRequest request, String authorizationHeader, String ip) {
        Long userId = SecurityUtils.getCurrentUserId();
        SysUser user = sysUserRepository.findByIdAndDeletedFalse(userId)
                .orElseThrow(() -> new BizException(401, "登录信息已失效"));

        String oldPassword = request.getOldPassword();
        String newPassword = request.getNewPassword();
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BizException(400, "旧密码错误");
        }
        if (passwordEncoder.matches(newPassword, user.getPassword())) {
            throw new BizException(400, "新密码不能与旧密码相同");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        sysUserRepository.save(user);
        systemLogService.recordOper("auth", "update", "修改个人密码", 1, "{}", "{}", ip);

        logout(authorizationHeader);
    }

    private Map<String, Boolean> buildRouteAccess(String roleCode) {
        List<SysMenu> menus = loadEffectiveMenus(roleCode);
        if (menus.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<String, Boolean> result = new LinkedHashMap<>();
        for (SysMenu menu : menus) {
            if (StringUtils.hasText(menu.getPath())) {
                result.put(menu.getPath(), true);
            }
        }
        applyRouteRestrictions(result, roleCode);
        return result;
    }

    private void applyRouteRestrictions(Map<String, Boolean> routeAccess, String roleCode) {
        if (!RoleConstants.DEPARTMENT_HEAD.equals(roleCode)) {
            return;
        }
        for (String path : DEPARTMENT_HEAD_BLOCKED_PROJECT_ROUTES) {
            routeAccess.put(path, false);
        }
    }

    private PermissionFlagsVO buildEmptyPermissions() {
        return PermissionFlagsVO.builder()
                .dashboardView(false)
                .routeAccess(Collections.emptyMap())
                .build();
    }

    private void validateCaptcha(String captchaId, String captcha) {
        if (!StringUtils.hasText(captchaId) || !StringUtils.hasText(captcha)) {
            throw new BizException(400, "验证码不能为空");
        }
        String cacheKey = CAPTCHA_PREFIX + captchaId;
        String cachedCaptcha = redisCacheService.get(cacheKey);
        redisCacheService.delete(cacheKey);
        if (!StringUtils.hasText(cachedCaptcha)) {
            throw new BizException(400, "验证码已过期");
        }
        if (!cachedCaptcha.equalsIgnoreCase(captcha.trim())) {
            throw new BizException(400, "验证码错误");
        }
    }

    private String removeBearerPrefix(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        String token = value.trim();
        if (token.startsWith("Bearer ")) {
            token = token.substring(7).trim();
        }
        return token;
    }

    private LoginUserInfoVO toUserInfo(SysUser user) {
        return LoginUserInfoVO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .name(user.getName())
                .role(user.getRole())
                .department(user.getDepartment())
                .ethicsSubRole(user.getEthicsSubRole())
                .build();
    }

    private List<MenuVO> buildMenuTree(List<SysMenu> menus) {
        Map<Long, MenuVO> menuMap = new LinkedHashMap<>();
        List<MenuVO> roots = new ArrayList<>();

        for (SysMenu menu : menus) {
            menuMap.put(menu.getId(), MenuVO.builder()
                    .id(menu.getId())
                    .name(menu.getName())
                    .path(menu.getPath())
                    .icon(menu.getIcon())
                    .build());
        }

        for (SysMenu menu : menus) {
            MenuVO current = menuMap.get(menu.getId());
            if (menu.getParentId() == null || menu.getParentId() == 0L) {
                roots.add(current);
                continue;
            }
            MenuVO parent = menuMap.get(menu.getParentId());
            if (parent == null) {
                roots.add(current);
                continue;
            }
            parent.getChildren().add(current);
        }
        return roots;
    }

    private List<SysMenu> loadEffectiveMenus(String roleCode) {
        String normalizedRole = roleCode == null ? null : roleCode.trim().toLowerCase(Locale.ROOT);
        if (!StringUtils.hasText(normalizedRole)) {
            return Collections.emptyList();
        }
        List<Long> menuIds = sysRoleMenuRepository.findMenuIdsByRoleCode(normalizedRole);
        if (menuIds.isEmpty()) {
            return Collections.emptyList();
        }

        List<SysMenu> menus = new ArrayList<>(
                sysMenuRepository.findByEnabledTrueAndIdInOrderByParentIdAscSortOrderAscIdAsc(menuIds)
        );
        addSyntheticFundStatisticsMenu(menus, normalizedRole);
        menus.sort(Comparator
                .comparing((SysMenu menu) -> menu.getParentId() == null ? 0L : menu.getParentId())
                .thenComparing(menu -> menu.getSortOrder() == null ? 0 : menu.getSortOrder())
                .thenComparing(menu -> menu.getId() == null ? Long.MAX_VALUE : menu.getId()));
        return menus;
    }

    private void addSyntheticFundStatisticsMenu(List<SysMenu> menus, String roleCode) {
        if (!FUND_STATISTICS_VISIBLE_ROLES.contains(roleCode)) {
            return;
        }
        boolean hasFundRoot = menus.stream().anyMatch(menu ->
                FUND_MENU_ID.equals(menu.getId()) || "/fund".equals(menu.getPath()));
        if (!hasFundRoot) {
            SysMenu fundRoot = new SysMenu();
            fundRoot.setId(FUND_MENU_ID);
            fundRoot.setParentId(0L);
            fundRoot.setName("经费管理");
            fundRoot.setPath("/fund");
            fundRoot.setIcon("Money");
            fundRoot.setSortOrder(3);
            fundRoot.setEnabled(true);
            menus.add(fundRoot);
        }

        boolean hasStatistics = menus.stream().anyMatch(menu ->
                FUND_STATISTICS_MENU_ID.equals(menu.getId())
                        || FUND_STATISTICS_PATH.equals(menu.getPath())
                        || FUND_STATISTICS_PERMISSION.equals(menu.getPermission()));
        if (hasStatistics) {
            return;
        }

        SysMenu statisticsMenu = new SysMenu();
        statisticsMenu.setId(FUND_STATISTICS_MENU_ID);
        statisticsMenu.setParentId(FUND_MENU_ID);
        statisticsMenu.setName("经费统计");
        statisticsMenu.setPath(FUND_STATISTICS_PATH);
        statisticsMenu.setIcon("DataLine");
        statisticsMenu.setPermission(FUND_STATISTICS_PERMISSION);
        statisticsMenu.setSortOrder(8);
        statisticsMenu.setEnabled(true);
        menus.add(statisticsMenu);
    }

    private Map<String, Object> buildSession(SysUser user, String ip, String userAgent) {
        Map<String, Object> session = new LinkedHashMap<>();
        session.put("username", user.getUsername());
        session.put("name", user.getName());
        session.put("department", user.getDepartment());
        session.put("ip", ip);
        session.put("location", resolveLocation(ip));
        session.put("browser", UserAgentUtils.resolveBrowser(userAgent));
        session.put("os", UserAgentUtils.resolveOs(userAgent));
        session.put("loginTime", LocalDateTime.now());
        return session;
    }

    private void assertRoleEnabled(String roleCode) {
        SysRole role = sysRoleRepository.findByCodeAndDeletedFalse(roleCode)
                .orElseThrow(() -> new BizException(403, "账号角色不存在，请联系管理员"));
        if (role.getStatus() == null || role.getStatus() != 1) {
            throw new BizException(403, "账号角色已停用，请联系管理员");
        }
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
}
