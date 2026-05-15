package com.yiyuankeyan.controller;

import com.yiyuankeyan.domain.entity.AchAchievement;
import com.yiyuankeyan.domain.entity.EthApplication;
import com.yiyuankeyan.domain.entity.FundBudget;
import com.yiyuankeyan.domain.entity.FundBudgetAdjustment;
import com.yiyuankeyan.domain.entity.FundReimbursement;
import com.yiyuankeyan.domain.entity.ProjProject;
import com.yiyuankeyan.domain.entity.SysDept;
import com.yiyuankeyan.domain.entity.SysUser;
import com.yiyuankeyan.repository.AchAchievementRepository;
import com.yiyuankeyan.repository.EthApplicationRepository;
import com.yiyuankeyan.repository.FundBudgetAdjustmentRepository;
import com.yiyuankeyan.repository.FundBudgetRepository;
import com.yiyuankeyan.repository.FundReimbursementRepository;
import com.yiyuankeyan.repository.ProjProjectRepository;
import com.yiyuankeyan.repository.SysDeptRepository;
import com.yiyuankeyan.repository.SysUserRepository;
import com.yiyuankeyan.utils.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.nio.charset.StandardCharsets;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
@RequestMapping("/dashboard")
public class DashboardController {

    private static final DateTimeFormatter DATE_TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static final Set<String> PROJECT_PENDING_STATUS = Set.of("applying", "pending", "reviewing", "ethics_pending", "revise");
    private static final Set<String> FUND_PENDING_STATUS = Set.of("pending", "reviewing");
    private static final Set<String> ACH_PENDING_STATUS = Set.of("pending", "reviewing");
    private static final Set<String> ETHICS_PENDING_STATUS = Set.of("pending", "prechecked", "reviewing", "waiting", "revision");
    private static final Set<String> PROJECT_FINISHED_STATUS = Set.of("completed", "archived");
    private static final Set<String> PROJECT_ACTIVE_STATUS = Set.of("processing", "midterm", "finishing", "ethics_pending", "suspended");

    private final SysDeptRepository sysDeptRepository;
    private final SysUserRepository sysUserRepository;
    private final ProjProjectRepository projectRepository;
    private final FundBudgetRepository fundBudgetRepository;
    private final FundBudgetAdjustmentRepository fundBudgetAdjustmentRepository;
    private final FundReimbursementRepository reimbursementRepository;
    private final AchAchievementRepository achievementRepository;
    private final EthApplicationRepository ethicsApplicationRepository;

    @GetMapping("/overview")
    public ApiResponse<Map<String, Object>> getOverview() {
        List<ProjProject> projects = projectRepository.findAll();
        List<FundBudget> budgets = fundBudgetRepository.findAll();
        List<AchAchievement> achievements = achievementRepository.findAll();
        List<SysUser> users = sysUserRepository.findAll();

        int totalProjects = projects.size();
        BigDecimal totalFund = budgets.stream()
                .map(item -> defaultDecimal(item.getTotalBudget()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (totalFund.compareTo(BigDecimal.ZERO) <= 0) {
            totalFund = projects.stream()
                    .map(this::resolveProjectBudget)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        }

        long totalAchievementCount = achievements.stream()
                .filter(item -> !"draft".equals(normalizeStatus(item.getStatus())))
                .count();
        if (totalAchievementCount <= 0) {
            totalAchievementCount = achievements.size();
        }

        long totalResearchers = users.stream()
                .filter(user -> !Boolean.TRUE.equals(user.getDeleted()))
                .filter(user -> !"admin".equals(normalizeStatus(user.getRole())))
                .count();

        YearMonth currentMonth = YearMonth.now();
        YearMonth previousMonth = currentMonth.minusMonths(1);

        long projectCurrent = projects.stream().filter(item -> isInMonth(item.getCreatedAt(), currentMonth)).count();
        long projectPrevious = projects.stream().filter(item -> isInMonth(item.getCreatedAt(), previousMonth)).count();

        BigDecimal fundCurrent = budgets.stream()
                .filter(item -> isInMonth(item.getCreatedAt(), currentMonth))
                .map(item -> defaultDecimal(item.getTotalBudget()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal fundPrevious = budgets.stream()
                .filter(item -> isInMonth(item.getCreatedAt(), previousMonth))
                .map(item -> defaultDecimal(item.getTotalBudget()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (fundCurrent.compareTo(BigDecimal.ZERO) <= 0 && fundPrevious.compareTo(BigDecimal.ZERO) <= 0) {
            fundCurrent = projects.stream()
                    .filter(item -> isInMonth(item.getCreatedAt(), currentMonth))
                    .map(this::resolveProjectBudget)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            fundPrevious = projects.stream()
                    .filter(item -> isInMonth(item.getCreatedAt(), previousMonth))
                    .map(this::resolveProjectBudget)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        }

        long achievementCurrent = achievements.stream().filter(item -> isInMonth(item.getCreatedAt(), currentMonth)).count();
        long achievementPrevious = achievements.stream().filter(item -> isInMonth(item.getCreatedAt(), previousMonth)).count();

        long researcherCurrent = users.stream()
                .filter(item -> !Boolean.TRUE.equals(item.getDeleted()))
                .filter(item -> !"admin".equals(normalizeStatus(item.getRole())))
                .filter(item -> isInMonth(item.getCreatedAt(), currentMonth))
                .count();
        long researcherPrevious = users.stream()
                .filter(item -> !Boolean.TRUE.equals(item.getDeleted()))
                .filter(item -> !"admin".equals(normalizeStatus(item.getRole())))
                .filter(item -> isInMonth(item.getCreatedAt(), previousMonth))
                .count();

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("totalProjects", totalProjects);
        data.put("totalFund", toAmount(totalFund));
        data.put("totalAchievements", totalAchievementCount);
        data.put("totalResearchers", totalResearchers);
        data.put("projectsTrend", calcTrend(projectCurrent, projectPrevious));
        data.put("fundTrend", calcTrend(fundCurrent, fundPrevious));
        data.put("achievementsTrend", calcTrend(achievementCurrent, achievementPrevious));
        data.put("researchersTrend", calcTrend(researcherCurrent, researcherPrevious));
        return ApiResponse.success(data);
    }

    @GetMapping("/statistics/cards")
    public ApiResponse<Map<String, Object>> getStatisticsCards() {
        Map<String, Object> overview = getOverview().data();
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("projects", asLongValue(overview == null ? null : overview.get("totalProjects")));
        data.put("projectsTrend", asLongValue(overview == null ? null : overview.get("projectsTrend")));
        data.put("funds", asLongValue(overview == null ? null : overview.get("totalFund")));
        data.put("fundsTrend", asLongValue(overview == null ? null : overview.get("fundTrend")));
        data.put("achievements", asLongValue(overview == null ? null : overview.get("totalAchievements")));
        data.put("achievementsTrend", asLongValue(overview == null ? null : overview.get("achievementsTrend")));
        data.put("researchers", asLongValue(overview == null ? null : overview.get("totalResearchers")));
        data.put("researchersTrend", asLongValue(overview == null ? null : overview.get("researchersTrend")));
        return ApiResponse.success(data);
    }

    @GetMapping("/statistics/dept-project")
    public ApiResponse<List<Map<String, Object>>> getDeptProjectDistribution() {
        return ApiResponse.success(buildDeptProjectDistribution());
    }

    @GetMapping("/statistics/fund-usage")
    public ApiResponse<Map<String, Object>> getFundUsage() {
        Map<String, BigDecimal> budgetByDept = new LinkedHashMap<>();
        Map<String, BigDecimal> usedByDept = new LinkedHashMap<>();

        List<FundBudget> budgets = fundBudgetRepository.findAll();
        if (!budgets.isEmpty()) {
            for (FundBudget budget : budgets) {
                String deptName = normalizeDepartment(budget.getDepartment());
                budgetByDept.merge(deptName, defaultDecimal(budget.getTotalBudget()), BigDecimal::add);
                usedByDept.merge(deptName, defaultDecimal(budget.getUsedAmount()), BigDecimal::add);
            }
        } else {
            for (ProjProject project : projectRepository.findAll()) {
                String deptName = normalizeDepartment(project.getDepartment());
                budgetByDept.merge(deptName, resolveProjectBudget(project), BigDecimal::add);
                usedByDept.merge(deptName, defaultDecimal(project.getSpent()), BigDecimal::add);
            }
        }

        if (budgetByDept.isEmpty()) {
            budgetByDept.put("暂无数据", BigDecimal.ZERO);
            usedByDept.put("暂无数据", BigDecimal.ZERO);
        }

        List<Map.Entry<String, BigDecimal>> deptRows = budgetByDept.entrySet().stream()
                .sorted((left, right) -> {
                    int valueCompare = right.getValue().compareTo(left.getValue());
                    if (valueCompare != 0) {
                        return valueCompare;
                    }
                    return left.getKey().compareTo(right.getKey());
                })
                .collect(Collectors.toList());

        List<String> departments = new ArrayList<>();
        List<Double> budget = new ArrayList<>();
        List<Double> used = new ArrayList<>();
        for (Map.Entry<String, BigDecimal> row : deptRows) {
            departments.add(row.getKey());
            budget.add(toAmount(row.getValue()));
            used.add(toAmount(usedByDept.getOrDefault(row.getKey(), BigDecimal.ZERO)));
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("departments", departments);
        data.put("budget", budget);
        data.put("used", used);
        return ApiResponse.success(data);
    }

    @GetMapping("/statistics/project-trend")
    public ApiResponse<Map<String, Object>> getProjectTrend(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String dimension,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        String trendTypeRaw = StringUtils.hasText(type) ? type : dimension;
        String trendType = StringUtils.hasText(trendTypeRaw) ? trendTypeRaw.trim().toLowerCase(Locale.ROOT) : "month";
        List<TrendBucket> buckets = buildTrendBuckets(trendType);
        List<ProjProject> projects = projectRepository.findAll();
        LocalDateTime rangeStart = parseDateStart(startDate);
        LocalDateTime rangeEnd = parseDateEndExclusive(endDate);
        if (rangeStart != null || rangeEnd != null) {
            projects = projects.stream()
                    .filter(item -> {
                        LocalDateTime createdAt = item.getCreatedAt();
                        if (createdAt == null) {
                            return false;
                        }
                        if (rangeStart != null && createdAt.isBefore(rangeStart)) {
                            return false;
                        }
                        return rangeEnd == null || createdAt.isBefore(rangeEnd);
                    })
                    .toList();
        }

        List<String> labels = new ArrayList<>();
        List<Integer> newProjects = new ArrayList<>();
        List<Integer> finishedProjects = new ArrayList<>();

        for (TrendBucket bucket : buckets) {
            labels.add(bucket.label());

            long created = projects.stream()
                    .filter(item -> isBetween(item.getCreatedAt(), bucket.start(), bucket.end()))
                    .count();

            long finished = projects.stream()
                    .filter(item -> PROJECT_FINISHED_STATUS.contains(normalizeStatus(item.getStatus())))
                    .filter(item -> {
                        LocalDateTime finishedAt = firstNonNull(item.getUpdatedAt(), item.getCreatedAt());
                        return isBetween(finishedAt, bucket.start(), bucket.end());
                    })
                    .count();

            newProjects.add((int) created);
            finishedProjects.add((int) finished);
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("months", labels);
        data.put("newProjects", newProjects);
        data.put("finishedProjects", finishedProjects);
        return ApiResponse.success(data);
    }

    @GetMapping("/statistics/achievement-type")
    public ApiResponse<List<Map<String, Object>>> getAchievementTypeDistribution() {
        Map<String, Long> counter = new LinkedHashMap<>();
        for (AchAchievement achievement : achievementRepository.findAll()) {
            String status = normalizeStatus(achievement.getStatus());
            if ("draft".equals(status)) {
                continue;
            }
            String type = achievementTypeText(achievement.getType());
            counter.merge(type, 1L, Long::sum);
        }
        List<Map<String, Object>> rows = counter.entrySet().stream()
                .sorted((left, right) -> Long.compare(right.getValue(), left.getValue()))
                .map(entry -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("name", entry.getKey());
                    row.put("value", entry.getValue());
                    return row;
                })
                .toList();
        return ApiResponse.success(rows);
    }

    @GetMapping("/statistics/project-status")
    public ApiResponse<Map<String, Object>> getProjectStatusStatistics() {
        Map<String, DeptMetric> deptMetrics = buildDeptMetrics();
        List<String> departments = deptMetrics.values().stream()
                .sorted((left, right) -> {
                    int countCompare = Integer.compare(right.totalProjects, left.totalProjects);
                    if (countCompare != 0) {
                        return countCompare;
                    }
                    return left.dept.compareTo(right.dept);
                })
                .map(item -> item.dept)
                .toList();

        List<Integer> applyData = new ArrayList<>();
        List<Integer> processingData = new ArrayList<>();
        List<Integer> midtermData = new ArrayList<>();
        List<Integer> finishData = new ArrayList<>();
        List<Integer> archiveData = new ArrayList<>();

        for (String dept : departments) {
            DeptMetric metric = deptMetrics.get(dept);
            applyData.add(metric.statusCounter.getOrDefault("立项", 0));
            processingData.add(metric.statusCounter.getOrDefault("在研", 0));
            midtermData.add(metric.statusCounter.getOrDefault("中期检查", 0));
            finishData.add(metric.statusCounter.getOrDefault("结题", 0));
            archiveData.add(metric.statusCounter.getOrDefault("归档", 0));
        }

        List<Map<String, Object>> series = new ArrayList<>();
        series.add(seriesItem("立项", applyData));
        series.add(seriesItem("在研", processingData));
        series.add(seriesItem("中期检查", midtermData));
        series.add(seriesItem("结题", finishData));
        series.add(seriesItem("归档", archiveData));

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("departments", departments);
        data.put("series", series);
        return ApiResponse.success(data);
    }

    @GetMapping("/statistics/dept-detail")
    public ApiResponse<List<Map<String, Object>>> getDeptDetailData(
            @RequestParam(required = false) String dept) {
        Map<String, DeptMetric> metrics = buildDeptMetrics();
        String targetDept = StringUtils.hasText(dept) ? dept.trim() : null;

        List<Map<String, Object>> rows = metrics.values().stream()
                .filter(item -> targetDept == null || targetDept.equals(item.dept))
                .sorted((left, right) -> {
                    int projectCompare = Integer.compare(right.activeProjects, left.activeProjects);
                    if (projectCompare != 0) {
                        return projectCompare;
                    }
                    return left.dept.compareTo(right.dept);
                })
                .map(this::toDeptDetailRow)
                .toList();
        return ApiResponse.success(rows);
    }

    @GetMapping("/statistics/export")
    public ResponseEntity<byte[]> exportStatisticsReport(@RequestParam Map<String, String> queryParams) {
        Map<String, Object> overview = getOverview().data();
        String dept = queryParams == null ? null : queryParams.get("dept");
        List<Map<String, Object>> rows = getDeptDetailData(dept).data();

        StringBuilder sb = new StringBuilder();
        sb.append("数据项,值\n");
        sb.append("项目总数,").append(safeCsv(overview == null ? null : overview.get("totalProjects"))).append('\n');
        sb.append("经费总额(万元),").append(safeCsv(overview == null ? null : overview.get("totalFund"))).append('\n');
        sb.append("科研成果,").append(safeCsv(overview == null ? null : overview.get("totalAchievements"))).append('\n');
        sb.append("科研人员,").append(safeCsv(overview == null ? null : overview.get("totalResearchers"))).append('\n');
        sb.append('\n');
        sb.append("科室,在研项目,经费总额(万元),已使用(万元),使用率,科研成果,科研人员,人均经费(万元)\n");
        for (Map<String, Object> row : rows) {
            sb.append(safeCsv(row.get("dept"))).append(',')
                    .append(safeCsv(row.get("projects"))).append(',')
                    .append(safeCsv(row.get("totalFund"))).append(',')
                    .append(safeCsv(row.get("usedFund"))).append(',')
                    .append(safeCsv(row.get("usageRate"))).append(',')
                    .append(safeCsv(row.get("achievements"))).append(',')
                    .append(safeCsv(row.get("researchers"))).append(',')
                    .append(safeCsv(row.get("avgFund")))
                    .append('\n');
        }

        byte[] csvBytes = sb.toString().getBytes(StandardCharsets.UTF_8);
        byte[] bom = new byte[] {(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};
        byte[] data = new byte[bom.length + csvBytes.length];
        System.arraycopy(bom, 0, data, 0, bom.length);
        System.arraycopy(csvBytes, 0, data, bom.length, csvBytes.length);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''dashboard_statistics.csv")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(data);
    }

    @GetMapping("/todo/list")
    public ApiResponse<Map<String, Object>> getTodoList(
            @RequestParam(required = false, defaultValue = "1") Integer page,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword) {
        List<Map<String, Object>> all = filterTodoItems(buildTodoItems(), type, priority, status, keyword);
        int p = page == null || page < 1 ? 1 : page;
        int size = pageSize == null || pageSize < 1 ? 10 : pageSize;
        int start = Math.min((p - 1) * size, all.size());
        int end = Math.min(start + size, all.size());

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("list", all.subList(start, end));
        data.put("total", all.size());
        return ApiResponse.success(data);
    }

    @GetMapping("/todo/statistics")
    public ApiResponse<Map<String, Object>> getTodoStatistics() {
        List<Map<String, Object>> all = buildTodoItems();

        long high = all.stream().filter(item -> "high".equals(item.get("priority"))).count();
        long medium = all.stream().filter(item -> "medium".equals(item.get("priority"))).count();
        long low = all.stream().filter(item -> "low".equals(item.get("priority"))).count();
        long overdue = all.stream().filter(item -> "overdue".equals(item.get("status"))).count();

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("total", all.size());
        data.put("high", high);
        data.put("medium", medium);
        data.put("low", low);
        data.put("overdue", overdue);
        return ApiResponse.success(data);
    }

    @GetMapping("/timeline/list")
    public ApiResponse<List<Map<String, Object>>> getTimelineList(
            @RequestParam(required = false, defaultValue = "1") Integer page,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize) {
        List<Map<String, Object>> all = buildTimelineItems();
        int p = page == null || page < 1 ? 1 : page;
        int size = pageSize == null || pageSize < 1 ? 10 : pageSize;
        int start = Math.min((p - 1) * size, all.size());
        int end = Math.min(start + size, all.size());
        return ApiResponse.success(new ArrayList<>(all.subList(start, end)));
    }

    private List<Map<String, Object>> buildDeptProjectDistribution() {
        Map<String, DeptMetric> metrics = buildDeptMetrics();
        if (metrics.isEmpty()) {
            return List.of(buildDistributionItem("暂无项目", 0));
        }
        return metrics.values().stream()
                .sorted((left, right) -> {
                    int totalCompare = Integer.compare(right.totalProjects, left.totalProjects);
                    if (totalCompare != 0) {
                        return totalCompare;
                    }
                    return left.dept.compareTo(right.dept);
                })
                .map(item -> buildDistributionItem(item.dept, item.totalProjects))
                .collect(Collectors.toList());
    }

    private Map<String, DeptMetric> buildDeptMetrics() {
        Map<String, DeptMetric> metrics = new LinkedHashMap<>();

        Map<Long, String> deptIdNameMap = new LinkedHashMap<>();
        for (SysDept dept : sysDeptRepository.findByDeletedFalseOrderByParentIdAscSortAscIdAsc()) {
            if (dept.getId() == null) {
                continue;
            }
            deptIdNameMap.put(dept.getId(), dept.getName());
            if (dept.getParentId() != null && dept.getParentId() != 0L) {
                metrics.computeIfAbsent(dept.getName(), DeptMetric::new);
            }
        }

        Map<Long, String> projectDeptMap = new LinkedHashMap<>();
        for (ProjProject project : projectRepository.findAll()) {
            String deptName = normalizeDepartment(project.getDepartment());
            projectDeptMap.put(project.getId(), deptName);
            DeptMetric metric = metrics.computeIfAbsent(deptName, DeptMetric::new);
            metric.totalProjects++;
            if (PROJECT_ACTIVE_STATUS.contains(normalizeStatus(project.getStatus()))) {
                metric.activeProjects++;
            }
            metric.totalFund = metric.totalFund.add(resolveProjectBudget(project));
            metric.usedFund = metric.usedFund.add(defaultDecimal(project.getSpent()));
            String bucket = projectStatusBucket(project.getStatus());
            metric.statusCounter.merge(bucket, 1, Integer::sum);
        }

        for (AchAchievement achievement : achievementRepository.findAll()) {
            String deptName = firstNonBlank(
                    trimToNull(achievement.getDepartment()),
                    projectDeptMap.get(achievement.getProjectId())
            );
            deptName = normalizeDepartment(deptName);
            DeptMetric metric = metrics.computeIfAbsent(deptName, DeptMetric::new);
            if (!"draft".equals(normalizeStatus(achievement.getStatus()))) {
                metric.achievements++;
            }
        }

        for (SysUser user : sysUserRepository.findAll()) {
            if (Boolean.TRUE.equals(user.getDeleted())) {
                continue;
            }
            if ("admin".equals(normalizeStatus(user.getRole()))) {
                continue;
            }
            String deptName = firstNonBlank(
                    trimToNull(user.getDepartment()),
                    deptIdNameMap.get(user.getDeptId())
            );
            deptName = normalizeDepartment(deptName);
            DeptMetric metric = metrics.computeIfAbsent(deptName, DeptMetric::new);
            metric.researchers++;
        }
        return metrics;
    }

    private List<Map<String, Object>> buildTodoItems() {
        LocalDateTime now = LocalDateTime.now();
        List<Map<String, Object>> list = new ArrayList<>();
        Map<Long, List<FundBudgetAdjustment>> adjustmentsByBudgetId = fundBudgetAdjustmentRepository.findAll().stream()
                .filter(item -> item.getBudgetId() != null)
                .collect(Collectors.groupingBy(FundBudgetAdjustment::getBudgetId));

        for (ProjProject project : projectRepository.findAll()) {
            String status = normalizeStatus(project.getStatus());
            if (!PROJECT_PENDING_STATUS.contains(status)) {
                continue;
            }
            LocalDateTime submitTime = firstNonNull(project.getUpdatedAt(), project.getCreatedAt(), now);
            String title = "项目《" + defaultIfBlank(project.getName(), "未命名项目") + "》待审核";
            String source = firstNonBlank(project.getLeader(), project.getDepartment(), project.getCreatedBy(), "项目负责人");
            String description = "当前状态：" + projectStatusText(status);
            addTodoItem(
                    list,
                    combineId(1L, project.getId()),
                    title,
                    "review",
                    source,
                    submitTime,
                    submitTime.plusDays(3),
                    "high",
                    "pending",
                    description
            );
        }

        for (FundBudget budget : fundBudgetRepository.findAll()) {
            String status = normalizeStatus(budget.getStatus());
            String projectName = defaultIfBlank(budget.getProjectName(), "未命名项目");
            String source = firstNonBlank(budget.getLeader(), budget.getDepartment(), budget.getCreatedBy(), "经费申请人");
            if (FUND_PENDING_STATUS.contains(status)) {
                LocalDateTime submitTime = firstNonNull(
                        budget.getSubmitTime(),
                        budget.getUpdatedAt(),
                        budget.getCreatedAt(),
                        now
                );
                addTodoItem(
                        list,
                        combineId(5L, budget.getId()),
                        "预算《" + projectName + "》待审核",
                        "fund",
                        "budget_review",
                        budget.getId(),
                        source,
                        submitTime,
                        submitTime.plusDays(2),
                        "medium",
                        "pending",
                        "预算状态：" + fundStatusText(status) + "；预算总额：" + formatAmount(defaultDecimal(budget.getTotalBudget())) + "万元"
                );
            }

            List<FundBudgetAdjustment> pendingAdjustments = adjustmentsByBudgetId
                    .getOrDefault(budget.getId(), List.of()).stream()
                    .filter(item -> "pending".equals(normalizeStatus(item.getStatus())))
                    .sorted(Comparator.comparing(FundBudgetAdjustment::getId, Comparator.nullsLast(Long::compareTo)).reversed())
                    .toList();
            if (!pendingAdjustments.isEmpty() && "approved".equals(status)) {
                FundBudgetAdjustment latest = pendingAdjustments.get(0);
                LocalDateTime submitTime = firstNonNull(latest.getCreatedAt(), budget.getUpdatedAt(), budget.getCreatedAt(), now);
                addTodoItem(
                        list,
                        combineId(6L, budget.getId()),
                        "预算调整《" + projectName + "》待审核",
                        "fund",
                        "budget_adjustment_review",
                        budget.getId(),
                        firstNonBlank(latest.getApplicant(), source, "预算调整申请人"),
                        submitTime,
                        submitTime.plusDays(2),
                        "high",
                        "pending",
                        "待审核调整 " + pendingAdjustments.size() + " 条；最新类型：" + budgetAdjustmentTypeText(latest.getAdjustType())
                                + "；调整金额：" + formatAmount(defaultDecimal(latest.getAmount())) + "万元"
                );
            }
        }

        List<Map<String, Object>> rows = new ArrayList<>();
        for (FundBudget budget : fundBudgetRepository.findAll()) {
            if (budget.getProjectId() == null) {
                continue;
            }
            LocalDateTime time = firstNonNull(
                    budget.getReviewTime(),
                    budget.getSubmitTime(),
                    budget.getUpdatedAt(),
                    budget.getCreatedAt()
            );
            if (time != null) {
                String status = fundTimelineStatus(budget.getStatus());
                String description = "经费预算状态：" + fundStatusText(budget.getStatus());
                String operator = firstNonBlank(budget.getReviewer(), budget.getUpdatedBy(), budget.getLeader(), "系统");
                addTimelineItem(rows, budget.getProjectId(), budget.getProjectName(), status, description, operator, time, "查看详情");
            }

            for (FundBudgetAdjustment adjustment : adjustmentsByBudgetId.getOrDefault(budget.getId(), List.of()).stream()
                    .sorted(Comparator.comparing(FundBudgetAdjustment::getId, Comparator.nullsLast(Long::compareTo)).reversed())
                    .toList()) {
                if (adjustment.getCreatedAt() != null) {
                    addTimelineItem(
                            rows,
                            budget.getProjectId(),
                            budget.getProjectName(),
                            fundTimelineStatus(adjustment.getStatus()),
                            "预算调整申请：" + budgetAdjustmentTypeText(adjustment.getAdjustType())
                                    + "，金额 " + formatAmount(defaultDecimal(adjustment.getAmount())) + " 万元；状态："
                                    + fundStatusText(adjustment.getStatus()),
                            firstNonBlank(adjustment.getApplicant(), budget.getLeader(), "系统"),
                            adjustment.getCreatedAt(),
                            "查看详情"
                    );
                }
                if (adjustment.getReviewTime() != null) {
                    addTimelineItem(
                            rows,
                            budget.getProjectId(),
                            budget.getProjectName(),
                            fundTimelineStatus(adjustment.getStatus()),
                            "预算调整审核状态：" + fundStatusText(adjustment.getStatus()) + "；审核意见："
                                    + defaultIfBlank(adjustment.getReviewComment(), "无"),
                            firstNonBlank(adjustment.getReviewer(), adjustment.getApplicant(), "系统"),
                            adjustment.getReviewTime(),
                            "查看详情"
                    );
                }
            }
        }

        for (FundBudget budget : fundBudgetRepository.findAll()) {
            if (budget.getProjectId() == null) {
                continue;
            }
            LocalDateTime time = firstNonNull(
                    budget.getReviewTime(),
                    budget.getSubmitTime(),
                    budget.getUpdatedAt(),
                    budget.getCreatedAt()
            );
            if (time != null) {
                String status = fundTimelineStatus(budget.getStatus());
                String description = "经费预算状态：" + fundStatusText(budget.getStatus());
                String operator = firstNonBlank(budget.getReviewer(), budget.getUpdatedBy(), budget.getLeader(), "系统");
                addTimelineItem(rows, budget.getProjectId(), budget.getProjectName(), status, description, operator, time, "查看详情");
            }

            for (FundBudgetAdjustment adjustment : adjustmentsByBudgetId.getOrDefault(budget.getId(), List.of()).stream()
                    .sorted(Comparator.comparing(FundBudgetAdjustment::getId, Comparator.nullsLast(Long::compareTo)).reversed())
                    .toList()) {
                if (adjustment.getCreatedAt() != null) {
                    addTimelineItem(
                            rows,
                            budget.getProjectId(),
                            budget.getProjectName(),
                            fundTimelineStatus(adjustment.getStatus()),
                            "预算调整申请：" + budgetAdjustmentTypeText(adjustment.getAdjustType())
                                    + "，金额 " + formatAmount(defaultDecimal(adjustment.getAmount())) + " 万元；状态："
                                    + fundStatusText(adjustment.getStatus()),
                            firstNonBlank(adjustment.getApplicant(), budget.getLeader(), "系统"),
                            adjustment.getCreatedAt(),
                            "查看详情"
                    );
                }
                if (adjustment.getReviewTime() != null) {
                    addTimelineItem(
                            rows,
                            budget.getProjectId(),
                            budget.getProjectName(),
                            fundTimelineStatus(adjustment.getStatus()),
                            "预算调整审核状态：" + fundStatusText(adjustment.getStatus()) + "；审核意见："
                                    + defaultIfBlank(adjustment.getReviewComment(), "无"),
                            firstNonBlank(adjustment.getReviewer(), adjustment.getApplicant(), "系统"),
                            adjustment.getReviewTime(),
                            "查看详情"
                    );
                }
            }
        }

        for (FundReimbursement reimbursement : reimbursementRepository.findAll()) {
            String status = normalizeStatus(reimbursement.getStatus());
            if (!FUND_PENDING_STATUS.contains(status)) {
                continue;
            }
            LocalDateTime submitTime = firstNonNull(
                    reimbursement.getApplyTime(),
                    reimbursement.getUpdatedAt(),
                    reimbursement.getCreatedAt(),
                    now
            );
            String title = "经费报销《" + defaultIfBlank(reimbursement.getProjectName(), "未命名项目") + "》待审批";
            String source = firstNonBlank(reimbursement.getApplicant(), reimbursement.getDepartment(), "经费申请人");
            String description = "报销状态：" + fundStatusText(status);
            addTodoItem(
                    list,
                    combineId(2L, reimbursement.getId()),
                    title,
                    "fund",
                    "reimbursement_review",
                    reimbursement.getId(),
                    source,
                    submitTime,
                    submitTime.plusDays(2),
                    "medium",
                    "pending",
                    description
            );
        }

        for (AchAchievement achievement : achievementRepository.findAll()) {
            String status = normalizeStatus(achievement.getStatus());
            if (!ACH_PENDING_STATUS.contains(status)) {
                continue;
            }
            LocalDateTime submitTime = firstNonNull(
                    achievement.getSubmitTime(),
                    achievement.getUpdatedAt(),
                    achievement.getCreatedAt(),
                    now
            );
            String title = "成果《" + defaultIfBlank(achievement.getTitle(), "未命名成果") + "》待审核";
            String source = firstNonBlank(achievement.getCreator(), achievement.getAuthor(), achievement.getDepartment(), "成果提交人");
            String description = "成果状态：" + achievementStatusText(status);
            addTodoItem(
                    list,
                    combineId(3L, achievement.getId()),
                    title,
                    "achievement",
                    source,
                    submitTime,
                    submitTime.plusDays(3),
                    "medium",
                    "pending",
                    description
            );
        }

        for (EthApplication application : ethicsApplicationRepository.findAll()) {
            String status = normalizeStatus(application.getStatus());
            if (!ETHICS_PENDING_STATUS.contains(status)) {
                continue;
            }
            LocalDateTime submitTime = firstNonNull(
                    toDateTime(application.getRevisionDate()),
                    toDateTime(application.getApplyDate()),
                    application.getUpdatedAt(),
                    application.getCreatedAt(),
                    now
            );
            String title = "伦理申请《" + defaultIfBlank(application.getProjectName(), "未命名项目") + "》待处理";
            String source = firstNonBlank(application.getApplicant(), application.getLeader(), application.getDepartment(), "伦理申请人");
            String description = "伦理状态：" + ethicsStatusText(status);
            addTodoItem(
                    list,
                    combineId(4L, application.getId()),
                    title,
                    "ethics",
                    source,
                    submitTime,
                    submitTime.plusDays(5),
                    "high",
                    "pending",
                    description
            );
        }

        list.sort((left, right) -> asDateTime(right.get("_sortTs")).compareTo(asDateTime(left.get("_sortTs"))));

        if (list.size() > 200) {
            list = new ArrayList<>(list.subList(0, 200));
        }

        for (Map<String, Object> row : list) {
            row.remove("_sortTs");
        }
        return list;
    }

    private List<Map<String, Object>> filterTodoItems(List<Map<String, Object>> rows,
                                                       String type,
                                                       String priority,
                                                       String status,
                                                       String keyword) {
        return rows.stream()
                .filter(item -> !StringUtils.hasText(type) || type.equals(normalizeStatus(item.get("type"))))
                .filter(item -> !StringUtils.hasText(priority) || priority.equals(normalizeStatus(item.get("priority"))))
                .filter(item -> !StringUtils.hasText(status) || status.equals(normalizeStatus(item.get("status"))))
                .filter(item -> {
                    if (!StringUtils.hasText(keyword)) {
                        return true;
                    }
                    String text = keyword.trim().toLowerCase(Locale.ROOT);
                    return containsIgnoreCase(item.get("title"), text)
                            || containsIgnoreCase(item.get("source"), text)
                            || containsIgnoreCase(item.get("description"), text);
                })
                .collect(Collectors.toList());
    }

    private List<Map<String, Object>> buildTimelineItems() {
        List<Map<String, Object>> rows = new ArrayList<>();
        Map<Long, List<FundBudgetAdjustment>> adjustmentsByBudgetId = fundBudgetAdjustmentRepository.findAll().stream()
                .filter(item -> item.getBudgetId() != null)
                .collect(Collectors.groupingBy(FundBudgetAdjustment::getBudgetId));

        for (ProjProject project : projectRepository.findAll()) {
            LocalDateTime time = firstNonNull(project.getUpdatedAt(), project.getCreatedAt());
            if (time == null) {
                continue;
            }
            String status = projectTimelineStatus(project.getStatus());
            String description = "项目状态更新为" + projectStatusText(project.getStatus());
            String operator = firstNonBlank(project.getUpdatedBy(), project.getLeader(), project.getCreatedBy(), "系统");
            addTimelineItem(rows, project.getId(), project.getName(), status, description, operator, time, "查看详情");
        }

        for (FundReimbursement reimbursement : reimbursementRepository.findAll()) {
            if (reimbursement.getProjectId() == null) {
                continue;
            }
            LocalDateTime time = firstNonNull(
                    reimbursement.getApproveTime(),
                    reimbursement.getApplyTime(),
                    reimbursement.getUpdatedAt(),
                    reimbursement.getCreatedAt()
            );
            if (time == null) {
                continue;
            }
            String status = fundTimelineStatus(reimbursement.getStatus());
            String description = "经费报销状态：" + fundStatusText(reimbursement.getStatus());
            String operator = firstNonBlank(reimbursement.getApprover(), reimbursement.getApplicant(), reimbursement.getUpdatedBy(), "系统");
            addTimelineItem(rows, reimbursement.getProjectId(), reimbursement.getProjectName(), status, description, operator, time, "查看详情");
        }

        for (AchAchievement achievement : achievementRepository.findAll()) {
            if (achievement.getProjectId() == null) {
                continue;
            }
            LocalDateTime time = firstNonNull(
                    achievement.getReviewTime(),
                    achievement.getSubmitTime(),
                    achievement.getUpdatedAt(),
                    achievement.getCreatedAt()
            );
            if (time == null) {
                continue;
            }
            String status = achievementTimelineStatus(achievement.getStatus());
            String description = "成果《" + defaultIfBlank(achievement.getTitle(), "未命名成果") + "》状态：" + achievementStatusText(achievement.getStatus());
            String operator = firstNonBlank(achievement.getReviewer(), achievement.getCreator(), achievement.getUpdatedBy(), "系统");
            addTimelineItem(rows, achievement.getProjectId(), achievement.getProjectName(), status, description, operator, time, "查看详情");
        }

        for (EthApplication application : ethicsApplicationRepository.findAll()) {
            if (application.getProjectId() == null) {
                continue;
            }
            LocalDateTime time = firstNonNull(
                    toDateTime(application.getApprovedDate()),
                    toDateTime(application.getRejectedDate()),
                    toDateTime(application.getRevisionDate()),
                    application.getUpdatedAt(),
                    application.getCreatedAt()
            );
            if (time == null) {
                continue;
            }
            String status = ethicsTimelineStatus(application.getStatus());
            String description = "伦理审查状态：" + ethicsStatusText(application.getStatus());
            String operator = firstNonBlank(application.getLeader(), application.getApplicant(), application.getUpdatedBy(), "伦理委员会");
            addTimelineItem(rows, application.getProjectId(), application.getProjectName(), status, description, operator, time, "查看详情");
        }

        rows.sort((left, right) -> asDateTime(right.get("_sortTs")).compareTo(asDateTime(left.get("_sortTs"))));

        if (rows.size() > 200) {
            rows = new ArrayList<>(rows.subList(0, 200));
        }

        for (Map<String, Object> row : rows) {
            row.remove("_sortTs");
        }
        return rows;
    }

    private void addTodoItem(List<Map<String, Object>> list,
                             Long id,
                             String title,
                             String type,
                             String source,
                             LocalDateTime submitTime,
                             LocalDateTime deadline,
                             String priority,
                             String status,
                             String description) {
        addTodoItem(list, id, title, type, null, null, source, submitTime, deadline, priority, status, description);
    }

    private void addTodoItem(List<Map<String, Object>> list,
                             Long id,
                             String title,
                             String type,
                             String bizType,
                             Long bizId,
                             String source,
                             LocalDateTime submitTime,
                             LocalDateTime deadline,
                             String priority,
                             String status,
                             String description) {
        LocalDateTime safeSubmitTime = submitTime == null ? LocalDateTime.now() : submitTime;
        LocalDateTime safeDeadline = deadline == null ? safeSubmitTime.plusDays(3) : deadline;

        String finalStatus = defaultIfBlank(status, "pending");
        if (safeDeadline.isBefore(LocalDateTime.now()) && !"completed".equals(finalStatus)) {
            finalStatus = "overdue";
        }

        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", id);
        row.put("title", defaultIfBlank(title, "待办事项"));
        row.put("type", defaultIfBlank(type, "review"));
        row.put("source", defaultIfBlank(source, "系统"));
        row.put("time", DATE_TIME_FMT.format(safeSubmitTime));
        row.put("deadline", DATE_TIME_FMT.format(safeDeadline));
        row.put("priority", defaultIfBlank(priority, "medium"));
        row.put("status", finalStatus);
        row.put("description", defaultIfBlank(description, ""));
        if (StringUtils.hasText(bizType)) {
            row.put("bizType", bizType);
        }
        if (bizId != null) {
            row.put("bizId", bizId);
        }
        row.put("_sortTs", safeSubmitTime);
        list.add(row);
    }

    private void addTimelineItem(List<Map<String, Object>> rows,
                                 Long projectId,
                                 String projectName,
                                 String status,
                                 String description,
                                 String operator,
                                 LocalDateTime time,
                                 String action) {
        if (projectId == null || time == null) {
            return;
        }
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", projectId);
        row.put("projectName", defaultIfBlank(projectName, "未命名项目"));
        row.put("status", defaultIfBlank(status, "processing"));
        row.put("description", defaultIfBlank(description, ""));
        row.put("operator", defaultIfBlank(operator, "系统"));
        row.put("time", DATE_TIME_FMT.format(time));
        row.put("action", defaultIfBlank(action, "查看详情"));
        row.put("_sortTs", time);
        rows.add(row);
    }

    private List<TrendBucket> buildTrendBuckets(String trendType) {
        List<TrendBucket> buckets = new ArrayList<>();
        int year = LocalDate.now().getYear();

        if ("year".equals(trendType)) {
            for (int y = year - 4; y <= year; y++) {
                LocalDateTime start = LocalDate.of(y, 1, 1).atStartOfDay();
                buckets.add(new TrendBucket(String.valueOf(y), start, start.plusYears(1)));
            }
            return buckets;
        }

        if ("quarter".equals(trendType)) {
            for (int quarter = 1; quarter <= 4; quarter++) {
                int firstMonth = (quarter - 1) * 3 + 1;
                LocalDateTime start = LocalDate.of(year, firstMonth, 1).atStartOfDay();
                buckets.add(new TrendBucket("Q" + quarter, start, start.plusMonths(3)));
            }
            return buckets;
        }

        for (int month = 1; month <= 12; month++) {
            LocalDateTime start = LocalDate.of(year, month, 1).atStartOfDay();
            buckets.add(new TrendBucket(month + "月", start, start.plusMonths(1)));
        }
        return buckets;
    }

    private String projectTimelineStatus(String status) {
        return switch (normalizeStatus(status)) {
            case "completed", "archived" -> "completed";
            case "rejected", "terminated" -> "rejected";
            case "pending", "applying", "reviewing", "ethics_pending" -> "pending";
            default -> "processing";
        };
    }

    private String fundTimelineStatus(String status) {
        return switch (normalizeStatus(status)) {
            case "approved", "paid" -> "completed";
            case "rejected" -> "rejected";
            case "pending", "reviewing" -> "pending";
            default -> "processing";
        };
    }

    private String achievementTimelineStatus(String status) {
        return switch (normalizeStatus(status)) {
            case "approved", "archived" -> "completed";
            case "rejected" -> "rejected";
            case "pending", "reviewing" -> "pending";
            default -> "processing";
        };
    }

    private String ethicsTimelineStatus(String status) {
        return switch (normalizeStatus(status)) {
            case "approved" -> "completed";
            case "rejected" -> "rejected";
            case "pending", "prechecked", "reviewing", "waiting", "revision" -> "pending";
            default -> "processing";
        };
    }

    private String projectStatusText(Object status) {
        return switch (normalizeStatus(status)) {
            case "draft" -> "草稿";
            case "applying", "pending" -> "待审核";
            case "reviewing" -> "审核中";
            case "processing" -> "进行中";
            case "midterm" -> "中期检查";
            case "finishing" -> "结题中";
            case "completed" -> "已结题";
            case "archived" -> "已归档";
            case "terminated" -> "已终止";
            case "rejected" -> "已驳回";
            case "ethics_pending" -> "待伦理";
            default -> "处理中";
        };
    }

    private String fundStatusText(Object status) {
        return switch (normalizeStatus(status)) {
            case "draft" -> "草稿";
            case "pending" -> "待审核";
            case "reviewing" -> "审核中";
            case "approved" -> "已通过";
            case "paid" -> "已支付";
            case "rejected" -> "已驳回";
            default -> "处理中";
        };
    }

    private String budgetAdjustmentTypeText(String adjustType) {
        return switch (normalizeStatus(adjustType)) {
            case "increase" -> "预算调增";
            case "decrease" -> "预算调减";
            case "transfer" -> "科目调剂";
            default -> StringUtils.hasText(adjustType) ? adjustType : "预算调整";
        };
    }

    private String formatAmount(BigDecimal value) {
        BigDecimal amount = defaultDecimal(value);
        if (amount.compareTo(BigDecimal.ZERO) == 0) {
            return "0";
        }
        return amount.stripTrailingZeros().toPlainString();
    }

    private String achievementStatusText(Object status) {
        return switch (normalizeStatus(status)) {
            case "draft" -> "草稿";
            case "pending" -> "待审核";
            case "reviewing" -> "审核中";
            case "approved" -> "已通过";
            case "archived" -> "已归档";
            case "rejected" -> "已驳回";
            default -> "处理中";
        };
    }

    private String ethicsStatusText(Object status) {
        return switch (normalizeStatus(status)) {
            case "draft" -> "草稿";
            case "pending" -> "待审核";
            case "prechecked" -> "预审通过";
            case "reviewing" -> "评审中";
            case "waiting" -> "待决议";
            case "revision" -> "需修改";
            case "approved" -> "已通过";
            case "rejected" -> "已驳回";
            default -> "处理中";
        };
    }

    private String achievementTypeText(String type) {
        return switch (normalizeStatus(type)) {
            case "paper", "thesis", "article" -> "论文";
            case "patent" -> "专利";
            case "book", "monograph" -> "著作";
            case "award" -> "获奖";
            case "transform", "transformation" -> "成果转化";
            default -> StringUtils.hasText(type) ? type : "其他";
        };
    }

    private String projectStatusBucket(String status) {
        return switch (normalizeStatus(status)) {
            case "draft", "applying", "pending", "reviewing", "ethics_pending", "revise" -> "立项";
            case "processing", "suspended" -> "在研";
            case "midterm" -> "中期检查";
            case "finishing", "completed" -> "结题";
            case "archived", "terminated", "rejected" -> "归档";
            default -> "立项";
        };
    }

    private Map<String, Object> toDeptDetailRow(DeptMetric metric) {
        BigDecimal usageRate = BigDecimal.ZERO;
        if (metric.totalFund.compareTo(BigDecimal.ZERO) > 0) {
            usageRate = metric.usedFund.multiply(BigDecimal.valueOf(100))
                    .divide(metric.totalFund, 2, RoundingMode.HALF_UP);
        }
        if (usageRate.compareTo(BigDecimal.valueOf(100)) > 0) {
            usageRate = BigDecimal.valueOf(100);
        }
        BigDecimal avgFund = metric.researchers <= 0
                ? BigDecimal.ZERO
                : metric.totalFund.divide(BigDecimal.valueOf(metric.researchers), 2, RoundingMode.HALF_UP);

        Map<String, Object> row = new LinkedHashMap<>();
        row.put("dept", metric.dept);
        row.put("projects", metric.activeProjects);
        row.put("totalFund", toAmount(metric.totalFund));
        row.put("usedFund", toAmount(metric.usedFund));
        row.put("usageRate", usageRate.setScale(2, RoundingMode.HALF_UP).doubleValue());
        row.put("achievements", metric.achievements);
        row.put("researchers", metric.researchers);
        row.put("avgFund", toAmount(avgFund));
        return row;
    }

    private Map<String, Object> seriesItem(String name, List<Integer> data) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("name", name);
        row.put("data", data);
        return row;
    }

    private Map<String, Object> buildDistributionItem(String name, int value) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("name", name);
        map.put("value", value);
        return map;
    }

    private Long asLongValue(Object value) {
        if (value == null) {
            return 0L;
        }
        try {
            return Math.round(Double.parseDouble(String.valueOf(value)));
        } catch (NumberFormatException ex) {
            return 0L;
        }
    }

    private LocalDateTime parseDateStart(String dateText) {
        try {
            if (!StringUtils.hasText(dateText)) {
                return null;
            }
            return LocalDate.parse(dateText.trim()).atStartOfDay();
        } catch (Exception ex) {
            return null;
        }
    }

    private LocalDateTime parseDateEndExclusive(String dateText) {
        try {
            if (!StringUtils.hasText(dateText)) {
                return null;
            }
            return LocalDate.parse(dateText.trim()).plusDays(1).atStartOfDay();
        } catch (Exception ex) {
            return null;
        }
    }

    private String trimToNull(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        return value.trim();
    }

    private String normalizeStatus(Object status) {
        if (status == null) {
            return "";
        }
        return String.valueOf(status).trim().toLowerCase(Locale.ROOT);
    }

    private String normalizeDepartment(String department) {
        return StringUtils.hasText(department) ? department.trim() : "未分配科室";
    }

    private BigDecimal resolveProjectBudget(ProjProject project) {
        if (project == null) {
            return BigDecimal.ZERO;
        }
        BigDecimal approvedBudget = defaultDecimal(project.getApprovedBudget());
        if (approvedBudget.compareTo(BigDecimal.ZERO) > 0) {
            return approvedBudget;
        }
        return defaultDecimal(project.getBudget());
    }

    private BigDecimal defaultDecimal(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private LocalDateTime toDateTime(LocalDate date) {
        return date == null ? null : date.atStartOfDay();
    }

    private boolean isInMonth(LocalDateTime value, YearMonth month) {
        return value != null && month.equals(YearMonth.from(value));
    }

    private boolean isBetween(LocalDateTime value, LocalDateTime start, LocalDateTime end) {
        return value != null && !value.isBefore(start) && value.isBefore(end);
    }

    private boolean containsIgnoreCase(Object source, String keywordLowerCase) {
        if (source == null || !StringUtils.hasText(keywordLowerCase)) {
            return false;
        }
        return String.valueOf(source).toLowerCase(Locale.ROOT).contains(keywordLowerCase);
    }

    private String defaultIfBlank(String value, String fallback) {
        return StringUtils.hasText(value) ? value : fallback;
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (StringUtils.hasText(value)) {
                return value;
            }
        }
        return "";
    }

    @SafeVarargs
    private static <T> T firstNonNull(T... values) {
        for (T value : values) {
            if (value != null) {
                return value;
            }
        }
        return null;
    }

    private LocalDateTime asDateTime(Object value) {
        if (value instanceof LocalDateTime dateTime) {
            return dateTime;
        }
        return LocalDateTime.MIN;
    }

    private Long combineId(Long prefix, Long id) {
        long safePrefix = prefix == null ? 0L : prefix;
        long safeId = id == null ? 0L : id;
        return safePrefix * 1_000_000_000L + safeId;
    }

    private int calcTrend(long current, long previous) {
        if (previous <= 0) {
            return current > 0 ? 100 : 0;
        }
        return (int) Math.round((current - previous) * 100.0 / previous);
    }

    private int calcTrend(BigDecimal current, BigDecimal previous) {
        BigDecimal safeCurrent = defaultDecimal(current);
        BigDecimal safePrevious = defaultDecimal(previous);
        if (safePrevious.compareTo(BigDecimal.ZERO) <= 0) {
            return safeCurrent.compareTo(BigDecimal.ZERO) > 0 ? 100 : 0;
        }
        return safeCurrent.subtract(safePrevious)
                .multiply(BigDecimal.valueOf(100))
                .divide(safePrevious, 0, RoundingMode.HALF_UP)
                .intValue();
    }

    private double toAmount(BigDecimal value) {
        return defaultDecimal(value).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    private String safeCsv(Object value) {
        if (value == null) {
            return "";
        }
        String text = String.valueOf(value);
        if (text.contains(",") || text.contains("\"") || text.contains("\n")) {
            return "\"" + text.replace("\"", "\"\"") + "\"";
        }
        return text;
    }

    private static final class DeptMetric {
        private final String dept;
        private int totalProjects;
        private int activeProjects;
        private BigDecimal totalFund = BigDecimal.ZERO;
        private BigDecimal usedFund = BigDecimal.ZERO;
        private int achievements;
        private int researchers;
        private final Map<String, Integer> statusCounter = new LinkedHashMap<>();

        private DeptMetric(String dept) {
            this.dept = dept;
        }
    }

    private record TrendBucket(String label, LocalDateTime start, LocalDateTime end) {
    }
}
