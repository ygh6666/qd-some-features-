package com.yiyuankeyan.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yiyuankeyan.domain.entity.*;
import com.yiyuankeyan.exception.BizException;
import com.yiyuankeyan.repository.*;
import com.yiyuankeyan.service.FundService;
import com.yiyuankeyan.service.SystemLogService;
import com.yiyuankeyan.service.support.RoleDataScopeService;
import com.yiyuankeyan.utils.CurrentUserUtils;
import com.yiyuankeyan.utils.ServiceValueParser;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayOutputStream;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class FundServiceImpl implements FundService {

    private static final String ROLE_FINANCE_STAFF = "finance_staff";
    private static final String ROLE_DEPARTMENT_HEAD = "department_head";
    private static final BigDecimal ZERO = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
    private static final TypeReference<List<Map<String, Object>>> LIST_MAP_TYPE = new TypeReference<>() {};
    private static final Set<String> FUND_DATA_READ_ROLES = Set.of("admin", "research_manager", ROLE_FINANCE_STAFF, ROLE_DEPARTMENT_HEAD, "researcher");
    private static final Set<String> FUND_SUBMIT_ROLES = Set.of(ROLE_FINANCE_STAFF, "researcher");
    private static final Set<String> REIMBURSEMENT_SUBMIT_ROLES = Set.of("researcher");
    private static final Set<String> FUND_REVIEW_ROLES = Set.of(ROLE_FINANCE_STAFF, ROLE_DEPARTMENT_HEAD);
    private static final Set<String> FUND_FINAL_REVIEW_ROLES = Set.of(ROLE_FINANCE_STAFF);
    private static final Set<String> BUDGET_GATE_ALLOWED_PROJECT_STATUS = Set.of(
            "pending", "reviewing", "ethics_pending", "processing", "midterm", "finishing"
    );
    private static final Set<String> FUND_EXEC_GATE_ALLOWED_PROJECT_STATUS = Set.of("processing", "midterm", "finishing");

    private final FundBudgetRepository fundBudgetRepository;
    private final FundBudgetItemRepository fundBudgetItemRepository;
    private final FundBudgetAdjustmentRepository fundBudgetAdjustmentRepository;
    private final FundArrivalRepository fundArrivalRepository;
    private final FundReimbursementRepository fundReimbursementRepository;
    private final FundReimbursementItemRepository fundReimbursementItemRepository;
    private final FundReimbursementAttachmentRepository fundReimbursementAttachmentRepository;
    private final FundWarningRepository fundWarningRepository;
    private final FundWarningRuleRepository fundWarningRuleRepository;
    private final ProjProjectRepository projProjectRepository;
    private final ProjProjectReviewRepository projProjectReviewRepository;
    private final SysDictTypeRepository sysDictTypeRepository;
    private final SysDictDataRepository sysDictDataRepository;
    private final SysUserRepository sysUserRepository;
    private final SystemLogService systemLogService;
    private final RoleDataScopeService roleDataScopeService;
    private final ObjectMapper objectMapper;

    @Value("${fund.storage-path:uploads/fund}")
    private String fundStoragePath;

    @Override
    public Map<String, Object> getFundOverview(Map<String, String> queryParams) {
        assertFundReadPermission();
        List<ProjProject> projects = projProjectRepository.findAll().stream()
                .filter(this::canReadProject)
                .toList();
        BigDecimal totalBudget = ZERO;
        BigDecimal totalArrival = ZERO;
        BigDecimal totalExpense = ZERO;

        for (ProjProject project : projects) {
            totalBudget = totalBudget.add(resolveProjectBudget(project));
            totalArrival = totalArrival.add(resolveProjectArrival(project));
            totalExpense = totalExpense.add(resolveProjectExpense(project));
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("totalBudget", totalBudget);
        data.put("totalArrival", totalArrival);
        data.put("totalExpense", totalExpense);
        data.put("totalBalance", totalBudget.subtract(totalExpense));
        data.put("budgetUsageRate", calcRate(totalExpense, totalBudget));
        data.put("projectCount", projects.size());
        long warningCount = fundWarningRepository.findAllByOrderByIdDesc().stream()
                .filter(item -> "pending".equals(item.getStatus()))
                .filter(this::canReadWarning)
                .count();
        data.put("warningCount", warningCount);
        return data;
    }

    @Override
    public Map<String, Object> getFundTrend(Map<String, String> queryParams) {
        assertFundReadPermission();
        Set<Long> readableProjectIds = projProjectRepository.findAll().stream()
                .filter(this::canReadProject)
                .map(ProjProject::getId)
                .collect(Collectors.toSet());
        List<TrendBucket> buckets = buildTrendBuckets(queryParams.get("type"));
        List<String> labels = buckets.stream().map(bucket -> bucket.label).toList();
        List<BigDecimal> budget = new ArrayList<>(Collections.nCopies(buckets.size(), ZERO));
        List<BigDecimal> arrival = new ArrayList<>(Collections.nCopies(buckets.size(), ZERO));
        List<BigDecimal> expense = new ArrayList<>(Collections.nCopies(buckets.size(), ZERO));

        List<FundBudget> budgets = fundBudgetRepository.findAll().stream()
                .filter(item -> readableProjectIds.contains(item.getProjectId()))
                .filter(item -> isApprovedBudgetStatus(item.getStatus()))
                .toList();
        List<FundArrival> arrivals = fundArrivalRepository.findAll().stream()
                .filter(item -> readableProjectIds.contains(item.getProjectId()))
                .toList();
        List<FundReimbursement> reimbursements = fundReimbursementRepository.findAll().stream()
                .filter(item -> readableProjectIds.contains(item.getProjectId()))
                .toList();

        for (FundBudget fundBudget : budgets) {
            LocalDate anchorDate = resolveBudgetDate(fundBudget);
            TrendBucket bucket = findTrendBucket(buckets, anchorDate);
            if (bucket == null) {
                continue;
            }
            budget.set(bucket.index, budget.get(bucket.index).add(defaultDecimal(fundBudget.getTotalBudget())));
        }

        for (FundArrival fundArrival : arrivals) {
            if (!isConfirmedArrivalStatus(fundArrival.getStatus())) {
                continue;
            }
            LocalDate anchorDate = resolveArrivalDate(fundArrival);
            TrendBucket bucket = findTrendBucket(buckets, anchorDate);
            if (bucket == null) {
                continue;
            }
            arrival.set(bucket.index, arrival.get(bucket.index).add(effectiveConfirmedAmount(fundArrival)));
        }

        for (FundReimbursement reimbursement : reimbursements) {
            if (!isApprovedReimbursementStatus(reimbursement.getStatus())) {
                continue;
            }
            LocalDate anchorDate = resolveReimbursementDate(reimbursement);
            TrendBucket bucket = findTrendBucket(buckets, anchorDate);
            if (bucket == null) {
                continue;
            }
            expense.set(bucket.index, expense.get(bucket.index).add(defaultDecimal(reimbursement.getAmount())));
        }

        Map<String, Object> map = new LinkedHashMap<>();
        map.put("months", labels);
        map.put("budget", budget);
        map.put("arrival", arrival);
        map.put("expense", expense);
        return map;
    }

    @Override
    public List<Map<String, Object>> getFundByDepartment(Map<String, String> queryParams) {
        assertFundReadPermission();
        Integer year = parseNullableInt(queryParams.get("year"));
        String keyword = trimToNull(queryParams.get("keyword"));
        String departmentFilter = trimToNull(queryParams.get("department"));

        List<ProjProject> projects = projProjectRepository.findAll(Sort.by(Sort.Direction.DESC, "id")).stream()
                .filter(this::canReadProject)
                .filter(project -> !StringUtils.hasText(departmentFilter) || departmentFilter.equals(project.getDepartment()))
                .filter(project -> year == null || year.equals(resolveProjectYear(project)))
                .filter(project -> !StringUtils.hasText(keyword)
                        || containsIgnoreCase(project.getName(), keyword)
                        || containsIgnoreCase(project.getCode(), keyword)
                        || containsIgnoreCase(project.getLeader(), keyword)
                        || containsIgnoreCase(project.getDepartment(), keyword))
                .toList();
        if (projects.isEmpty()) {
            return Collections.emptyList();
        }

        Map<String, List<ProjProject>> grouped = projects.stream()
                .collect(Collectors.groupingBy(project -> defaultIfBlank(project.getDepartment(), "Unassigned"),
                        LinkedHashMap::new, Collectors.toList()));

        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<String, List<ProjProject>> entry : grouped.entrySet()) {
            String department = entry.getKey();
            List<ProjProject> deptProjects = entry.getValue();
            Set<Long> projectIds = deptProjects.stream().map(ProjProject::getId).collect(Collectors.toSet());

            BigDecimal totalBudget = ZERO;
            BigDecimal totalArrival = ZERO;
            BigDecimal totalExpense = ZERO;

            List<Map<String, Object>> projectRows = new ArrayList<>();
            for (ProjProject project : deptProjects) {
                BigDecimal budget = resolveProjectBudget(project);
                BigDecimal arrival = resolveProjectArrival(project);
                BigDecimal expense = resolveProjectExpense(project);
                totalBudget = totalBudget.add(budget);
                totalArrival = totalArrival.add(arrival);
                totalExpense = totalExpense.add(expense);

                Map<String, Object> row = new LinkedHashMap<>();
                row.put("id", project.getId());
                row.put("projectName", project.getName());
                row.put("leader", project.getLeader());
                row.put("budget", budget);
                row.put("arrival", arrival);
                row.put("expense", expense);
                row.put("usageRate", calcRate(expense, budget));
                row.put("projectType", project.getType());
                row.put("projectTypeName", project.getType());
                projectRows.add(row);
            }

            Map<String, BigDecimal> categoryAmount = new LinkedHashMap<>();
            for (FundReimbursement reimbursement : fundReimbursementRepository.findAll()) {
                if (!isApprovedReimbursementStatus(reimbursement.getStatus())) {
                    continue;
                }
                if (!projectIds.contains(reimbursement.getProjectId())) {
                    continue;
                }
                String category = defaultIfBlank(normalizeExpenseCategory(reimbursement.getCategory()), "other");
                categoryAmount.put(category, defaultDecimal(categoryAmount.get(category))
                        .add(defaultDecimal(reimbursement.getAmount())));
            }

            List<Map<String, Object>> categories = new ArrayList<>();
            for (Map.Entry<String, BigDecimal> item : categoryAmount.entrySet()) {
                String categoryValue = item.getKey();
                Map<String, Object> category = new LinkedHashMap<>();
                category.put("category", getExpenseCategoryLabel(categoryValue));
                category.put("categoryValue", categoryValue);
                category.put("amount", item.getValue());
                category.put("percentage", calcRate(item.getValue(), totalExpense));
                categories.add(category);
            }

            Map<String, Object> trendData = buildDepartmentTrendData(projectIds);

            Map<String, Object> map = new LinkedHashMap<>();
            map.put("department", department);
            map.put("projectCount", deptProjects.size());
            map.put("budget", totalBudget);
            map.put("totalBudget", totalBudget);
            map.put("arrival", totalArrival);
            map.put("totalArrival", totalArrival);
            map.put("expense", totalExpense);
            map.put("totalExpense", totalExpense);
            map.put("balance", totalBudget.subtract(totalExpense));
            map.put("usageRate", calcRate(totalExpense, totalBudget));
            map.put("projects", projectRows);
            map.put("expenseCategories", categories);
            map.put("trendData", trendData);
            result.add(map);
        }

        result.sort((a, b) -> defaultDecimal((BigDecimal) b.get("totalBudget"))
                .compareTo(defaultDecimal((BigDecimal) a.get("totalBudget"))));
        return result;
    }

    @Override
    public List<Map<String, Object>> getFundByProjectType(Map<String, String> queryParams) {
        assertFundReadPermission();
        Integer year = parseNullableInt(queryParams.get("year"));
        String keyword = trimToNull(queryParams.get("keyword"));
        String departmentFilter = trimToNull(queryParams.get("department"));

        List<ProjProject> projects = projProjectRepository.findAll(Sort.by(Sort.Direction.DESC, "id")).stream()
                .filter(this::canReadProject)
                .filter(project -> !StringUtils.hasText(departmentFilter) || departmentFilter.equals(project.getDepartment()))
                .filter(project -> year == null || year.equals(resolveProjectYear(project)))
                .filter(project -> !StringUtils.hasText(keyword)
                        || containsIgnoreCase(project.getName(), keyword)
                        || containsIgnoreCase(project.getCode(), keyword)
                        || containsIgnoreCase(project.getLeader(), keyword))
                .toList();
        Map<String, List<ProjProject>> grouped = projects.stream()
                .collect(Collectors.groupingBy(project -> defaultIfBlank(project.getType(), "other"),
                        LinkedHashMap::new, Collectors.toList()));

        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<String, List<ProjProject>> entry : grouped.entrySet()) {
            BigDecimal budget = ZERO;
            BigDecimal arrival = ZERO;
            BigDecimal expense = ZERO;
            for (ProjProject project : entry.getValue()) {
                budget = budget.add(resolveProjectBudget(project));
                arrival = arrival.add(resolveProjectArrival(project));
                expense = expense.add(resolveProjectExpense(project));
            }

            Map<String, Object> map = new LinkedHashMap<>();
            map.put("type", entry.getKey());
            map.put("label", entry.getKey());
            map.put("count", entry.getValue().size());
            map.put("budget", budget);
            map.put("arrival", arrival);
            map.put("expense", expense);
            map.put("usageRate", calcRate(expense, budget));
            result.add(map);
        }
        result.sort((a, b) -> defaultDecimal((BigDecimal) b.get("budget"))
                .compareTo(defaultDecimal((BigDecimal) a.get("budget"))));
        return result;
    }

    @Override
    public List<Map<String, Object>> getFundByProjectLevel(Map<String, String> queryParams) {
        assertFundReadPermission();
        Integer year = parseNullableInt(queryParams.get("year"));
        String keyword = trimToNull(queryParams.get("keyword"));
        String departmentFilter = trimToNull(queryParams.get("department"));

        List<ProjProject> projects = projProjectRepository.findAll(Sort.by(Sort.Direction.DESC, "id")).stream()
                .filter(this::canReadProject)
                .filter(project -> !StringUtils.hasText(departmentFilter) || departmentFilter.equals(project.getDepartment()))
                .filter(project -> year == null || year.equals(resolveProjectYear(project)))
                .filter(project -> !StringUtils.hasText(keyword)
                        || containsIgnoreCase(project.getName(), keyword)
                        || containsIgnoreCase(project.getCode(), keyword)
                        || containsIgnoreCase(project.getLeader(), keyword))
                .toList();

        Map<String, List<ProjProject>> grouped = projects.stream()
                .collect(Collectors.groupingBy(project -> defaultIfBlank(project.getLevel(), "other"),
                        LinkedHashMap::new, Collectors.toList()));

        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<String, List<ProjProject>> entry : grouped.entrySet()) {
            BigDecimal budget = ZERO;
            BigDecimal arrival = ZERO;
            BigDecimal expense = ZERO;
            for (ProjProject project : entry.getValue()) {
                budget = budget.add(resolveProjectBudget(project));
                arrival = arrival.add(resolveProjectArrival(project));
                expense = expense.add(resolveProjectExpense(project));
            }

            String level = entry.getKey();
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("level", level);
            map.put("levelName", getProjectLevelLabel(level));
            map.put("label", getProjectLevelLabel(level));
            map.put("count", entry.getValue().size());
            map.put("budget", budget);
            map.put("arrival", arrival);
            map.put("expense", expense);
            map.put("usageRate", calcRate(expense, budget));
            result.add(map);
        }
        result.sort((a, b) -> defaultDecimal((BigDecimal) b.get("budget"))
                .compareTo(defaultDecimal((BigDecimal) a.get("budget"))));
        return result;
    }

    @Override
    public Map<String, Object> listBudget(Map<String, String> queryParams) {
        assertFundReadPermission();
        bootstrapBudgetsFromProjectsIfEmpty();

        int page = parseInt(queryParams.get("page"), 1);
        int pageSize = parseInt(queryParams.get("pageSize"), 10);
        Long projectId = asLong(queryParams.get("projectId"));
        String keyword = trimToNull(queryParams.get("keyword"));
        String department = trimToNull(queryParams.get("department"));
        String status = trimToNull(queryParams.get("status"));
        Integer year = parseNullableInt(queryParams.get("year"));

        boolean financeReviewer = FUND_FINAL_REVIEW_ROLES.contains(currentRole());
        List<FundBudget> filtered = new ArrayList<>();
        Map<Long, Boolean> adjustmentReviewFlagMap = new HashMap<>();

        for (FundBudget item : fundBudgetRepository.findAllByOrderByIdDesc()) {
            if (!canReadBudget(item)) {
                continue;
            }
            boolean adjustmentReviewPending = financeReviewer && hasPendingBudgetAdjustments(item.getId())
                    && "approved".equals(defaultIfBlank(trimToNull(item.getStatus()), "draft"));
            ProjProject project = projProjectRepository.findById(item.getProjectId()).orElse(null);
            String projectNameForMatch = project == null ? item.getProjectName() : project.getName();
            String projectCodeForMatch = project == null ? item.getProjectCode() : project.getCode();
            String departmentForMatch = project == null ? item.getDepartment() : project.getDepartment();
            String leaderForMatch = project == null ? item.getLeader() : project.getLeader();
            Integer yearForMatch = item.getYear() != null ? item.getYear() : resolveProjectYear(project);
            String displayStatus = resolveBudgetReviewStatus(item, adjustmentReviewPending);

            if (projectId != null && !Objects.equals(item.getProjectId(), projectId)) {
                continue;
            }
            if (StringUtils.hasText(keyword)
                    && !containsIgnoreCase(projectNameForMatch, keyword)
                    && !containsIgnoreCase(projectCodeForMatch, keyword)
                    && !containsIgnoreCase(leaderForMatch, keyword)) {
                continue;
            }
            if (StringUtils.hasText(department) && !department.equals(departmentForMatch)) {
                continue;
            }
            if (StringUtils.hasText(status) && !status.equals(displayStatus)) {
                continue;
            }
            if (year != null && !year.equals(yearForMatch)) {
                continue;
            }

            filtered.add(item);
            adjustmentReviewFlagMap.put(item.getId(), adjustmentReviewPending);
        }

        List<Map<String, Object>> rows = slice(filtered, page, pageSize).stream()
                .map(budget -> toBudgetListMap(budget, Boolean.TRUE.equals(adjustmentReviewFlagMap.get(budget.getId()))))
                .toList();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("list", rows);
        result.put("total", filtered.size());
        result.put("page", page);
        result.put("pageSize", pageSize);
        return result;
    }

    @Override
    public Map<String, Object> listBudgetReview(Map<String, String> queryParams) {
        assertFundReviewPermission("budget review list");
        bootstrapBudgetsFromProjectsIfEmpty();

        int page = parseInt(queryParams.get("page"), 1);
        int pageSize = parseInt(queryParams.get("pageSize"), 10);
        Long projectId = asLong(queryParams.get("projectId"));
        String keyword = trimToNull(queryParams.get("keyword"));
        String department = trimToNull(queryParams.get("department"));
        String status = trimToNull(queryParams.get("status"));
        Integer year = parseNullableInt(queryParams.get("year"));

        boolean financeReviewer = FUND_FINAL_REVIEW_ROLES.contains(currentRole());
        List<FundBudget> filtered = new ArrayList<>();
        Map<Long, Boolean> adjustmentReviewFlagMap = new HashMap<>();
        Map<Long, LocalDateTime> reviewSortTimeMap = new HashMap<>();

        for (FundBudget item : fundBudgetRepository.findAllByOrderByIdDesc()) {
            if (!canReadBudget(item)) {
                continue;
            }
            boolean adjustmentReviewPending = financeReviewer && hasPendingBudgetAdjustments(item.getId())
                    && "approved".equals(defaultIfBlank(trimToNull(item.getStatus()), "draft"));
            ProjProject project = projProjectRepository.findById(item.getProjectId()).orElse(null);
            String projectNameForMatch = project == null ? item.getProjectName() : project.getName();
            String projectCodeForMatch = project == null ? item.getProjectCode() : project.getCode();
            String departmentForMatch = project == null ? item.getDepartment() : project.getDepartment();
            String leaderForMatch = project == null ? item.getLeader() : project.getLeader();
            Integer yearForMatch = item.getYear() != null ? item.getYear() : resolveProjectYear(project);
            String reviewStatus = resolveBudgetReviewStatus(item, adjustmentReviewPending);

            if (projectId != null && !Objects.equals(item.getProjectId(), projectId)) {
                continue;
            }
            if (StringUtils.hasText(keyword)
                    && !containsIgnoreCase(projectNameForMatch, keyword)
                    && !containsIgnoreCase(projectCodeForMatch, keyword)
                    && !containsIgnoreCase(leaderForMatch, keyword)) {
                continue;
            }
            if (StringUtils.hasText(department) && !department.equals(departmentForMatch)) {
                continue;
            }
            if (StringUtils.hasText(status)) {
                if (!status.equals(reviewStatus)) {
                    continue;
                }
            } else if (!"pending".equals(reviewStatus) && !"reviewing".equals(reviewStatus)) {
                continue;
            }
            if (year != null && !year.equals(yearForMatch)) {
                continue;
            }

            filtered.add(item);
            adjustmentReviewFlagMap.put(item.getId(), adjustmentReviewPending);
            reviewSortTimeMap.put(item.getId(), resolveBudgetReviewSortTime(item, adjustmentReviewPending));
        }

        filtered.sort((left, right) -> {
            LocalDateTime leftTime = reviewSortTimeMap.get(left.getId());
            LocalDateTime rightTime = reviewSortTimeMap.get(right.getId());
            if (leftTime == null && rightTime == null) {
                return Long.compare(right.getId() == null ? 0L : right.getId(), left.getId() == null ? 0L : left.getId());
            }
            if (leftTime == null) {
                return 1;
            }
            if (rightTime == null) {
                return -1;
            }
            int compare = rightTime.compareTo(leftTime);
            if (compare != 0) {
                return compare;
            }
            return Long.compare(right.getId() == null ? 0L : right.getId(), left.getId() == null ? 0L : left.getId());
        });

        List<Map<String, Object>> rows = slice(filtered, page, pageSize).stream()
                .map(budget -> toBudgetListMap(budget, Boolean.TRUE.equals(adjustmentReviewFlagMap.get(budget.getId()))))
                .toList();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("list", rows);
        result.put("total", filtered.size());
        result.put("page", page);
        result.put("pageSize", pageSize);
        return result;
    }

    @Override
    public Map<String, Object> getBudgetDetail(Long id) {
        FundBudget budget = getBudgetOrThrow(id);
        Map<String, Object> map = toBudgetDetailMap(budget);
        map.put("items", getBudgetItems(id));
        map.put("adjustments", getBudgetAdjustments(id));
        return map;
    }

    @Override
    public Map<String, Object> getBudgetReviewDetail(Long id) {
        assertFundReviewPermission("budget review detail");
        FundBudget budget = getBudgetOrThrow(id);
        ProjProject project = getProjectOrThrow(budget.getProjectId());
        assertProjectReviewPermission(project, "budget review detail");
        Map<String, Object> detail = getBudgetDetail(id);
        boolean adjustmentReviewPending = FUND_FINAL_REVIEW_ROLES.contains(currentRole())
                && hasPendingBudgetAdjustments(id)
                && "approved".equals(defaultIfBlank(trimToNull(budget.getStatus()), "draft"));
        detail.put("reviewMode", adjustmentReviewPending ? "adjustment" : "budget");
        detail.put("adjustmentPendingCount", countPendingBudgetAdjustments(id));
        if (adjustmentReviewPending) {
            detail.put("budgetStatus", budget.getStatus());
            detail.put("status", "pending");
        }
        return detail;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> createBudget(Map<String, Object> payload, String ip) {
        assertFundSubmitPermission("budget");
        Long projectId = asLong(payload.get("projectId"));
        if (projectId == null) {
            throw new BizException(400, "projectId is required");
        }
        ProjProject project = getProjectOrThrow(projectId);
        assertProjectManagePermission(project);
        assertProjectBudgetStageGate(project, "create budget");

        FundBudget budget = new FundBudget();
        fillBudgetFromPayload(budget, payload, project);
        if ("approved".equals(budget.getStatus()) && !FUND_FINAL_REVIEW_ROLES.contains(currentRole())) {
            budget.setStatus("pending");
        }
        budget.setCreatedBy(currentUsername());
        budget.setUpdatedBy(currentUsername());
        FundBudget saved = fundBudgetRepository.save(budget);

        replaceBudgetItems(saved.getId(), payload.get("items"));
        refreshBudgetUsedAmount(saved, project);
        saved = fundBudgetRepository.save(saved);

        if ("approved".equals(saved.getStatus())) {
            applyBudgetToProject(saved, project);
            promoteProjectToProcessingWhenReady(project);
        }
        refreshWarningsForProject(saved.getProjectId());

        systemLogService.recordOper("fund", "budget-create", "新增预算", 1,
                String.valueOf(payload), "{\"id\":" + saved.getId() + "}", ip);
        return getBudgetDetail(saved.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> updateBudget(Long id, Map<String, Object> payload, String ip) {
        assertFundSubmitPermission("budget");
        FundBudget budget = getBudgetOrThrow(id);
        Long projectId = asLong(payload.get("projectId"));
        if (projectId == null) {
            projectId = budget.getProjectId();
        }
        ProjProject project = getProjectOrThrow(projectId);
        assertProjectManagePermission(project);

        fillBudgetFromPayload(budget, payload, project);
        if ("approved".equals(budget.getStatus()) && !FUND_FINAL_REVIEW_ROLES.contains(currentRole())) {
            budget.setStatus("pending");
        }
        budget.setUpdatedBy(currentUsername());
        FundBudget saved = fundBudgetRepository.save(budget);

        if (payload.containsKey("items")) {
            replaceBudgetItems(saved.getId(), payload.get("items"));
        }
        refreshBudgetUsedAmount(saved, project);
        saved = fundBudgetRepository.save(saved);

        if ("approved".equals(saved.getStatus())) {
            applyBudgetToProject(saved, project);
            promoteProjectToProcessingWhenReady(project);
        }
        refreshWarningsForProject(saved.getProjectId());

        systemLogService.recordOper("fund", "budget-update", "修改预算", 1,
                String.valueOf(payload), "{\"id\":" + saved.getId() + "}", ip);
        return getBudgetDetail(saved.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBudget(Long id, String ip) {
        FundBudget budget = getBudgetOrThrow(id);
        ProjProject project = getProjectOrThrow(budget.getProjectId());
        assertProjectManagePermission(project);
        fundBudgetItemRepository.deleteByBudgetId(id);
        fundBudgetAdjustmentRepository.deleteAll(fundBudgetAdjustmentRepository.findByBudgetIdOrderByIdDesc(id));
        fundBudgetRepository.delete(budget);
        refreshWarningsForProject(budget.getProjectId());
        systemLogService.recordOper("fund", "budget-delete", "删除预算", 1,
                "{\"id\":" + id + "}", "{}", ip);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitBudget(Long id, String ip) {
        assertFundSubmitPermission("budget");
        FundBudget budget = getBudgetOrThrow(id);
        ProjProject project = getProjectOrThrow(budget.getProjectId());
        assertProjectManagePermission(project);
        assertProjectBudgetStageGate(project, "submit budget");
        budget.setStatus("pending");
        budget.setSubmitTime(LocalDateTime.now());
        budget.setUpdatedBy(currentUsername());
        fundBudgetRepository.save(budget);
        systemLogService.recordOper("fund", "budget-submit", "提交预算", 1,
                "{\"id\":" + id + "}", "{}", ip);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reviewBudget(Long id, Map<String, Object> payload, String ip) {
        assertFundReviewPermission("budget review");
        FundBudget budget = getBudgetOrThrow(id);
        ProjProject project = getProjectOrThrow(budget.getProjectId());
        assertProjectReviewPermission(project, "budget review");
        assertProjectBudgetStageGate(project, "review budget");
        if ("approved".equals(defaultIfBlank(trimToNull(budget.getStatus()), "draft"))
                && hasPendingBudgetAdjustments(id)) {
            reviewBudgetAdjustments(budget, project, payload, ip);
            return;
        }
        String result = trimToNull(asString(payload.get("result")));
        if (!StringUtils.hasText(result)) {
            result = trimToNull(asString(payload.get("status")));
        }
        if (!StringUtils.hasText(result)) {
            throw new BizException(400, "review result is required");
        }

        if ("approved".equals(result)) {
            String role = currentRole();
            String currentStatus = defaultIfBlank(budget.getStatus(), "draft");
            if ("department_head".equals(role)) {
                if (!"pending".equals(currentStatus)) {
                    throw new BizException(400, "Department head can only perform first review on pending budget");
                }
                budget.setStatus("reviewing");
            } else if (FUND_FINAL_REVIEW_ROLES.contains(role)) {
                budget.setStatus("approved");
            } else {
                throw new BizException(403, "Current role cannot approve budget");
            }
        } else if ("rejected".equals(result)) {
            budget.setStatus("rejected");
        } else {
            budget.setStatus(result);
        }
        budget.setReviewer(currentDisplayName());
        budget.setReviewTime(LocalDateTime.now());
        budget.setReviewComment(asString(payload.get("comment")));
        budget.setUpdatedBy(currentUsername());
        FundBudget saved = fundBudgetRepository.save(budget);

        if ("approved".equals(saved.getStatus())) {
            applyBudgetToProject(saved, project);
            promoteProjectToProcessingWhenReady(project);
        }
        refreshWarningsForProject(saved.getProjectId());

        systemLogService.recordOper("fund", "budget-review", "审核预算", 1,
                String.valueOf(payload), "{\"id\":" + id + "}", ip);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitBudgetReview(Long id, Map<String, Object> payload, String ip) {
        reviewBudget(id, payload, ip);
    }

    @Override
    public List<Map<String, Object>> getBudgetItems(Long budgetId) {
        getBudgetOrThrow(budgetId);
        return fundBudgetItemRepository.findByBudgetIdOrderBySortOrderAscIdAsc(budgetId).stream()
                .map(this::toBudgetItemMap)
                .toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> applyBudgetAdjustment(Map<String, Object> payload, String ip) {
        assertFundSubmitPermission("budget adjustment");
        Long budgetId = asLong(payload.get("budgetId"));
        if (budgetId == null) {
            throw new BizException(400, "budgetId is required");
        }
        FundBudget budget = getBudgetOrThrow(budgetId);
        ProjProject project = getProjectOrThrow(budget.getProjectId());
        assertProjectManagePermission(project);
        assertProjectFundGate(project, "apply budget adjustment", FUND_EXEC_GATE_ALLOWED_PROJECT_STATUS);
        if (!"approved".equals(defaultIfBlank(trimToNull(budget.getStatus()), "draft"))) {
            throw new BizException(400, "Only approved budget can submit adjustment request");
        }

        String adjustType = defaultIfBlank(asString(payload.get("adjustType")), "increase");
        BigDecimal amount = defaultDecimal(asDecimal(payload.get("amount")));
        if (amount.compareTo(ZERO) < 0) {
            amount = amount.abs();
        }
        if (amount.compareTo(ZERO) <= 0) {
            throw new BizException(400, "adjustment amount must be greater than 0");
        }
        String category = defaultIfBlank(normalizeExpenseCategory(asString(payload.get("category"))), "other");
        String targetCategory = normalizeExpenseCategory(asString(payload.get("targetCategory")));
        if ("transfer".equals(adjustType)) {
            if (!StringUtils.hasText(category) || !StringUtils.hasText(targetCategory)) {
                throw new BizException(400, "transfer adjustment requires source and target category");
            }
            if (category.equals(targetCategory)) {
                throw new BizException(400, "transfer source and target category cannot be same");
            }
        }

        FundBudgetAdjustment adjustment = new FundBudgetAdjustment();
        adjustment.setBudgetId(budgetId);
        adjustment.setAdjustType(adjustType);
        adjustment.setAmount(amount);
        adjustment.setCategory(category);
        adjustment.setTargetCategory(targetCategory);
        adjustment.setReason(asString(payload.get("reason")));
        adjustment.setApplicant(currentDisplayName());
        adjustment.setStatus("pending");
        FundBudgetAdjustment saved = fundBudgetAdjustmentRepository.save(adjustment);

        systemLogService.recordOper("fund", "budget-adjust", "申请预算调整", 1,
                String.valueOf(payload), "{\"id\":" + saved.getId() + "}", ip);
        return toBudgetAdjustmentMap(saved);
    }

    @Override
    public List<Map<String, Object>> getBudgetAdjustments(Long budgetId) {
        getBudgetOrThrow(budgetId);
        return fundBudgetAdjustmentRepository.findByBudgetIdOrderByIdDesc(budgetId).stream()
                .map(this::toBudgetAdjustmentMap)
                .toList();
    }

    @Override
    public Map<String, Object> listArrival(Map<String, String> queryParams) {
        assertFundReadPermission();
        int page = parseInt(queryParams.get("page"), 1);
        int pageSize = parseInt(queryParams.get("pageSize"), 10);
        String keyword = trimToNull(queryParams.get("keyword"));
        String department = trimToNull(queryParams.get("department"));
        String status = trimToNull(queryParams.get("status"));
        LocalDate startDate = asLocalDate(queryParams.get("startDate"));
        LocalDate endDate = asLocalDate(queryParams.get("endDate"));

        Stream<FundArrival> stream = fundArrivalRepository.findAllByOrderByIdDesc().stream()
                .filter(this::canReadArrival);
        if (StringUtils.hasText(keyword)) {
            stream = stream.filter(item -> containsIgnoreCase(item.getArrivalCode(), keyword)
                    || containsIgnoreCase(item.getProjectName(), keyword)
                    || containsIgnoreCase(item.getVoucherNo(), keyword)
                    || containsIgnoreCase(item.getPayerUnit(), keyword));
        }
        if (StringUtils.hasText(department)) {
            stream = stream.filter(item -> department.equals(item.getDepartment()));
        }
        if (StringUtils.hasText(status)) {
            stream = stream.filter(item -> status.equals(item.getStatus()));
        }
        if (startDate != null) {
            stream = stream.filter(item -> item.getArrivalDate() != null && !item.getArrivalDate().isBefore(startDate));
        }
        if (endDate != null) {
            stream = stream.filter(item -> item.getArrivalDate() != null && !item.getArrivalDate().isAfter(endDate));
        }

        List<FundArrival> filtered = stream.toList();
        List<Map<String, Object>> rows = slice(filtered, page, pageSize).stream()
                .map(this::toArrivalMap)
                .toList();

        BigDecimal totalAmount = ZERO;
        BigDecimal confirmedAmount = ZERO;
        BigDecimal pendingAmount = ZERO;
        for (FundArrival item : filtered) {
            totalAmount = totalAmount.add(defaultDecimal(item.getAmount()));
            if ("confirmed".equals(item.getStatus())) {
                confirmedAmount = confirmedAmount.add(effectiveConfirmedAmount(item));
            } else if ("pending".equals(item.getStatus())) {
                pendingAmount = pendingAmount.add(defaultDecimal(item.getAmount()));
            }
        }

        Map<String, Object> statistics = new LinkedHashMap<>();
        statistics.put("totalAmount", totalAmount);
        statistics.put("confirmedAmount", confirmedAmount);
        statistics.put("pendingAmount", pendingAmount);
        statistics.put("totalCount", filtered.size());

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("list", rows);
        result.put("total", filtered.size());
        result.put("page", page);
        result.put("pageSize", pageSize);
        result.put("statistics", statistics);
        return result;
    }

    @Override
    public Map<String, Object> getArrivalDetail(Long id) {
        FundArrival arrival = getArrivalOrThrow(id);
        return toArrivalMap(arrival);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> createArrival(Map<String, Object> payload, String ip) {
        assertFundSubmitPermission("arrival");
        Long projectId = asLong(payload.get("projectId"));
        if (projectId == null) {
            throw new BizException(400, "projectId is required");
        }
        ProjProject project = getProjectOrThrow(projectId);
        assertProjectManagePermission(project);

        FundArrival arrival = new FundArrival();
        fillArrivalFromPayload(arrival, payload, project);
        if (!StringUtils.hasText(arrival.getArrivalCode())) {
            arrival.setArrivalCode(generateArrivalCode());
        }
        arrival.setCreatedBy(currentUsername());
        arrival.setUpdatedBy(currentUsername());
        FundArrival saved = fundArrivalRepository.save(arrival);

        BigDecimal delta = effectiveConfirmedAmount(saved);
        if (!"confirmed".equals(saved.getStatus())) {
            delta = ZERO;
        }
        applyProjectReceivedDelta(saved.getProjectId(), delta);
        refreshWarningsForProject(saved.getProjectId());

        systemLogService.recordOper("fund", "arrival-create", "新增到账", 1,
                String.valueOf(payload), "{\"id\":" + saved.getId() + "}", ip);
        return toArrivalMap(saved);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> updateArrival(Long id, Map<String, Object> payload, String ip) {
        assertFundSubmitPermission("arrival");
        FundArrival arrival = getArrivalOrThrow(id);
        BigDecimal oldConfirmed = "confirmed".equals(arrival.getStatus()) ? effectiveConfirmedAmount(arrival) : ZERO;
        Long oldProjectId = arrival.getProjectId();

        Long projectId = asLong(payload.get("projectId"));
        if (projectId == null) {
            projectId = arrival.getProjectId();
        }
        ProjProject project = getProjectOrThrow(projectId);
        assertProjectManagePermission(project);

        fillArrivalFromPayload(arrival, payload, project);
        arrival.setUpdatedBy(currentUsername());
        FundArrival saved = fundArrivalRepository.save(arrival);

        BigDecimal newConfirmed = "confirmed".equals(saved.getStatus()) ? effectiveConfirmedAmount(saved) : ZERO;

        if (!Objects.equals(oldProjectId, saved.getProjectId())) {
            applyProjectReceivedDelta(oldProjectId, oldConfirmed.negate());
            applyProjectReceivedDelta(saved.getProjectId(), newConfirmed);
            refreshWarningsForProject(oldProjectId);
        } else {
            applyProjectReceivedDelta(saved.getProjectId(), newConfirmed.subtract(oldConfirmed));
        }
        refreshWarningsForProject(saved.getProjectId());

        systemLogService.recordOper("fund", "arrival-update", "修改到账", 1,
                String.valueOf(payload), "{\"id\":" + id + "}", ip);
        return toArrivalMap(saved);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteArrival(Long id, String ip) {
        assertFundSubmitPermission("arrival");
        FundArrival arrival = getArrivalOrThrow(id);
        ProjProject project = getProjectOrThrow(arrival.getProjectId());
        assertProjectManagePermission(project);
        BigDecimal confirmed = "confirmed".equals(arrival.getStatus()) ? effectiveConfirmedAmount(arrival) : ZERO;
        applyProjectReceivedDelta(arrival.getProjectId(), confirmed.negate());
        fundArrivalRepository.delete(arrival);
        refreshWarningsForProject(arrival.getProjectId());
        systemLogService.recordOper("fund", "arrival-delete", "删除到账", 1,
                "{\"id\":" + id + "}", "{}", ip);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmArrival(Long id, Map<String, Object> payload, String ip) {
        assertFundReviewPermission("arrival confirm");
        FundArrival arrival = getArrivalOrThrow(id);
        ProjProject project = getProjectOrThrow(arrival.getProjectId());
        assertProjectReviewPermission(project, "arrival confirm");
        BigDecimal oldConfirmed = "confirmed".equals(arrival.getStatus()) ? effectiveConfirmedAmount(arrival) : ZERO;
        BigDecimal confirmedAmount = asDecimal(payload.get("confirmedAmount"));
        if (confirmedAmount == null || confirmedAmount.compareTo(ZERO) <= 0) {
            confirmedAmount = defaultDecimal(arrival.getAmount());
        }

        arrival.setStatus("confirmed");
        arrival.setConfirmedAmount(confirmedAmount);
        arrival.setConfirmRemark(asString(payload.get("confirmRemark")));
        arrival.setConfirmTime(LocalDateTime.now());
        arrival.setUpdatedBy(currentUsername());
        FundArrival saved = fundArrivalRepository.save(arrival);

        BigDecimal delta = effectiveConfirmedAmount(saved).subtract(oldConfirmed);
        applyProjectReceivedDelta(saved.getProjectId(), delta);
        refreshWarningsForProject(saved.getProjectId());

        systemLogService.recordOper("fund", "arrival-confirm", "确认到账", 1,
                String.valueOf(payload), "{\"id\":" + id + "}", ip);
    }

    @Override
    public List<Map<String, Object>> getProjectArrivals(Long projectId) {
        ProjProject project = getProjectOrThrow(projectId);
        assertProjectReadable(project);
        return fundArrivalRepository.findByProjectIdOrderByIdDesc(projectId).stream()
                .map(this::toArrivalMap)
                .toList();
    }

    @Override
    public Map<String, Object> listReimbursement(Map<String, String> queryParams) {
        assertFundReadPermission();
        int page = parseInt(queryParams.get("page"), 1);
        int pageSize = parseInt(queryParams.get("pageSize"), 10);
        String code = trimToNull(queryParams.get("code"));
        String keyword = trimToNull(queryParams.get("keyword"));
        String category = normalizeExpenseCategory(queryParams.get("category"));
        Long projectId = asLong(queryParams.get("projectId"));
        String stage = trimToNull(queryParams.get("stage"));
        String status = trimToNull(queryParams.get("status"));
        String department = trimToNull(queryParams.get("department"));
        LocalDate startDate = asLocalDate(queryParams.get("startDate"));
        LocalDate endDate = asLocalDate(queryParams.get("endDate"));

        Stream<FundReimbursement> stream = fundReimbursementRepository.findAllByOrderByIdDesc().stream()
                .filter(this::canReadReimbursement);
        if (StringUtils.hasText(code)) {
            stream = stream.filter(item -> containsIgnoreCase(item.getCode(), code));
        }
        if (StringUtils.hasText(keyword)) {
            stream = stream.filter(item -> containsIgnoreCase(item.getProjectName(), keyword)
                    || containsIgnoreCase(item.getApplicant(), keyword)
                    || containsIgnoreCase(item.getReason(), keyword)
                    || containsIgnoreCase(item.getDepartment(), keyword));
        }
        if (projectId != null) {
            stream = stream.filter(item -> Objects.equals(item.getProjectId(), projectId));
        }
        if (StringUtils.hasText(category)) {
            stream = stream.filter(item -> category.equals(normalizeExpenseCategory(item.getCategory())));
        }
        if (StringUtils.hasText(stage)) {
            stream = stream.filter(item -> stageMatchesStatus(stage, item.getStatus()));
        }
        if (StringUtils.hasText(status)) {
            stream = stream.filter(item -> status.equals(item.getStatus()));
        }
        if (StringUtils.hasText(department)) {
            stream = stream.filter(item -> department.equals(item.getDepartment()));
        }
        if (startDate != null) {
            stream = stream.filter(item -> {
                LocalDate date = resolveReimbursementDate(item);
                return date != null && !date.isBefore(startDate);
            });
        }
        if (endDate != null) {
            stream = stream.filter(item -> {
                LocalDate date = resolveReimbursementDate(item);
                return date != null && !date.isAfter(endDate);
            });
        }

        List<FundReimbursement> filtered = stream.toList();
        List<Map<String, Object>> rows = slice(filtered, page, pageSize).stream()
                .map(this::toReimbursementListMap)
                .toList();

        BigDecimal totalAmount = ZERO;
        long pending = 0;
        long approved = 0;
        long rejected = 0;
        long applyStageCount = 0;
        long approvalStageCount = 0;
        long paymentStageCount = 0;
        long reversalStageCount = 0;
        for (FundReimbursement item : filtered) {
            totalAmount = totalAmount.add(defaultDecimal(item.getAmount()));
            if ("pending".equals(item.getStatus())) {
                pending++;
            } else if (isApprovedReimbursementStatus(item.getStatus())) {
                approved++;
            } else if ("rejected".equals(item.getStatus())) {
                rejected++;
            }

            String itemStage = resolveReimbursementStage(item.getStatus());
            if ("apply".equals(itemStage)) {
                applyStageCount++;
            } else if ("approval".equals(itemStage)) {
                approvalStageCount++;
            } else if ("payment".equals(itemStage)) {
                paymentStageCount++;
            } else if ("reversal".equals(itemStage)) {
                reversalStageCount++;
            }
        }

        Map<String, Object> statistics = new LinkedHashMap<>();
        statistics.put("total", filtered.size());
        statistics.put("pending", pending);
        statistics.put("approved", approved);
        statistics.put("rejected", rejected);
        statistics.put("totalAmount", totalAmount);
        Map<String, Object> stageCounts = new LinkedHashMap<>();
        stageCounts.put("apply", applyStageCount);
        stageCounts.put("approval", approvalStageCount);
        stageCounts.put("payment", paymentStageCount);
        stageCounts.put("reversal", reversalStageCount);
        statistics.put("stageCounts", stageCounts);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("list", rows);
        result.put("total", filtered.size());
        result.put("page", page);
        result.put("pageSize", pageSize);
        result.put("statistics", statistics);
        return result;
    }

    @Override
    public Map<String, Object> getReimbursementDetail(Long id) {
        FundReimbursement reimbursement = getReimbursementOrThrow(id);
        Map<String, Object> map = toReimbursementDetailMap(reimbursement);
        map.put("items", getReimbursementItems(id));
        map.put("attachments", fundReimbursementAttachmentRepository.findByReimbursementIdOrderByIdDesc(id).stream()
                .map(this::toAttachmentMap)
                .toList());
        return map;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> createReimbursement(Map<String, Object> payload, String ip) {
        assertReimbursementSubmitPermission("reimbursement");
        Long projectId = asLong(payload.get("projectId"));
        if (projectId == null) {
            throw new BizException(400, "projectId is required");
        }
        ProjProject project = getProjectOrThrow(projectId);
        assertProjectManagePermission(project);
        assertProjectFundGate(project, "create reimbursement", FUND_EXEC_GATE_ALLOWED_PROJECT_STATUS);

        FundReimbursement reimbursement = new FundReimbursement();
        fillReimbursementFromPayload(reimbursement, payload, project);
        if (isApprovedReimbursementStatus(reimbursement.getStatus()) && !FUND_FINAL_REVIEW_ROLES.contains(currentRole())) {
            reimbursement.setStatus("pending");
        }
        if (!StringUtils.hasText(reimbursement.getCode())) {
            reimbursement.setCode(generateReimbursementCode());
        }
        if (!StringUtils.hasText(reimbursement.getApplicant())) {
            reimbursement.setApplicant(currentDisplayName());
        }
        reimbursement.setCreatedBy(currentUsername());
        reimbursement.setUpdatedBy(currentUsername());
        if ("pending".equals(reimbursement.getStatus()) && reimbursement.getApplyTime() == null) {
            reimbursement.setApplyTime(LocalDateTime.now());
        }
        FundReimbursement saved = fundReimbursementRepository.save(reimbursement);

        replaceReimbursementItems(saved.getId(), payload.get("items"));
        syncAttachmentsToReimbursement(saved.getId(), payload.get("attachments"));

        BigDecimal approvedAmount = approvedReimbursementAmount(saved);
        applyProjectSpentDelta(saved.getProjectId(), approvedAmount);
        refreshWarningsForProject(saved.getProjectId());

        systemLogService.recordOper("fund", "reimbursement-create", "新增报销", 1,
                String.valueOf(payload), "{\"id\":" + saved.getId() + "}", ip);
        return getReimbursementDetail(saved.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> updateReimbursement(Long id, Map<String, Object> payload, String ip) {
        assertReimbursementSubmitPermission("reimbursement");
        FundReimbursement reimbursement = getReimbursementOrThrow(id);
        BigDecimal oldApproved = approvedReimbursementAmount(reimbursement);
        Long oldProjectId = reimbursement.getProjectId();

        Long projectId = asLong(payload.get("projectId"));
        if (projectId == null) {
            projectId = reimbursement.getProjectId();
        }
        ProjProject project = getProjectOrThrow(projectId);
        assertProjectManagePermission(project);

        fillReimbursementFromPayload(reimbursement, payload, project);
        if (isApprovedReimbursementStatus(reimbursement.getStatus()) && !FUND_FINAL_REVIEW_ROLES.contains(currentRole())) {
            reimbursement.setStatus("pending");
        }
        reimbursement.setUpdatedBy(currentUsername());
        FundReimbursement saved = fundReimbursementRepository.save(reimbursement);

        if (payload.containsKey("items")) {
            replaceReimbursementItems(saved.getId(), payload.get("items"));
        }
        if (payload.containsKey("attachments")) {
            syncAttachmentsToReimbursement(saved.getId(), payload.get("attachments"));
        }

        BigDecimal newApproved = approvedReimbursementAmount(saved);
        if (!Objects.equals(oldProjectId, saved.getProjectId())) {
            applyProjectSpentDelta(oldProjectId, oldApproved.negate());
            applyProjectSpentDelta(saved.getProjectId(), newApproved);
            refreshWarningsForProject(oldProjectId);
        } else {
            applyProjectSpentDelta(saved.getProjectId(), newApproved.subtract(oldApproved));
        }
        refreshWarningsForProject(saved.getProjectId());

        systemLogService.recordOper("fund", "reimbursement-update", "修改报销", 1,
                String.valueOf(payload), "{\"id\":" + id + "}", ip);
        return getReimbursementDetail(saved.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteReimbursement(Long id, String ip) {
        assertReimbursementSubmitPermission("reimbursement");
        FundReimbursement reimbursement = getReimbursementOrThrow(id);
        ProjProject project = getProjectOrThrow(reimbursement.getProjectId());
        assertProjectManagePermission(project);
        BigDecimal approved = approvedReimbursementAmount(reimbursement);
        applyProjectSpentDelta(reimbursement.getProjectId(), approved.negate());

        fundReimbursementItemRepository.deleteByReimbursementId(id);

        List<FundReimbursementAttachment> attachments = fundReimbursementAttachmentRepository.findByReimbursementIdOrderByIdDesc(id);
        for (FundReimbursementAttachment attachment : attachments) {
            removeFileSilently(attachment.getStoragePath());
        }
        fundReimbursementAttachmentRepository.deleteByReimbursementId(id);
        fundReimbursementRepository.delete(reimbursement);
        refreshWarningsForProject(reimbursement.getProjectId());

        systemLogService.recordOper("fund", "reimbursement-delete", "删除报销", 1,
                "{\"id\":" + id + "}", "{}", ip);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitReimbursement(Long id, String ip) {
        assertReimbursementSubmitPermission("reimbursement");
        FundReimbursement reimbursement = getReimbursementOrThrow(id);
        ProjProject project = getProjectOrThrow(reimbursement.getProjectId());
        assertProjectManagePermission(project);
        assertProjectFundGate(project, "submit reimbursement", FUND_EXEC_GATE_ALLOWED_PROJECT_STATUS);
        BigDecimal oldApproved = approvedReimbursementAmount(reimbursement);

        reimbursement.setStatus("pending");
        reimbursement.setApplyTime(LocalDateTime.now());
        reimbursement.setUpdatedBy(currentUsername());
        fundReimbursementRepository.save(reimbursement);

        if (oldApproved.compareTo(ZERO) > 0) {
            applyProjectSpentDelta(reimbursement.getProjectId(), oldApproved.negate());
        }
        refreshWarningsForProject(reimbursement.getProjectId());

        systemLogService.recordOper("fund", "reimbursement-submit", "提交报销", 1,
                "{\"id\":" + id + "}", "{}", ip);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reviewReimbursement(Long id, Map<String, Object> payload, String ip) {
        assertFundReviewPermission("reimbursement review");
        FundReimbursement reimbursement = getReimbursementOrThrow(id);
        ProjProject project = getProjectOrThrow(reimbursement.getProjectId());
        assertProjectReviewPermission(project, "reimbursement review");
        assertProjectFundGate(project, "review reimbursement", FUND_EXEC_GATE_ALLOWED_PROJECT_STATUS);
        BigDecimal oldApproved = approvedReimbursementAmount(reimbursement);

        String result = trimToNull(asString(payload.get("result")));
        if (!StringUtils.hasText(result)) {
            result = trimToNull(asString(payload.get("status")));
        }
        if (!StringUtils.hasText(result)) {
            throw new BizException(400, "review result is required");
        }

        String role = currentRole();
        String currentStatus = defaultIfBlank(reimbursement.getStatus(), "draft");
        if ("approved".equals(result)) {
            if (ROLE_DEPARTMENT_HEAD.equals(role)) {
                if (!"pending".equals(currentStatus)) {
                    throw new BizException(400, "Department head can only perform first review on pending reimbursement");
                }
                reimbursement.setStatus("reviewing");
            } else if (FUND_FINAL_REVIEW_ROLES.contains(role)) {
                if (!"pending".equals(currentStatus) && !"reviewing".equals(currentStatus)) {
                    throw new BizException(400, "Finance can only approve reimbursement in pending or reviewing status");
                }
                reimbursement.setStatus("approved");
            } else {
                throw new BizException(403, "Current role cannot approve reimbursement");
            }
        } else if ("rejected".equals(result)) {
            if (ROLE_DEPARTMENT_HEAD.equals(role) && !"pending".equals(currentStatus)) {
                throw new BizException(400, "Department head can only reject pending reimbursement");
            }
            if (FUND_FINAL_REVIEW_ROLES.contains(role) && !"pending".equals(currentStatus) && !"reviewing".equals(currentStatus)) {
                throw new BizException(400, "Finance can only reject reimbursement in pending or reviewing status");
            }
            reimbursement.setStatus("rejected");
        } else if ("paid".equals(result)) {
            if (!FUND_FINAL_REVIEW_ROLES.contains(role)) {
                throw new BizException(403, "Only finance staff can confirm payment");
            }
            if (!"approved".equals(currentStatus)) {
                throw new BizException(400, "Only approved reimbursement can be marked as paid");
            }
            reimbursement.setStatus("paid");
        } else {
            reimbursement.setStatus(result);
        }
        reimbursement.setApprover(currentDisplayName());
        reimbursement.setApproveTime(LocalDateTime.now());
        reimbursement.setApproveRemark(defaultIfBlank(asString(payload.get("comment")), asString(payload.get("remark"))));
        reimbursement.setUpdatedBy(currentUsername());
        FundReimbursement saved = fundReimbursementRepository.save(reimbursement);

        BigDecimal newApproved = approvedReimbursementAmount(saved);
        applyProjectSpentDelta(saved.getProjectId(), newApproved.subtract(oldApproved));
        refreshWarningsForProject(saved.getProjectId());

        systemLogService.recordOper("fund", "reimbursement-review", "审核报销", 1,
                String.valueOf(payload), "{\"id\":" + id + "}", ip);
    }

    @Override
    public Map<String, Object> listPendingReimbursements(Map<String, String> queryParams) {
        Map<String, String> merged = new LinkedHashMap<>(queryParams);
        if (!StringUtils.hasText(merged.get("status"))) {
            if ("department_head".equals(currentRole())) {
                merged.put("status", "pending");
            } else if (FUND_FINAL_REVIEW_ROLES.contains(currentRole())) {
                merged.put("status", "pending");
            } else {
                merged.put("status", "pending");
            }
        }
        return listReimbursement(merged);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchReviewReimbursements(Map<String, Object> payload, String ip) {
        assertFundReviewPermission("batch reimbursement review");
        List<Long> ids = asLongList(payload.get("ids"));
        if (ids.isEmpty()) {
            throw new BizException(400, "ids is required");
        }
        for (Long id : ids) {
            reviewReimbursement(id, payload, ip);
        }
    }

    @Override
    public List<Map<String, Object>> getReimbursementItems(Long reimbursementId) {
        FundReimbursement reimbursement = getReimbursementOrThrow(reimbursementId);
        ProjProject project = getProjectOrThrow(reimbursement.getProjectId());
        assertProjectReadable(project);
        return fundReimbursementItemRepository.findByReimbursementIdOrderBySortOrderAscIdAsc(reimbursementId).stream()
                .map(this::toReimbursementItemMap)
                .toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> uploadReimbursementAttachment(MultipartFile file, String ip) {
        assertReimbursementSubmitPermission("reimbursement attachment upload");
        if (file == null || file.isEmpty()) {
            throw new BizException(400, "file is required");
        }
        String origin = defaultIfBlank(file.getOriginalFilename(), "attachment");
        Path root = resolveFundStorageRoot().resolve("reimbursement")
                .resolve(YearMonth.now().toString().replace("-", ""));
        try {
            Files.createDirectories(root);
            String extension = "";
            int dot = origin.lastIndexOf('.');
            if (dot >= 0) {
                extension = origin.substring(dot);
            }
            String filename = UUID.randomUUID().toString().replace("-", "") + extension;
            Path target = root.resolve(filename);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

            FundReimbursementAttachment attachment = new FundReimbursementAttachment();
            attachment.setFileName(origin);
            attachment.setFileSize(file.getSize());
            attachment.setStoragePath(target.toString());
            attachment.setUploader(currentDisplayName());
            FundReimbursementAttachment saved = fundReimbursementAttachmentRepository.save(attachment);

            Map<String, Object> map = toAttachmentMap(saved);
            map.put("url", "/fund/reimbursement/attachment/" + saved.getId());
            systemLogService.recordOper("fund", "attachment-upload", "上传报销附件", 1,
                    "{\"file\":\"" + origin + "\"}", "{\"id\":" + saved.getId() + "}", ip);
            return map;
        } catch (IOException ex) {
            throw new BizException(500, "upload failed");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteReimbursementAttachment(Long id, String ip) {
        assertReimbursementSubmitPermission("reimbursement attachment delete");
        FundReimbursementAttachment attachment = fundReimbursementAttachmentRepository.findById(id)
                .orElseThrow(() -> new BizException(404, "attachment not found"));
        removeFileSilently(attachment.getStoragePath());
        fundReimbursementAttachmentRepository.delete(attachment);
        systemLogService.recordOper("fund", "attachment-delete", "删除报销附件", 1,
                "{\"id\":" + id + "}", "{}", ip);
    }

    @Override
    public Map<String, Object> listWarning(Map<String, String> queryParams) {
        assertFundReadPermission();
        bootstrapWarningRulesIfEmpty();
        bootstrapWarningsFromProjectsIfEmpty();

        int page = parseInt(queryParams.get("page"), 1);
        int pageSize = parseInt(queryParams.get("pageSize"), 10);
        List<FundWarning> filtered = filterWarnings(queryParams);

        List<Map<String, Object>> rows = slice(filtered, page, pageSize).stream()
                .map(this::toWarningListMap)
                .toList();

        long pending = filtered.stream().filter(item -> "pending".equals(item.getStatus())).count();
        long handled = filtered.stream().filter(item -> "handled".equals(item.getStatus())).count();
        long ignored = filtered.stream().filter(item -> "ignored".equals(item.getStatus())).count();

        Map<String, Object> statistics = new LinkedHashMap<>();
        statistics.put("total", filtered.size());
        statistics.put("pending", pending);
        statistics.put("handled", handled);
        statistics.put("ignored", ignored);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("list", rows);
        result.put("total", filtered.size());
        result.put("page", page);
        result.put("pageSize", pageSize);
        result.put("statistics", statistics);
        return result;
    }

    @Override
    public Map<String, Object> getWarningDetail(Long id) {
        FundWarning warning = getWarningOrThrow(id);
        return toWarningDetailMap(warning);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleWarning(Long id, Map<String, Object> payload, String ip) {
        assertFundReviewPermission("handle warning");
        FundWarning warning = getWarningOrThrow(id);
        warning.setStatus("handled");
        warning.setHandleNote(defaultIfBlank(asString(payload.get("handleNote")),
                defaultIfBlank(asString(payload.get("remark")), asString(payload.get("comment")))));
        warning.setHandledBy(currentDisplayName());
        warning.setHandledTime(LocalDateTime.now());
        fundWarningRepository.save(warning);
        systemLogService.recordOper("fund", "warning-handle", "处理预警", 1,
                String.valueOf(payload), "{\"id\":" + id + "}", ip);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void ignoreWarning(Long id, Map<String, Object> payload, String ip) {
        assertFundReviewPermission("ignore warning");
        FundWarning warning = getWarningOrThrow(id);
        warning.setStatus("ignored");
        warning.setHandleNote(defaultIfBlank(asString(payload.get("handleNote")),
                defaultIfBlank(asString(payload.get("remark")), asString(payload.get("comment")))));
        warning.setHandledBy(currentDisplayName());
        warning.setHandledTime(LocalDateTime.now());
        fundWarningRepository.save(warning);
        systemLogService.recordOper("fund", "warning-ignore", "忽略预警", 1,
                String.valueOf(payload), "{\"id\":" + id + "}", ip);
    }

    @Override
    public List<Map<String, Object>> getWarningRules() {
        assertFundReadPermission();
        bootstrapWarningRulesIfEmpty();
        return fundWarningRuleRepository.findAllByOrderByIdAsc().stream()
                .map(this::toWarningRuleMap)
                .toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> updateWarningRule(Long id, Map<String, Object> payload, String ip) {
        assertFundReviewPermission("update warning rule");
        FundWarningRule rule = getWarningRuleOrThrow(id);
        BigDecimal threshold = asDecimal(payload.get("threshold"));
        if (threshold != null) {
            rule.setThreshold(threshold.max(BigDecimal.ZERO));
        }
        Boolean enabled = asBoolean(payload.get("enabled"));
        if (enabled != null) {
            rule.setEnabled(enabled);
        }
        if (payload.containsKey("remark")) {
            rule.setRemark(asString(payload.get("remark")));
        }
        rule.setUpdatedBy(currentUsername());
        FundWarningRule saved = fundWarningRuleRepository.save(rule);
        systemLogService.recordOper("fund", "warning-rule-update", "修改预警规则", 1,
                String.valueOf(payload), "{\"id\":" + id + "}", ip);
        return toWarningRuleMap(saved);
    }

    @Override
    public Map<String, Object> getWarningStatistics(Map<String, String> queryParams) {
        assertFundReadPermission();
        List<FundWarning> warnings = filterWarnings(queryParams);
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("total", warnings.size());
        map.put("pending", warnings.stream().filter(item -> "pending".equals(item.getStatus())).count());
        map.put("handled", warnings.stream().filter(item -> "handled".equals(item.getStatus())).count());
        map.put("ignored", warnings.stream().filter(item -> "ignored".equals(item.getStatus())).count());
        map.put("critical", warnings.stream().filter(item -> "critical".equals(normalizeWarningLevel(item.getLevel()))).count());
        map.put("warning", warnings.stream().filter(item -> "warning".equals(normalizeWarningLevel(item.getLevel()))).count());
        map.put("info", warnings.stream().filter(item -> "info".equals(normalizeWarningLevel(item.getLevel()))).count());
        return map;
    }

    private List<FundWarning> filterWarnings(Map<String, String> queryParams) {
        String status = trimToNull(queryParams.get("status"));
        String level = trimToNull(queryParams.get("level"));
        String warningType = defaultIfBlank(trimToNull(queryParams.get("warningType")), trimToNull(queryParams.get("type")));
        String department = trimToNull(queryParams.get("department"));
        String projectName = trimToNull(queryParams.get("projectName"));
        String keyword = trimToNull(queryParams.get("keyword"));
        Long projectId = asLong(queryParams.get("projectId"));
        Integer year = parseNullableInt(queryParams.get("year"));

        Stream<FundWarning> stream = fundWarningRepository.findAllByOrderByIdDesc().stream()
                .filter(this::canReadWarning);

        if (StringUtils.hasText(status) && !"all".equalsIgnoreCase(status)) {
            stream = stream.filter(item -> status.equals(defaultIfBlank(trimToNull(item.getStatus()), "pending")));
        }
        if (StringUtils.hasText(level) && !"all".equalsIgnoreCase(level)) {
            stream = stream.filter(item -> level.equals(normalizeWarningLevel(item.getLevel())));
        }
        if (StringUtils.hasText(warningType) && !"all".equalsIgnoreCase(warningType)) {
            stream = stream.filter(item -> warningType.equals(trimToNull(item.getWarningType())));
        }
        if (projectId != null) {
            stream = stream.filter(item -> Objects.equals(item.getProjectId(), projectId));
        }
        if (StringUtils.hasText(department)) {
            stream = stream.filter(item -> containsIgnoreCase(item.getDepartment(), department));
        }
        if (StringUtils.hasText(projectName)) {
            stream = stream.filter(item -> containsIgnoreCase(item.getProjectName(), projectName));
        }
        if (StringUtils.hasText(keyword)) {
            stream = stream.filter(item -> containsIgnoreCase(item.getTitle(), keyword)
                    || containsIgnoreCase(item.getDescription(), keyword)
                    || containsIgnoreCase(item.getProjectName(), keyword)
                    || containsIgnoreCase(item.getDepartment(), keyword)
                    || containsIgnoreCase(item.getLeader(), keyword));
        }
        if (year != null) {
            stream = stream.filter(item -> item.getProjectId() != null
                    && year.equals(resolveProjectYear(projProjectRepository.findById(item.getProjectId()).orElse(null))));
        }
        return stream.toList();
    }

    @Override
    public Map<String, Object> getFundStatistics(Map<String, String> queryParams) {
        assertFundReadPermission();
        Integer year = parseNullableInt(queryParams.get("year"));
        String department = trimToNull(queryParams.get("department"));
        String keyword = trimToNull(queryParams.get("keyword"));

        Stream<ProjProject> stream = projProjectRepository.findAll().stream()
                .filter(this::canReadProject);
        if (year != null) {
            stream = stream.filter(project -> year.equals(resolveProjectYear(project)));
        }
        if (StringUtils.hasText(department)) {
            stream = stream.filter(project -> department.equals(project.getDepartment()));
        }
        if (StringUtils.hasText(keyword)) {
            stream = stream.filter(project -> containsIgnoreCase(project.getName(), keyword)
                    || containsIgnoreCase(project.getCode(), keyword)
                    || containsIgnoreCase(project.getLeader(), keyword));
        }

        List<ProjProject> projects = stream.toList();
        BigDecimal totalBudget = ZERO;
        BigDecimal totalArrival = ZERO;
        BigDecimal totalExpense = ZERO;
        for (ProjProject project : projects) {
            totalBudget = totalBudget.add(resolveProjectBudget(project));
            totalArrival = totalArrival.add(resolveProjectArrival(project));
            totalExpense = totalExpense.add(resolveProjectExpense(project));
        }

        Map<String, Object> map = new LinkedHashMap<>();
        map.put("totalBudget", totalBudget);
        map.put("totalArrival", totalArrival);
        map.put("totalExpense", totalExpense);
        map.put("balance", totalBudget.subtract(totalExpense));
        map.put("usageRate", calcRate(totalExpense, totalBudget));
        map.put("budgetUsageRate", calcRate(totalExpense, totalBudget));
        map.put("projectCount", projects.size());
        return map;
    }

    @Override
    public List<Map<String, Object>> getDepartmentStatistics(Map<String, String> queryParams) {
        assertFundReadPermission();
        String keyword = trimToNull(queryParams.get("keyword"));
        List<Map<String, Object>> rows = new ArrayList<>(getFundByDepartment(queryParams));
        if (StringUtils.hasText(keyword)) {
            rows = rows.stream()
                    .filter(item -> containsIgnoreCase(asString(item.get("department")), keyword))
                    .toList();
        }
        return rows;
    }

    @Override
    public List<Map<String, Object>> getPersonStatistics(Map<String, String> queryParams) {
        assertFundReadPermission();
        String department = trimToNull(queryParams.get("department"));
        String keyword = trimToNull(queryParams.get("keyword"));
        int top = parseInt(queryParams.get("top"), 20);
        Integer year = parseNullableInt(queryParams.get("year"));

        Stream<ProjProject> stream = projProjectRepository.findAll().stream()
                .filter(this::canReadProject);
        if (StringUtils.hasText(department)) {
            stream = stream.filter(project -> department.equals(project.getDepartment()));
        }
        if (year != null) {
            stream = stream.filter(project -> year.equals(resolveProjectYear(project)));
        }
        if (StringUtils.hasText(keyword)) {
            stream = stream.filter(project -> containsIgnoreCase(project.getLeader(), keyword)
                    || containsIgnoreCase(project.getName(), keyword));
        }

        Map<String, Map<String, Object>> grouped = new LinkedHashMap<>();
        for (ProjProject project : stream.toList()) {
            String name = defaultIfBlank(project.getLeader(), "Unknown");
            String dept = defaultIfBlank(project.getDepartment(), "Unknown");
            String key = name + "@" + dept;
            Map<String, Object> row = grouped.computeIfAbsent(key, k -> {
                Map<String, Object> map = new LinkedHashMap<>();
                map.put("name", name);
                map.put("department", dept);
                map.put("projectCount", 0);
                map.put("totalBudget", ZERO);
                map.put("totalExpense", ZERO);
                map.put("paperCount", 0);
                map.put("patentCount", 0);
                return map;
            });
            row.put("projectCount", ((Integer) row.get("projectCount")) + 1);
            row.put("totalBudget", defaultDecimal((BigDecimal) row.get("totalBudget")).add(resolveProjectBudget(project)));
            row.put("totalExpense", defaultDecimal((BigDecimal) row.get("totalExpense")).add(resolveProjectExpense(project)));
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> row : grouped.values()) {
            BigDecimal totalBudget = defaultDecimal((BigDecimal) row.get("totalBudget"));
            BigDecimal totalExpense = defaultDecimal((BigDecimal) row.get("totalExpense"));
            row.put("usageRate", calcRate(totalExpense, totalBudget));
            result.add(row);
        }
        result.sort((a, b) -> defaultDecimal((BigDecimal) b.get("totalBudget"))
                .compareTo(defaultDecimal((BigDecimal) a.get("totalBudget"))));
        if (top > 0 && result.size() > top) {
            return new ArrayList<>(result.subList(0, top));
        }
        return result;
    }

    @Override
    public List<Map<String, Object>> getProjectStatistics(Map<String, String> queryParams) {
        assertFundReadPermission();
        String keyword = trimToNull(queryParams.get("keyword"));
        String department = trimToNull(queryParams.get("department"));
        String status = trimToNull(queryParams.get("status"));
        String type = trimToNull(queryParams.get("type"));
        Integer year = parseNullableInt(queryParams.get("year"));

        Stream<ProjProject> stream = projProjectRepository.findAll().stream()
                .filter(this::canReadProject);
        if (StringUtils.hasText(keyword)) {
            stream = stream.filter(project -> containsIgnoreCase(project.getName(), keyword)
                    || containsIgnoreCase(project.getCode(), keyword)
                    || containsIgnoreCase(project.getLeader(), keyword));
        }
        if (StringUtils.hasText(department)) {
            stream = stream.filter(project -> department.equals(project.getDepartment()));
        }
        if (StringUtils.hasText(status)) {
            stream = stream.filter(project -> status.equals(project.getStatus()));
        }
        if (StringUtils.hasText(type)) {
            stream = stream.filter(project -> type.equals(project.getType()));
        }
        if (year != null) {
            stream = stream.filter(project -> year.equals(resolveProjectYear(project)));
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (ProjProject project : stream.toList()) {
            BigDecimal budget = resolveProjectBudget(project);
            BigDecimal expense = resolveProjectExpense(project);
            BigDecimal arrival = resolveProjectArrival(project);

            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", project.getId());
            map.put("code", project.getCode());
            map.put("name", project.getName());
            map.put("projectName", project.getName());
            map.put("department", project.getDepartment());
            map.put("leader", project.getLeader());
            map.put("type", project.getType());
            map.put("status", project.getStatus());
            map.put("budget", budget);
            map.put("arrival", arrival);
            map.put("expense", expense);
            map.put("balance", budget.subtract(expense));
            map.put("usageRate", calcRate(expense, budget));
            map.put("startDate", formatDate(project.getStartDate()));
            map.put("endDate", formatDate(project.getEndDate()));
            map.put("progress", project.getProgress());
            result.add(map);
        }
        result.sort((a, b) -> defaultDecimal((BigDecimal) b.get("budget"))
                .compareTo(defaultDecimal((BigDecimal) a.get("budget"))));
        return result;
    }

    @Override
    public List<Map<String, Object>> getYearlyStatistics(Map<String, String> queryParams) {
        assertFundReadPermission();
        Map<Integer, Map<String, Object>> yearly = new TreeMap<>();

        for (FundBudget budget : fundBudgetRepository.findAll()) {
            if (!canReadBudget(budget) || !isApprovedBudgetStatus(budget.getStatus())) {
                continue;
            }
            Integer year = budget.getYear();
            if (year == null) {
                continue;
            }
            Map<String, Object> row = yearly.computeIfAbsent(year, this::newYearRow);
            row.put("totalBudget", defaultDecimal((BigDecimal) row.get("totalBudget"))
                    .add(defaultDecimal(budget.getTotalBudget())));
        }

        for (FundArrival arrival : fundArrivalRepository.findAll()) {
            if (!canReadArrival(arrival) || !isConfirmedArrivalStatus(arrival.getStatus())) {
                continue;
            }
            LocalDate date = resolveArrivalDate(arrival);
            if (date == null) {
                continue;
            }
            Map<String, Object> row = yearly.computeIfAbsent(date.getYear(), this::newYearRow);
            row.put("totalArrival", defaultDecimal((BigDecimal) row.get("totalArrival"))
                    .add(effectiveConfirmedAmount(arrival)));
        }

        for (FundReimbursement reimbursement : fundReimbursementRepository.findAll()) {
            if (!canReadReimbursement(reimbursement) || !isApprovedReimbursementStatus(reimbursement.getStatus())) {
                continue;
            }
            LocalDate date = resolveReimbursementDate(reimbursement);
            if (date == null) {
                continue;
            }
            Map<String, Object> row = yearly.computeIfAbsent(date.getYear(), this::newYearRow);
            row.put("totalExpense", defaultDecimal((BigDecimal) row.get("totalExpense"))
                    .add(defaultDecimal(reimbursement.getAmount())));
        }

        for (ProjProject project : projProjectRepository.findAll()) {
            if (!canReadProject(project)) {
                continue;
            }
            Integer year = resolveProjectYear(project);
            if (year == null) {
                continue;
            }
            Map<String, Object> row = yearly.computeIfAbsent(year, this::newYearRow);
            row.put("projectCount", ((Integer) row.get("projectCount")) + 1);
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> row : yearly.values()) {
            BigDecimal totalBudget = defaultDecimal((BigDecimal) row.get("totalBudget"));
            BigDecimal totalExpense = defaultDecimal((BigDecimal) row.get("totalExpense"));
            row.put("balance", totalBudget.subtract(totalExpense));
            row.put("usageRate", calcRate(totalExpense, totalBudget));
            result.add(row);
        }
        return result;
    }

    @Override
    public byte[] exportFundReport(Map<String, String> queryParams) {
        assertFundReadPermission();
        Map<String, Object> overview = getFundStatistics(queryParams);
        List<Map<String, Object>> departments = getDepartmentStatistics(queryParams);
        Map<String, Object> warningStats = getWarningStatistics(new LinkedHashMap<>());

        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            // Cell styles
            CellStyle headerStyle = wb.createCellStyle();
            Font headerFont = wb.createFont();
            headerFont.setBold(true);
            headerFont.setFontHeightInPoints((short) 11);
            headerStyle.setFont(headerFont);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);

            CellStyle dataStyle = wb.createCellStyle();
            dataStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            dataStyle.setBorderTop(BorderStyle.THIN);
            dataStyle.setBorderBottom(BorderStyle.THIN);
            dataStyle.setBorderLeft(BorderStyle.THIN);
            dataStyle.setBorderRight(BorderStyle.THIN);

            CellStyle moneyStyle = wb.createCellStyle();
            moneyStyle.cloneStyleFrom(dataStyle);
            moneyStyle.setAlignment(HorizontalAlignment.RIGHT);

            CellStyle percentStyle = wb.createCellStyle();
            percentStyle.cloneStyleFrom(dataStyle);
            percentStyle.setAlignment(HorizontalAlignment.CENTER);

            CellStyle countStyle = wb.createCellStyle();
            countStyle.cloneStyleFrom(dataStyle);
            countStyle.setAlignment(HorizontalAlignment.CENTER);

            // ========== Sheet 1: 经费概览 ==========
            Sheet overviewSheet = wb.createSheet("\u7ecf\u8d39\u6982\u89c8");
            String[] overviewHeaders = {"\u6307\u6807", "\u6570\u503c", "\u5355\u4f4d"};
            Row ohRow = overviewSheet.createRow(0);
            for (int i = 0; i < overviewHeaders.length; i++) {
                Cell cell = ohRow.createCell(i);
                cell.setCellValue(overviewHeaders[i]);
                cell.setCellStyle(headerStyle);
            }

            Object[][] overviewData = {
                    {"\u9884\u7b97\u603b\u989d", asString(overview.get("totalBudget")), "\u4e07\u5143"},
                    {"\u5230\u8d26\u603b\u989d", asString(overview.get("totalArrival")), "\u4e07\u5143"},
                    {"\u652f\u51fa\u603b\u989d", asString(overview.get("totalExpense")), "\u4e07\u5143"},
                    {"\u4f59\u989d", asString(overview.get("balance")), "\u4e07\u5143"},
                    {"\u9884\u7b97\u4f7f\u7528\u7387", asString(overview.get("usageRate")) + "%", "-"},
                    {"\u5728\u7814\u9879\u76ee\u6570", overview.get("projectCount"), "\u4e2a"}
            };
            for (int i = 0; i < overviewData.length; i++) {
                Row row = overviewSheet.createRow(i + 1);
                setCell(row, 0, asString(overviewData[i][0]), dataStyle);
                setCell(row, 1, asString(overviewData[i][1]), i < 4 ? moneyStyle : countStyle);
                setCell(row, 2, asString(overviewData[i][2]), dataStyle);
            }

            overviewSheet.setColumnWidth(0, 5000);
            overviewSheet.setColumnWidth(1, 5000);
            overviewSheet.setColumnWidth(2, 3000);

            // ========== Sheet 2: 科室经费统计 ==========
            Sheet deptSheet = wb.createSheet("\u79d1\u5ba4\u7ecf\u8d39\u7edf\u8ba1");
            String[] deptHeaders = {"\u5e8f\u53f7", "\u79d1\u5ba4", "\u9879\u76ee\u6570", "\u9884\u7b97\u603b\u989d(\u4e07\u5143)",
                    "\u5230\u8d26\u603b\u989d(\u4e07\u5143)", "\u652f\u51fa\u603b\u989d(\u4e07\u5143)", "\u4f59\u989d(\u4e07\u5143)", "\u4f7f\u7528\u7387"};
            Row dhRow = deptSheet.createRow(0);
            for (int i = 0; i < deptHeaders.length; i++) {
                Cell cell = dhRow.createCell(i);
                cell.setCellValue(deptHeaders[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowIdx = 1;
            for (Map<String, Object> row : departments) {
                Row dataRow = deptSheet.createRow(rowIdx++);
                setCell(dataRow, 0, rowIdx - 1, countStyle);
                setCell(dataRow, 1, asString(row.get("department")), dataStyle);
                setCell(dataRow, 2, asString(row.get("projectCount")), countStyle);
                setCell(dataRow, 3, asString(row.get("totalBudget")), moneyStyle);
                setCell(dataRow, 4, asString(row.get("totalArrival")), moneyStyle);
                setCell(dataRow, 5, asString(row.get("totalExpense")), moneyStyle);
                setCell(dataRow, 6, asString(row.get("balance")), moneyStyle);
                setCell(dataRow, 7, asString(row.get("usageRate")) + "%", percentStyle);
            }

            deptSheet.setColumnWidth(0, 2000);
            deptSheet.setColumnWidth(1, 5500);
            deptSheet.setColumnWidth(2, 3200);
            deptSheet.setColumnWidth(3, 5000);
            deptSheet.setColumnWidth(4, 5000);
            deptSheet.setColumnWidth(5, 5000);
            deptSheet.setColumnWidth(6, 5000);
            deptSheet.setColumnWidth(7, 3200);

            // ========== Sheet 3: 预警统计 ==========
            Sheet warningSheet = wb.createSheet("\u9884\u8b66\u7edf\u8ba1");
            String[] warningHeaders = {"\u6307\u6807", "\u6570\u91cf"};
            Row whRow = warningSheet.createRow(0);
            for (int i = 0; i < warningHeaders.length; i++) {
                Cell cell = whRow.createCell(i);
                cell.setCellValue(warningHeaders[i]);
                cell.setCellStyle(headerStyle);
            }

            Object[][] warningData = {
                    {"\u9884\u8b66\u603b\u6570", warningStats.get("total")},
                    {"\u5f85\u5904\u7406", warningStats.get("pending")},
                    {"\u5df2\u5904\u7406", warningStats.get("handled")},
                    {"\u5df2\u5ffd\u7565", warningStats.get("ignored")},
                    {"\u4e25\u91cd\u7ea7\u522b", warningStats.get("critical")},
                    {"\u8b66\u544a\u7ea7\u522b", warningStats.get("warning")},
                    {"\u63d0\u9192\u7ea7\u522b", warningStats.get("info")}
            };
            for (int i = 0; i < warningData.length; i++) {
                Row row = warningSheet.createRow(i + 1);
                setCell(row, 0, asString(warningData[i][0]), dataStyle);
                setCell(row, 1, asString(warningData[i][1]), countStyle);
            }

            warningSheet.setColumnWidth(0, 4500);
            warningSheet.setColumnWidth(1, 3500);

            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            wb.write(bos);
            return bos.toByteArray();
        } catch (IOException e) {
            throw new BizException(500, "\u751f\u6210\u7ecf\u8d39\u7edf\u8ba1Excel\u5931\u8d25: " + e.getMessage());
        }
    }

    @Override
    public byte[] exportBudgetExcel(Map<String, String> queryParams) {
        assertFundReadPermission();
        bootstrapBudgetsFromProjectsIfEmpty();

        String keyword = trimToNull(queryParams.get("keyword"));
        String department = trimToNull(queryParams.get("department"));
        String status = trimToNull(queryParams.get("status"));
        Integer year = parseNullableInt(queryParams.get("year"));

        List<FundBudget> filtered = new ArrayList<>();
        for (FundBudget item : fundBudgetRepository.findAllByOrderByIdDesc()) {
            if (!canReadBudget(item)) {
                continue;
            }
            ProjProject project = projProjectRepository.findById(item.getProjectId()).orElse(null);
            String projectNameForMatch = project == null ? item.getProjectName() : project.getName();
            String projectCodeForMatch = project == null ? item.getProjectCode() : project.getCode();
            String departmentForMatch = project == null ? item.getDepartment() : project.getDepartment();
            String leaderForMatch = project == null ? item.getLeader() : project.getLeader();
            Integer yearForMatch = item.getYear() != null ? item.getYear() : resolveProjectYear(project);

            if (StringUtils.hasText(keyword)
                    && !containsIgnoreCase(projectNameForMatch, keyword)
                    && !containsIgnoreCase(projectCodeForMatch, keyword)
                    && !containsIgnoreCase(leaderForMatch, keyword)) {
                continue;
            }
            if (StringUtils.hasText(department) && !department.equals(departmentForMatch)) {
                continue;
            }
            if (StringUtils.hasText(status) && !status.equals(item.getStatus())) {
                continue;
            }
            if (year != null && !year.equals(yearForMatch)) {
                continue;
            }
            filtered.add(item);
        }

        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            CellStyle headerStyle = wb.createCellStyle();
            Font headerFont = wb.createFont();
            headerFont.setBold(true);
            headerFont.setFontHeightInPoints((short) 11);
            headerStyle.setFont(headerFont);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);

            CellStyle dataStyle = wb.createCellStyle();
            dataStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            dataStyle.setBorderTop(BorderStyle.THIN);
            dataStyle.setBorderBottom(BorderStyle.THIN);
            dataStyle.setBorderLeft(BorderStyle.THIN);
            dataStyle.setBorderRight(BorderStyle.THIN);

            CellStyle moneyStyle = wb.createCellStyle();
            moneyStyle.cloneStyleFrom(dataStyle);
            moneyStyle.setAlignment(HorizontalAlignment.RIGHT);

            CellStyle percentStyle = wb.createCellStyle();
            percentStyle.cloneStyleFrom(dataStyle);
            percentStyle.setAlignment(HorizontalAlignment.CENTER);

            // ========== Sheet 1: 预算汇总 ==========
            Sheet summarySheet = wb.createSheet("预算汇总");
            String[] summaryHeaders = {"序号", "项目编号", "项目名称", "科室", "负责人",
                    "预算总额(万元)", "已使用(万元)", "剩余(万元)", "使用率", "年度", "状态", "备注"};
            Row summaryHeaderRow = summarySheet.createRow(0);
            for (int i = 0; i < summaryHeaders.length; i++) {
                Cell cell = summaryHeaderRow.createCell(i);
                cell.setCellValue(summaryHeaders[i]);
                cell.setCellStyle(headerStyle);
            }

            int summaryRowIdx = 1;
            for (int i = 0; i < filtered.size(); i++) {
                FundBudget budget = filtered.get(i);
                ProjProject project = projProjectRepository.findById(budget.getProjectId()).orElse(null);
                String projectCode = defaultIfBlank(project == null ? null : project.getCode(), budget.getProjectCode());
                String projectName = defaultIfBlank(project == null ? null : project.getName(), budget.getProjectName());
                String dept = defaultIfBlank(project == null ? null : project.getDepartment(), budget.getDepartment());
                String leader = defaultIfBlank(project == null ? null : project.getLeader(), budget.getLeader());
                Integer budgetYear = budget.getYear() != null ? budget.getYear() : resolveProjectYear(project);
                BigDecimal totalBudget = defaultDecimal(budget.getTotalBudget());
                BigDecimal usedAmount = resolveBudgetUsedAmount(project == null ? budget.getProjectId() : project.getId());
                BigDecimal balance = totalBudget.subtract(usedAmount);
                String usageRate = String.valueOf(calcRate(usedAmount, totalBudget));
                String statusText = switch (defaultIfBlank(trimToNull(budget.getStatus()), "draft")) {
                    case "draft" -> "草稿";
                    case "pending" -> "待审核";
                    case "reviewing" -> "审核中";
                    case "approved" -> "已通过";
                    case "rejected" -> "已驳回";
                    default -> "未知";
                };
                String remark = normalizeBudgetRemark(budget.getRemark());

                Row row = summarySheet.createRow(summaryRowIdx++);
                setCell(row, 0, i + 1, dataStyle);
                setCell(row, 1, projectCode, dataStyle);
                setCell(row, 2, projectName, dataStyle);
                setCell(row, 3, dept, dataStyle);
                setCell(row, 4, leader, dataStyle);
                setCell(row, 5, totalBudget.doubleValue(), moneyStyle);
                setCell(row, 6, usedAmount.doubleValue(), moneyStyle);
                setCell(row, 7, balance.doubleValue(), moneyStyle);
                setCell(row, 8, usageRate, percentStyle);
                setCell(row, 9, budgetYear, dataStyle);
                setCell(row, 10, statusText, dataStyle);
                setCell(row, 11, remark, dataStyle);
            }

            summarySheet.setColumnWidth(0, 1800);
            summarySheet.setColumnWidth(1, 4000);
            summarySheet.setColumnWidth(2, 6000);
            summarySheet.setColumnWidth(3, 4000);
            summarySheet.setColumnWidth(4, 3000);
            summarySheet.setColumnWidth(5, 4200);
            summarySheet.setColumnWidth(6, 4200);
            summarySheet.setColumnWidth(7, 4200);
            summarySheet.setColumnWidth(8, 3000);
            summarySheet.setColumnWidth(9, 2500);
            summarySheet.setColumnWidth(10, 3000);
            summarySheet.setColumnWidth(11, 5000);

            // ========== Sheet 2: 预算明细 ==========
            Sheet detailSheet = wb.createSheet("预算明细");
            String[] detailHeaders = {"序号", "项目编号", "项目名称", "支出类别", "预算金额(万元)",
                    "已使用(万元)", "剩余(万元)", "说明"};
            Row detailHeaderRow = detailSheet.createRow(0);
            for (int i = 0; i < detailHeaders.length; i++) {
                Cell cell = detailHeaderRow.createCell(i);
                cell.setCellValue(detailHeaders[i]);
                cell.setCellStyle(headerStyle);
            }

            int detailRowIdx = 1;
            int seq = 0;
            for (FundBudget budget : filtered) {
                ProjProject project = projProjectRepository.findById(budget.getProjectId()).orElse(null);
                String projectCode = defaultIfBlank(project == null ? null : project.getCode(), budget.getProjectCode());
                String projectName = defaultIfBlank(project == null ? null : project.getName(), budget.getProjectName());

                List<FundBudgetItem> items = fundBudgetItemRepository
                        .findByBudgetIdOrderBySortOrderAscIdAsc(budget.getId());
                for (FundBudgetItem item : items) {
                    seq++;
                    String categoryLabel = getExpenseCategoryLabel(
                            defaultIfBlank(normalizeExpenseCategory(item.getCategory()), "other"));
                    BigDecimal itemBudget = defaultDecimal(item.getBudgetAmount());
                    BigDecimal itemUsed = calcBudgetItemUsedAmount(item);
                    BigDecimal itemBalance = itemBudget.subtract(itemUsed);
                    String desc = normalizeBudgetItemDescription(item.getDescription(), item.getCategory());

                    Row row = detailSheet.createRow(detailRowIdx++);
                    setCell(row, 0, seq, dataStyle);
                    setCell(row, 1, projectCode, dataStyle);
                    setCell(row, 2, projectName, dataStyle);
                    setCell(row, 3, categoryLabel, dataStyle);
                    setCell(row, 4, itemBudget.doubleValue(), moneyStyle);
                    setCell(row, 5, itemUsed.doubleValue(), moneyStyle);
                    setCell(row, 6, itemBalance.doubleValue(), moneyStyle);
                    setCell(row, 7, desc, dataStyle);
                }
            }

            detailSheet.setColumnWidth(0, 1800);
            detailSheet.setColumnWidth(1, 4000);
            detailSheet.setColumnWidth(2, 6000);
            detailSheet.setColumnWidth(3, 5000);
            detailSheet.setColumnWidth(4, 4200);
            detailSheet.setColumnWidth(5, 4200);
            detailSheet.setColumnWidth(6, 4200);
            detailSheet.setColumnWidth(7, 6000);

            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            wb.write(bos);
            return bos.toByteArray();
        } catch (IOException e) {
            throw new BizException(500, "生成Excel文件失败: " + e.getMessage());
        }
    }

    // Helper methods for Excel cell creation
    private void setCell(Row row, int col, String value, CellStyle style) {
        Cell cell = row.createCell(col);
        cell.setCellValue(value == null ? "" : value);
        cell.setCellStyle(style);
    }

    private void setCell(Row row, int col, double value, CellStyle style) {
        Cell cell = row.createCell(col);
        cell.setCellValue(value);
        cell.setCellStyle(style);
    }

    private void setCell(Row row, int col, int value, CellStyle style) {
        Cell cell = row.createCell(col);
        cell.setCellValue(value);
        cell.setCellStyle(style);
    }

    @Override
    public byte[] exportReimbursement(Map<String, String> queryParams) {
        assertFundReadPermission();
        String keyword = trimToNull(queryParams.get("keyword"));
        Long projectId = asLong(queryParams.get("projectId"));
        String status = trimToNull(queryParams.get("status"));
        String category = normalizeExpenseCategory(queryParams.get("category"));
        String department = trimToNull(queryParams.get("department"));
        LocalDate startDate = asLocalDate(queryParams.get("startDate"));
        LocalDate endDate = asLocalDate(queryParams.get("endDate"));

        Stream<FundReimbursement> stream = fundReimbursementRepository.findAllByOrderByIdDesc().stream()
                .filter(this::canReadReimbursement);

        if (StringUtils.hasText(keyword)) {
            stream = stream.filter(item -> containsIgnoreCase(item.getProjectName(), keyword)
                    || containsIgnoreCase(item.getApplicant(), keyword)
                    || containsIgnoreCase(item.getReason(), keyword)
                    || containsIgnoreCase(item.getDepartment(), keyword));
        }
        if (projectId != null) {
            stream = stream.filter(item -> Objects.equals(item.getProjectId(), projectId));
        }
        if (StringUtils.hasText(status)) {
            stream = stream.filter(item -> status.equals(item.getStatus()));
        }
        if (StringUtils.hasText(category)) {
            stream = stream.filter(item -> category.equals(normalizeExpenseCategory(item.getCategory())));
        }
        if (StringUtils.hasText(department)) {
            stream = stream.filter(item -> department.equals(item.getDepartment()));
        }
        if (startDate != null) {
            stream = stream.filter(item -> {
                LocalDate date = resolveReimbursementDate(item);
                return date != null && !date.isBefore(startDate);
            });
        }
        if (endDate != null) {
            stream = stream.filter(item -> {
                LocalDate date = resolveReimbursementDate(item);
                return date != null && !date.isAfter(endDate);
            });
        }

        List<FundReimbursement> list = stream.toList();

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("报销数据");
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setFontHeightInPoints((short) 11);
            headerStyle.setFont(headerFont);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);

            CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            dataStyle.setBorderTop(BorderStyle.THIN);
            dataStyle.setBorderBottom(BorderStyle.THIN);
            dataStyle.setBorderLeft(BorderStyle.THIN);
            dataStyle.setBorderRight(BorderStyle.THIN);

            CellStyle moneyStyle = workbook.createCellStyle();
            moneyStyle.cloneStyleFrom(dataStyle);
            moneyStyle.setAlignment(HorizontalAlignment.RIGHT);

            DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");

            Row headerRow = sheet.createRow(0);
            String[] headers = {"序号", "报销编号", "所属项目", "申请人", "科室", "支出类别",
                    "报销金额", "状态", "申请日期", "支出日期", "报销事由", "备注", "审核意见"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowIdx = 1;
            for (FundReimbursement item : list) {
                Row row = sheet.createRow(rowIdx);
                String itemCategory = normalizeExpenseCategory(item.getCategory());
                String statusLabel = getReimbursementStatusLabel(item.getStatus());

                setCell(row, 0, rowIdx, dataStyle);
                setCell(row, 1, item.getCode(), dataStyle);
                setCell(row, 2, item.getProjectName(), dataStyle);
                setCell(row, 3, item.getApplicant(), dataStyle);
                setCell(row, 4, item.getDepartment(), dataStyle);
                setCell(row, 5, getExpenseCategoryLabel(itemCategory), dataStyle);
                setCell(row, 6, defaultDecimal(item.getAmount()).doubleValue(), moneyStyle);
                setCell(row, 7, statusLabel, dataStyle);
                setCell(row, 8, item.getApplyTime() != null ? item.getApplyTime().format(dateFmt) : "", dataStyle);
                setCell(row, 9, item.getExpenseDate() != null ? item.getExpenseDate().format(dateFmt) : "", dataStyle);
                setCell(row, 10, item.getReason(), dataStyle);
                setCell(row, 11, item.getRemark(), dataStyle);
                setCell(row, 12, item.getApproveRemark(), dataStyle);
                rowIdx++;
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            workbook.write(bos);
            return bos.toByteArray();
        } catch (IOException e) {
            throw new BizException(500, "导出报销数据失败: " + e.getMessage());
        }
    }

    private String getReimbursementStatusLabel(String status) {
        return switch (status) {
            case "draft" -> "草稿";
            case "pending" -> "待审核";
            case "reviewing" -> "复审中";
            case "approved" -> "已通过";
            case "rejected" -> "已驳回";
            case "paid" -> "已支付";
            default -> status;
        };
    }

    @Override
    public List<Map<String, Object>> getExpenseCategories() {
        assertFundReadPermission();
        return loadFundDictOptions(defaultExpenseCategoryOptions(), "fund_subject", "fund_expense_category");
    }

    @Override
    public List<Map<String, Object>> getFundSources() {
        assertFundReadPermission();
        return loadFundDictOptions(defaultFundSourceOptions(), "fund_source");
    }

    private FundBudget getBudgetOrThrow(Long id) {
        FundBudget budget = fundBudgetRepository.findById(id)
                .orElseThrow(() -> new BizException(404, "budget not found"));
        ProjProject project = getProjectOrThrow(budget.getProjectId());
        assertProjectReadable(project);
        return budget;
    }

    private FundArrival getArrivalOrThrow(Long id) {
        FundArrival arrival = fundArrivalRepository.findById(id)
                .orElseThrow(() -> new BizException(404, "arrival record not found"));
        ProjProject project = getProjectOrThrow(arrival.getProjectId());
        assertProjectReadable(project);
        return arrival;
    }

    private FundReimbursement getReimbursementOrThrow(Long id) {
        FundReimbursement reimbursement = fundReimbursementRepository.findById(id)
                .orElseThrow(() -> new BizException(404, "reimbursement not found"));
        ProjProject project = getProjectOrThrow(reimbursement.getProjectId());
        assertProjectReadable(project);
        return reimbursement;
    }

    private FundWarning getWarningOrThrow(Long id) {
        FundWarning warning = fundWarningRepository.findById(id)
                .orElseThrow(() -> new BizException(404, "warning not found"));
        if (!canReadWarning(warning)) {
            throw new BizException(403, "No permission to access warning");
        }
        return warning;
    }

    private FundWarningRule getWarningRuleOrThrow(Long id) {
        return fundWarningRuleRepository.findById(id)
                .orElseThrow(() -> new BizException(404, "warning rule not found"));
    }

    private ProjProject getProjectOrThrow(Long id) {
        ProjProject project = projProjectRepository.findById(id)
                .orElseThrow(() -> new BizException(404, "project not found"));
        assertProjectReadable(project);
        return project;
    }

    private BigDecimal resolveProjectBudget(ProjProject project) {
        if (project == null || project.getId() == null) {
            return ZERO;
        }
        List<FundBudget> budgets = fundBudgetRepository.findByProjectIdOrderByIdDesc(project.getId());
        for (FundBudget budget : budgets) {
            if (isApprovedBudgetStatus(budget.getStatus())) {
                return defaultDecimal(budget.getTotalBudget());
            }
        }
        if (!budgets.isEmpty()) {
            BigDecimal latestBudget = defaultDecimal(budgets.get(0).getTotalBudget());
            if (latestBudget.compareTo(BigDecimal.ZERO) > 0) {
                return latestBudget;
            }
        }
        BigDecimal budget = defaultDecimal(project.getApprovedBudget());
        if (budget.compareTo(BigDecimal.ZERO) <= 0) {
            budget = defaultDecimal(project.getBudget());
        }
        return budget;
    }

    private BigDecimal resolveProjectArrival(ProjProject project) {
        if (project == null || project.getId() == null) {
            return ZERO;
        }
        BigDecimal total = ZERO;
        for (FundArrival arrival : fundArrivalRepository.findByProjectIdOrderByIdDesc(project.getId())) {
            if (!isConfirmedArrivalStatus(arrival.getStatus())) {
                continue;
            }
            total = total.add(effectiveConfirmedAmount(arrival));
        }
        if (total.compareTo(BigDecimal.ZERO) > 0) {
            return total;
        }
        return defaultDecimal(project.getReceived());
    }

    private BigDecimal resolveProjectExpense(ProjProject project) {
        if (project == null || project.getId() == null) {
            return ZERO;
        }
        BigDecimal total = ZERO;
        for (FundReimbursement reimbursement : fundReimbursementRepository.findByProjectIdOrderByIdDesc(project.getId())) {
            if (!isApprovedReimbursementStatus(reimbursement.getStatus())) {
                continue;
            }
            total = total.add(defaultDecimal(reimbursement.getAmount()));
        }
        if (total.compareTo(BigDecimal.ZERO) > 0) {
            return total;
        }
        return defaultDecimal(project.getSpent());
    }

    private BigDecimal calcRate(BigDecimal part, BigDecimal total) {
        BigDecimal safeTotal = defaultDecimal(total);
        if (safeTotal.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal rate = defaultDecimal(part).multiply(HUNDRED)
                .divide(safeTotal, 1, RoundingMode.HALF_UP);
        if (rate.compareTo(BigDecimal.ZERO) < 0) {
            return BigDecimal.ZERO;
        }
        return rate;
    }

    private List<YearMonth> recentMonths(int count) {
        int safeCount = Math.max(1, count);
        YearMonth current = YearMonth.now();
        List<YearMonth> months = new ArrayList<>();
        for (int i = safeCount - 1; i >= 0; i--) {
            months.add(current.minusMonths(i));
        }
        return months;
    }

    private List<TrendBucket> buildTrendBuckets(String type) {
        String normalizedType = defaultIfBlank(trimToNull(type), "month").toLowerCase(Locale.ROOT);
        return switch (normalizedType) {
            case "quarter" -> buildQuarterTrendBuckets(8);
            case "year" -> buildYearTrendBuckets(5);
            default -> buildMonthTrendBuckets(12);
        };
    }

    private List<TrendBucket> buildMonthTrendBuckets(int count) {
        int safeCount = Math.max(1, count);
        YearMonth current = YearMonth.now();
        List<TrendBucket> buckets = new ArrayList<>();
        for (int offset = safeCount - 1; offset >= 0; offset--) {
            YearMonth month = current.minusMonths(offset);
            buckets.add(new TrendBucket(buckets.size(), month.toString(), month.atDay(1), month.atEndOfMonth()));
        }
        return buckets;
    }

    private List<TrendBucket> buildQuarterTrendBuckets(int count) {
        int safeCount = Math.max(1, count);
        LocalDate current = LocalDate.now();
        int currentQuarter = (current.getMonthValue() - 1) / 3 + 1;
        int currentYear = current.getYear();
        List<TrendBucket> buckets = new ArrayList<>();
        for (int offset = safeCount - 1; offset >= 0; offset--) {
            int quarterIndex = currentQuarter - offset;
            int year = currentYear;
            while (quarterIndex <= 0) {
                quarterIndex += 4;
                year--;
            }
            while (quarterIndex > 4) {
                quarterIndex -= 4;
                year++;
            }
            int startMonth = (quarterIndex - 1) * 3 + 1;
            LocalDate start = LocalDate.of(year, startMonth, 1);
            LocalDate end = start.plusMonths(3).minusDays(1);
            buckets.add(new TrendBucket(buckets.size(), year + "-Q" + quarterIndex, start, end));
        }
        return buckets;
    }

    private List<TrendBucket> buildYearTrendBuckets(int count) {
        int safeCount = Math.max(1, count);
        int currentYear = LocalDate.now().getYear();
        List<TrendBucket> buckets = new ArrayList<>();
        for (int offset = safeCount - 1; offset >= 0; offset--) {
            int year = currentYear - offset;
            buckets.add(new TrendBucket(buckets.size(), String.valueOf(year),
                    LocalDate.of(year, 1, 1), LocalDate.of(year, 12, 31)));
        }
        return buckets;
    }

    private TrendBucket findTrendBucket(List<TrendBucket> buckets, LocalDate date) {
        if (date == null) {
            return null;
        }
        for (TrendBucket bucket : buckets) {
            if (bucket.contains(date)) {
                return bucket;
            }
        }
        return null;
    }

    private static final class TrendBucket {
        private final int index;
        private final String label;
        private final LocalDate start;
        private final LocalDate end;

        private TrendBucket(int index, String label, LocalDate start, LocalDate end) {
            this.index = index;
            this.label = label;
            this.start = start;
            this.end = end;
        }

        private boolean contains(LocalDate date) {
            return date != null && !date.isBefore(start) && !date.isAfter(end);
        }
    }

    private Map<String, Object> buildDepartmentTrendData(Set<Long> projectIds) {
        List<YearMonth> months = recentMonths(6);
        List<String> labels = new ArrayList<>();
        List<BigDecimal> expense = new ArrayList<>();
        List<BigDecimal> arrival = new ArrayList<>();

        List<FundReimbursement> reimbursements = fundReimbursementRepository.findAllByOrderByIdDesc();
        List<FundArrival> arrivals = fundArrivalRepository.findAllByOrderByIdDesc();

        for (YearMonth month : months) {
            labels.add(month.toString());

            BigDecimal monthExpense = ZERO;
            for (FundReimbursement reimbursement : reimbursements) {
                if (!projectIds.contains(reimbursement.getProjectId())) {
                    continue;
                }
                if (!isApprovedReimbursementStatus(reimbursement.getStatus())) {
                    continue;
                }
                LocalDate date = resolveReimbursementDate(reimbursement);
                if (date != null && month.equals(YearMonth.from(date))) {
                    monthExpense = monthExpense.add(defaultDecimal(reimbursement.getAmount()));
                }
            }
            expense.add(monthExpense);

            BigDecimal monthArrival = ZERO;
            for (FundArrival fundArrival : arrivals) {
                if (!projectIds.contains(fundArrival.getProjectId())) {
                    continue;
                }
                if (!isConfirmedArrivalStatus(fundArrival.getStatus())) {
                    continue;
                }
                LocalDate date = resolveArrivalDate(fundArrival);
                if (date != null && month.equals(YearMonth.from(date))) {
                    monthArrival = monthArrival.add(effectiveConfirmedAmount(fundArrival));
                }
            }
            arrival.add(monthArrival);
        }

        Map<String, Object> map = new LinkedHashMap<>();
        map.put("months", labels);
        map.put("expense", expense);
        map.put("arrival", arrival);
        return map;
    }

    private void bootstrapBudgetsFromProjectsIfEmpty() {
        Set<Long> existingProjectIds = fundBudgetRepository.findAll().stream()
                .map(FundBudget::getProjectId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        List<ProjProject> projects = projProjectRepository.findAll(Sort.by(Sort.Direction.ASC, "id"));
        for (ProjProject project : projects) {
            if (project == null || project.getId() == null || existingProjectIds.contains(project.getId())) {
                continue;
            }
            FundBudget budget = new FundBudget();
            budget.setProjectId(project.getId());
            budget.setProjectCode(project.getCode());
            budget.setProjectName(project.getName());
            budget.setDepartment(project.getDepartment());
            budget.setLeader(project.getLeader());
            budget.setYear(resolveProjectYear(project));
            budget.setTotalBudget(resolveProjectBudget(project));
            budget.setUsedAmount(resolveProjectExpense(project));
            budget.setStatus(inferBudgetStatus(defaultIfBlank(trimToNull(project.getStatus()), "draft")));
            budget.setRemark("系统自动从项目生成");
            budget.setCreatedBy("system");
            budget.setUpdatedBy("system");
            FundBudget saved = fundBudgetRepository.save(budget);

            FundBudgetItem item = new FundBudgetItem();
            item.setBudgetId(saved.getId());
            item.setCategory("other");
            item.setBudgetAmount(defaultDecimal(saved.getTotalBudget()));
            item.setDescription("系统自动生成");
            item.setSortOrder(1);
            fundBudgetItemRepository.save(item);
            existingProjectIds.add(project.getId());
        }
    }

    private void fillBudgetFromPayload(FundBudget budget, Map<String, Object> payload, ProjProject project) {
        budget.setProjectId(project.getId());
        budget.setProjectCode(project.getCode());
        budget.setProjectName(project.getName());
        budget.setDepartment(project.getDepartment());
        budget.setLeader(project.getLeader());

        Integer year = parseNullableInt(asString(payload.get("year")));
        budget.setYear(year == null ? resolveProjectYear(project) : year);

        BigDecimal totalBudget = asDecimal(payload.get("totalBudget"));
        if (totalBudget == null && payload.containsKey("items")) {
            totalBudget = sumBudgetItemAmount(payload.get("items"));
        }
        if (totalBudget == null) {
            totalBudget = resolveProjectBudget(project);
        }
        budget.setTotalBudget(defaultDecimal(totalBudget));

        if (payload.containsKey("usedAmount")) {
            budget.setUsedAmount(defaultDecimal(asDecimal(payload.get("usedAmount"))));
        } else if (budget.getUsedAmount() == null) {
            budget.setUsedAmount(resolveProjectExpense(project));
        }

        String status = trimToNull(asString(payload.get("status")));
        if (StringUtils.hasText(status)) {
            budget.setStatus(status);
        }
        if (!StringUtils.hasText(budget.getStatus())) {
            budget.setStatus("draft");
        }
        budget.setRemark(asString(payload.get("remark")));
    }

    private void replaceBudgetItems(Long budgetId, Object rawItems) {
        fundBudgetItemRepository.deleteByBudgetId(budgetId);
        List<Map<String, Object>> items = readAnyToListMap(rawItems);
        int index = 1;
        for (Map<String, Object> item : items) {
            FundBudgetItem entity = new FundBudgetItem();
            entity.setBudgetId(budgetId);
            entity.setCategory(defaultIfBlank(normalizeExpenseCategory(asString(item.get("category"))), "other"));
            entity.setBudgetAmount(defaultDecimal(asDecimal(item.get("budgetAmount"))));
            entity.setDescription(asString(item.get("description")));
            entity.setSortOrder(parseInt(asString(item.get("sortOrder")), index));
            fundBudgetItemRepository.save(entity);
            index++;
        }
    }

    private void refreshBudgetUsedAmount(FundBudget budget, ProjProject project) {
        BigDecimal used = resolveProjectExpense(project);
        BigDecimal approvedSpent = ZERO;
        for (FundReimbursement reimbursement : fundReimbursementRepository.findAllByOrderByIdDesc()) {
            if (!Objects.equals(reimbursement.getProjectId(), project.getId())) {
                continue;
            }
            if (!isApprovedReimbursementStatus(reimbursement.getStatus())) {
                continue;
            }
            approvedSpent = approvedSpent.add(defaultDecimal(reimbursement.getAmount()));
        }
        if (approvedSpent.compareTo(BigDecimal.ZERO) > 0) {
            used = approvedSpent;
        }
        budget.setUsedAmount(used);
        if (defaultDecimal(budget.getTotalBudget()).compareTo(BigDecimal.ZERO) <= 0) {
            budget.setTotalBudget(sumBudgetItemAmount(budget.getId()));
        }
    }

    private void applyBudgetToProject(FundBudget budget, ProjProject project) {
        BigDecimal totalBudget = defaultDecimal(budget.getTotalBudget());
        project.setBudget(totalBudget);
        project.setApprovedBudget(totalBudget);
        if (project.getReceived() == null) {
            project.setReceived(BigDecimal.ZERO);
        }
        if (project.getSpent() == null) {
            project.setSpent(BigDecimal.ZERO);
        }
        project.setUpdatedBy(currentUsername());
        projProjectRepository.save(project);
    }

    private boolean hasPendingBudgetAdjustments(Long budgetId) {
        return countPendingBudgetAdjustments(budgetId) > 0;
    }

    private long countPendingBudgetAdjustments(Long budgetId) {
        if (budgetId == null) {
            return 0L;
        }
        return fundBudgetAdjustmentRepository.findByBudgetIdOrderByIdDesc(budgetId).stream()
                .filter(this::isPendingBudgetAdjustment)
                .count();
    }

    private boolean isPendingBudgetAdjustment(FundBudgetAdjustment adjustment) {
        if (adjustment == null) {
            return false;
        }
        String status = defaultIfBlank(trimToNull(adjustment.getStatus()), "pending");
        return "pending".equals(status) || "reviewing".equals(status);
    }

    private String resolveBudgetReviewStatus(FundBudget budget, boolean adjustmentReviewPending) {
        String actualStatus = defaultIfBlank(trimToNull(budget == null ? null : budget.getStatus()), "draft");
        return adjustmentReviewPending ? "pending" : actualStatus;
    }

    private LocalDateTime resolveBudgetReviewSortTime(FundBudget budget, boolean adjustmentReviewPending) {
        if (budget == null) {
            return null;
        }
        if (adjustmentReviewPending) {
            LocalDateTime latestAdjustmentTime = latestPendingBudgetAdjustmentTime(budget.getId());
            if (latestAdjustmentTime != null) {
                return latestAdjustmentTime;
            }
        }
        if (budget.getSubmitTime() != null) {
            return budget.getSubmitTime();
        }
        if (budget.getReviewTime() != null) {
            return budget.getReviewTime();
        }
        if (budget.getUpdatedAt() != null) {
            return budget.getUpdatedAt();
        }
        return budget.getCreatedAt();
    }

    private LocalDateTime latestPendingBudgetAdjustmentTime(Long budgetId) {
        if (budgetId == null) {
            return null;
        }
        return fundBudgetAdjustmentRepository.findByBudgetIdOrderByIdDesc(budgetId).stream()
                .filter(this::isPendingBudgetAdjustment)
                .map(FundBudgetAdjustment::getCreatedAt)
                .filter(Objects::nonNull)
                .max(LocalDateTime::compareTo)
                .orElse(null);
    }

    private void reviewBudgetAdjustments(FundBudget budget, ProjProject project, Map<String, Object> payload, String ip) {
        if (!FUND_FINAL_REVIEW_ROLES.contains(currentRole())) {
            throw new BizException(403, "Only finance staff can review budget adjustment");
        }
        List<FundBudgetAdjustment> pendingAdjustments = fundBudgetAdjustmentRepository
                .findByBudgetIdOrderByIdDesc(budget.getId()).stream()
                .filter(this::isPendingBudgetAdjustment)
                .sorted(Comparator.comparing(FundBudgetAdjustment::getId))
                .collect(Collectors.toList());
        if (pendingAdjustments.isEmpty()) {
            throw new BizException(400, "No pending budget adjustment found");
        }

        String result = trimToNull(asString(payload.get("result")));
        if (!StringUtils.hasText(result)) {
            result = trimToNull(asString(payload.get("status")));
        }
        if (!StringUtils.hasText(result)) {
            throw new BizException(400, "review result is required");
        }
        if (!"approved".equals(result) && !"rejected".equals(result)) {
            throw new BizException(400, "budget adjustment review only supports approved or rejected");
        }

        String reviewComment = defaultIfBlank(trimToNull(asString(payload.get("comment"))),
                trimToNull(asString(payload.get("remark"))));
        String reviewer = currentDisplayName();
        LocalDateTime reviewTime = LocalDateTime.now();

        for (FundBudgetAdjustment adjustment : pendingAdjustments) {
            adjustment.setStatus(result);
            adjustment.setReviewer(reviewer);
            adjustment.setReviewTime(reviewTime);
            adjustment.setReviewComment(reviewComment);
            if ("approved".equals(result)) {
                applyBudgetAdjustmentToBudget(budget, adjustment);
            }
        }

        fundBudgetAdjustmentRepository.saveAll(pendingAdjustments);

        if ("approved".equals(result)) {
            refreshBudgetUsedAmount(budget, project);
            budget.setUpdatedBy(currentUsername());
            FundBudget saved = fundBudgetRepository.save(budget);
            applyBudgetToProject(saved, project);
            promoteProjectToProcessingWhenReady(project);
        }
        refreshWarningsForProject(budget.getProjectId());

        String target = pendingAdjustments.stream()
                .map(FundBudgetAdjustment::getId)
                .map(String::valueOf)
                .collect(Collectors.joining(",", "[", "]"));
        systemLogService.recordOper("fund", "budget-adjust-review", "审核预算调整", 1,
                String.valueOf(payload),
                "{\"budgetId\":" + budget.getId() + ",\"adjustmentIds\":" + target + "}", ip);
    }

    private BigDecimal resolveBudgetUsedAmount(Long projectId) {
        if (projectId == null) {
            return ZERO;
        }
        ProjProject project = projProjectRepository.findById(projectId).orElse(null);
        return resolveProjectExpense(project);
    }

    private String normalizeBudgetRemark(String remark) {
        String value = trimToNull(remark);
        if (!StringUtils.hasText(value)) {
            return value;
        }
        if ("auto generated from project".equalsIgnoreCase(value) || "绯荤粺鑷姩浠庨」鐩敓鎴�".equals(value)) {
            return "系统自动从项目生成";
        }
        return value;
    }

    private String normalizeBudgetItemDescription(String description, String category) {
        String value = trimToNull(description);
        if (!StringUtils.hasText(value)) {
            return value;
        }
        if ("auto generated".equalsIgnoreCase(value) || "绯荤粺鑷姩鐢熸垚".equals(value)) {
            return "系统自动生成";
        }
        if ("auto generated by adjustment".equalsIgnoreCase(value) || "棰勭畻璋冩暣鑷姩鐢熸垚".equals(value)) {
            return "预算调整自动生成";
        }
        String normalizedCategory = normalizeExpenseCategory(value);
        if (StringUtils.hasText(normalizedCategory)) {
            return getExpenseCategoryLabel(normalizedCategory);
        }
        String currentCategory = normalizeExpenseCategory(category);
        if (StringUtils.hasText(currentCategory)
                && currentCategory.equals(normalizeExpenseCategory(value.toLowerCase(Locale.ROOT)))) {
            return getExpenseCategoryLabel(currentCategory);
        }
        return value;
    }

    private String normalizeBudgetReviewComment(String reviewComment) {
        String value = trimToNull(reviewComment);
        if (!StringUtils.hasText(value)) {
            return value;
        }
        if ("auto approved by system".equalsIgnoreCase(value)) {
            return "系统自动审批通过";
        }
        return value;
    }

    private Map<String, Object> toBudgetListMap(FundBudget budget, boolean adjustmentReviewPending) {
        ProjProject project = projProjectRepository.findById(budget.getProjectId()).orElse(null);
        String projectCode = defaultIfBlank(project == null ? null : project.getCode(), budget.getProjectCode());
        String projectName = defaultIfBlank(project == null ? null : project.getName(), budget.getProjectName());
        String department = defaultIfBlank(project == null ? null : project.getDepartment(), budget.getDepartment());
        String leader = defaultIfBlank(project == null ? null : project.getLeader(), budget.getLeader());
        Integer year = budget.getYear() != null ? budget.getYear() : resolveProjectYear(project);
        BigDecimal usedAmount = resolveBudgetUsedAmount(project == null ? budget.getProjectId() : project.getId());
        BigDecimal totalBudget = defaultDecimal(budget.getTotalBudget());
        String actualStatus = defaultIfBlank(trimToNull(budget.getStatus()), "draft");
        String displayStatus = adjustmentReviewPending ? "pending" : actualStatus;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", budget.getId());
        map.put("projectId", budget.getProjectId());
        map.put("projectCode", projectCode);
        map.put("projectName", projectName);
        map.put("department", department);
        map.put("leader", leader);
        map.put("year", year);
        map.put("totalBudget", totalBudget);
        map.put("usedAmount", usedAmount);
        map.put("balance", totalBudget.subtract(usedAmount));
        map.put("usageRate", calcRate(usedAmount, totalBudget));
        map.put("status", displayStatus);
        map.put("budgetStatus", actualStatus);
        map.put("reviewMode", adjustmentReviewPending ? "adjustment" : "budget");
        map.put("adjustmentPendingCount", countPendingBudgetAdjustments(budget.getId()));
        map.put("submitTime", formatDateTime(budget.getSubmitTime()));
        map.put("reviewTime", formatDateTime(budget.getReviewTime()));
        map.put("reviewer", budget.getReviewer());
        map.put("createdAt", formatDateTime(budget.getCreatedAt()));
        map.put("updatedAt", formatDateTime(budget.getUpdatedAt()));
        return map;
    }

    private Map<String, Object> toBudgetDetailMap(FundBudget budget) {
        Map<String, Object> map = toBudgetListMap(budget, false);
        map.put("remark", normalizeBudgetRemark(budget.getRemark()));
        map.put("reviewComment", normalizeBudgetReviewComment(budget.getReviewComment()));
        return map;
    }

    private Map<String, Object> toBudgetItemMap(FundBudgetItem item) {
        String category = defaultIfBlank(normalizeExpenseCategory(item.getCategory()), "other");
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", item.getId());
        map.put("budgetId", item.getBudgetId());
        map.put("category", category);
        map.put("categoryLabel", getExpenseCategoryLabel(category));
        map.put("budgetAmount", defaultDecimal(item.getBudgetAmount()));
        map.put("usedAmount", calcBudgetItemUsedAmount(item));
        map.put("description", normalizeBudgetItemDescription(item.getDescription(), category));
        map.put("sortOrder", item.getSortOrder());
        return map;
    }

    private BigDecimal calcBudgetItemUsedAmount(FundBudgetItem item) {
        Optional<FundBudget> budgetOptional = fundBudgetRepository.findById(item.getBudgetId());
        if (budgetOptional.isEmpty()) {
            return ZERO;
        }
        Long projectId = budgetOptional.get().getProjectId();
        String category = defaultIfBlank(normalizeExpenseCategory(item.getCategory()), "other");
        BigDecimal used = ZERO;
        for (FundReimbursement reimbursement : fundReimbursementRepository.findAllByOrderByIdDesc()) {
            if (!Objects.equals(projectId, reimbursement.getProjectId())) {
                continue;
            }
            if (!isApprovedReimbursementStatus(reimbursement.getStatus())) {
                continue;
            }
            if (!category.equals(defaultIfBlank(normalizeExpenseCategory(reimbursement.getCategory()), "other"))) {
                continue;
            }
            used = used.add(defaultDecimal(reimbursement.getAmount()));
        }
        return used;
    }

    private void applyBudgetAdjustmentToBudget(FundBudget budget, FundBudgetAdjustment adjustment) {
        BigDecimal amount = defaultDecimal(adjustment.getAmount());
        String adjustType = defaultIfBlank(adjustment.getAdjustType(), "increase");
        if ("decrease".equals(adjustType)) {
            budget.setTotalBudget(defaultDecimal(budget.getTotalBudget()).subtract(amount).max(BigDecimal.ZERO));
            adjustBudgetItemAmount(budget.getId(), adjustment.getCategory(), amount.negate());
        } else if ("transfer".equals(adjustType)) {
            transferBudgetItemAmount(budget.getId(), adjustment.getCategory(), adjustment.getTargetCategory(), amount);
        } else {
            budget.setTotalBudget(defaultDecimal(budget.getTotalBudget()).add(amount));
            adjustBudgetItemAmount(budget.getId(), adjustment.getCategory(), amount);
        }
    }

    private void adjustBudgetItemAmount(Long budgetId, String category, BigDecimal delta) {
        String normalizedCategory = normalizeExpenseCategory(category);
        if (!StringUtils.hasText(normalizedCategory)) {
            return;
        }
        List<FundBudgetItem> items = fundBudgetItemRepository.findByBudgetIdOrderBySortOrderAscIdAsc(budgetId);
        FundBudgetItem target = items.stream()
                .filter(item -> normalizedCategory.equals(normalizeExpenseCategory(item.getCategory())))
                .findFirst()
                .orElse(null);

        if (target == null && delta.compareTo(BigDecimal.ZERO) > 0) {
            target = new FundBudgetItem();
            target.setBudgetId(budgetId);
            target.setCategory(normalizedCategory);
            target.setDescription("预算调整自动生成");
            target.setSortOrder(items.size() + 1);
            target.setBudgetAmount(delta);
            fundBudgetItemRepository.save(target);
            return;
        }
        if (target != null) {
            BigDecimal amount = defaultDecimal(target.getBudgetAmount()).add(delta);
            if (amount.compareTo(BigDecimal.ZERO) < 0) {
                amount = BigDecimal.ZERO;
            }
            target.setBudgetAmount(amount);
            fundBudgetItemRepository.save(target);
        }
    }

    private void transferBudgetItemAmount(Long budgetId, String fromCategory, String toCategory, BigDecimal amount) {
        if (!StringUtils.hasText(fromCategory) || !StringUtils.hasText(toCategory) || fromCategory.equals(toCategory)) {
            return;
        }
        adjustBudgetItemAmount(budgetId, fromCategory, amount.negate());
        adjustBudgetItemAmount(budgetId, toCategory, amount);
    }

    private Map<String, Object> toBudgetAdjustmentMap(FundBudgetAdjustment adjustment) {
        String category = defaultIfBlank(normalizeExpenseCategory(adjustment.getCategory()), "other");
        String targetCategory = normalizeExpenseCategory(adjustment.getTargetCategory());
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", adjustment.getId());
        map.put("budgetId", adjustment.getBudgetId());
        map.put("adjustType", adjustment.getAdjustType());
        map.put("amount", defaultDecimal(adjustment.getAmount()));
        map.put("category", category);
        map.put("categoryLabel", getExpenseCategoryLabel(category));
        map.put("targetCategory", targetCategory);
        map.put("targetCategoryLabel", getExpenseCategoryLabel(targetCategory));
        map.put("reason", adjustment.getReason());
        map.put("status", adjustment.getStatus());
        map.put("applicant", adjustment.getApplicant());
        map.put("reviewer", adjustment.getReviewer());
        map.put("reviewTime", formatDateTime(adjustment.getReviewTime()));
        map.put("reviewComment", normalizeBudgetReviewComment(adjustment.getReviewComment()));
        map.put("createdAt", formatDateTime(adjustment.getCreatedAt()));
        return map;
    }

    private void fillArrivalFromPayload(FundArrival arrival, Map<String, Object> payload, ProjProject project) {
        arrival.setProjectId(project.getId());
        arrival.setProjectName(project.getName());
        arrival.setDepartment(project.getDepartment());

        if (payload.containsKey("arrivalCode")) {
            arrival.setArrivalCode(asString(payload.get("arrivalCode")));
        }
        String fundSource = normalizeFundSource(asString(payload.get("fundSource")));
        arrival.setFundSource(StringUtils.hasText(fundSource) ? fundSource : arrival.getFundSource());

        BigDecimal amount = asDecimal(payload.get("amount"));
        if (amount != null) {
            arrival.setAmount(amount.max(BigDecimal.ZERO));
        } else if (arrival.getAmount() == null) {
            arrival.setAmount(BigDecimal.ZERO);
        }

        LocalDate arrivalDate = asLocalDate(payload.get("arrivalDate"));
        if (arrivalDate != null) {
            arrival.setArrivalDate(arrivalDate);
        } else if (arrival.getArrivalDate() == null) {
            arrival.setArrivalDate(LocalDate.now());
        }

        arrival.setVoucherNo(asString(payload.get("voucherNo")));
        arrival.setBatch(asString(payload.get("batch")));
        arrival.setPayerUnit(asString(payload.get("payerUnit")));
        arrival.setRemark(asString(payload.get("remark")));

        String status = trimToNull(asString(payload.get("status")));
        if (StringUtils.hasText(status)) {
            arrival.setStatus(status);
        }
        if (!StringUtils.hasText(arrival.getStatus())) {
            arrival.setStatus("pending");
        }

        BigDecimal confirmedAmount = asDecimal(payload.get("confirmedAmount"));
        if (confirmedAmount != null) {
            arrival.setConfirmedAmount(confirmedAmount.max(BigDecimal.ZERO));
        }
        if ("confirmed".equals(arrival.getStatus())) {
            if (arrival.getConfirmedAmount() == null || arrival.getConfirmedAmount().compareTo(BigDecimal.ZERO) <= 0) {
                arrival.setConfirmedAmount(defaultDecimal(arrival.getAmount()));
            }
            if (arrival.getConfirmTime() == null) {
                arrival.setConfirmTime(LocalDateTime.now());
            }
        }
        if (payload.containsKey("confirmRemark")) {
            arrival.setConfirmRemark(asString(payload.get("confirmRemark")));
        }
    }

    private String generateArrivalCode() {
        while (true) {
            String timestamp = LocalDateTime.now().toString().replace("-", "")
                    .replace(":", "").replace("T", "").replace(".", "");
            String suffix = String.format("%03d", new Random().nextInt(1000));
            String code = "DZ" + timestamp.substring(0, Math.min(14, timestamp.length())) + suffix;
            if (fundArrivalRepository.findByArrivalCode(code).isEmpty()) {
                return code;
            }
        }
    }

    private void applyProjectReceivedDelta(Long projectId, BigDecimal delta) {
        if (projectId == null || delta == null || delta.compareTo(BigDecimal.ZERO) == 0) {
            return;
        }
        ProjProject project = projProjectRepository.findById(projectId).orElse(null);
        if (project == null) {
            return;
        }
        BigDecimal received = defaultDecimal(project.getReceived()).add(delta);
        if (received.compareTo(BigDecimal.ZERO) < 0) {
            received = BigDecimal.ZERO;
        }
        project.setReceived(received);
        project.setUpdatedBy(currentUsername());
        projProjectRepository.save(project);
    }

    private BigDecimal effectiveConfirmedAmount(FundArrival arrival) {
        if (arrival == null) {
            return BigDecimal.ZERO;
        }
        if (arrival.getConfirmedAmount() != null && arrival.getConfirmedAmount().compareTo(BigDecimal.ZERO) > 0) {
            return defaultDecimal(arrival.getConfirmedAmount());
        }
        return defaultDecimal(arrival.getAmount());
    }

    private Map<String, Object> toArrivalMap(FundArrival arrival) {
        String fundSource = defaultIfBlank(normalizeFundSource(arrival.getFundSource()), defaultIfBlank(arrival.getFundSource(), "other"));
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", arrival.getId());
        map.put("arrivalCode", arrival.getArrivalCode());
        map.put("projectId", arrival.getProjectId());
        map.put("projectName", arrival.getProjectName());
        map.put("department", arrival.getDepartment());
        map.put("fundSource", fundSource);
        map.put("fundSourceLabel", getFundSourceLabel(fundSource));
        map.put("amount", defaultDecimal(arrival.getAmount()));
        map.put("confirmedAmount", defaultDecimal(arrival.getConfirmedAmount()));
        map.put("effectiveConfirmedAmount", effectiveConfirmedAmount(arrival));
        map.put("arrivalDate", formatDate(arrival.getArrivalDate()));
        map.put("voucherNo", arrival.getVoucherNo());
        map.put("batch", arrival.getBatch());
        map.put("payerUnit", arrival.getPayerUnit());
        map.put("status", arrival.getStatus());
        map.put("confirmRemark", arrival.getConfirmRemark());
        map.put("confirmTime", formatDateTime(arrival.getConfirmTime()));
        map.put("createdBy", arrival.getCreatedBy());
        map.put("updatedBy", arrival.getUpdatedBy());
        map.put("remark", arrival.getRemark());
        map.put("createdAt", formatDateTime(arrival.getCreatedAt()));
        map.put("updatedAt", formatDateTime(arrival.getUpdatedAt()));
        return map;
    }

    private LocalDate resolveReimbursementDate(FundReimbursement reimbursement) {
        if (reimbursement.getExpenseDate() != null) {
            return reimbursement.getExpenseDate();
        }
        if (reimbursement.getApplyTime() != null) {
            return reimbursement.getApplyTime().toLocalDate();
        }
        if (reimbursement.getApproveTime() != null) {
            return reimbursement.getApproveTime().toLocalDate();
        }
        return reimbursement.getCreatedAt() == null ? null : reimbursement.getCreatedAt().toLocalDate();
    }

    private LocalDate resolveBudgetDate(FundBudget budget) {
        if (budget == null) {
            return null;
        }
        if (budget.getReviewTime() != null) {
            return budget.getReviewTime().toLocalDate();
        }
        if (budget.getSubmitTime() != null) {
            return budget.getSubmitTime().toLocalDate();
        }
        if (budget.getCreatedAt() != null) {
            return budget.getCreatedAt().toLocalDate();
        }
        if (budget.getYear() != null) {
            return LocalDate.of(budget.getYear(), 1, 1);
        }
        return null;
    }

    private LocalDate resolveArrivalDate(FundArrival arrival) {
        if (arrival == null) {
            return null;
        }
        if (arrival.getArrivalDate() != null) {
            return arrival.getArrivalDate();
        }
        if (arrival.getConfirmTime() != null) {
            return arrival.getConfirmTime().toLocalDate();
        }
        if (arrival.getCreatedAt() != null) {
            return arrival.getCreatedAt().toLocalDate();
        }
        return null;
    }

    private Map<String, Object> toReimbursementListMap(FundReimbursement reimbursement) {
        String category = defaultIfBlank(normalizeExpenseCategory(reimbursement.getCategory()), "other");
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", reimbursement.getId());
        map.put("code", reimbursement.getCode());
        map.put("projectId", reimbursement.getProjectId());
        map.put("projectName", reimbursement.getProjectName());
        map.put("department", reimbursement.getDepartment());
        map.put("applicant", reimbursement.getApplicant());
        map.put("category", category);
        map.put("categoryLabel", getExpenseCategoryLabel(category));
        map.put("amount", defaultDecimal(reimbursement.getAmount()));
        map.put("expenseDate", formatDate(reimbursement.getExpenseDate()));
        map.put("reason", reimbursement.getReason());
        map.put("status", reimbursement.getStatus());
        map.put("stage", resolveReimbursementStage(reimbursement.getStatus()));
        map.put("stageLabel", resolveReimbursementStageLabel(reimbursement.getStatus()));
        map.put("applyTime", formatDateTime(reimbursement.getApplyTime()));
        map.put("approver", reimbursement.getApprover());
        map.put("approveTime", formatDateTime(reimbursement.getApproveTime()));
        map.put("approveRemark", reimbursement.getApproveRemark());
        map.put("createdAt", formatDateTime(reimbursement.getCreatedAt()));
        map.put("updatedAt", formatDateTime(reimbursement.getUpdatedAt()));
        return map;
    }

    private Map<String, Object> toReimbursementDetailMap(FundReimbursement reimbursement) {
        Map<String, Object> map = toReimbursementListMap(reimbursement);
        map.put("bankAccount", reimbursement.getBankAccount());
        map.put("bankName", reimbursement.getBankName());
        map.put("remark", reimbursement.getRemark());
        return map;
    }

    private void fillReimbursementFromPayload(FundReimbursement reimbursement, Map<String, Object> payload, ProjProject project) {
        reimbursement.setProjectId(project.getId());
        reimbursement.setProjectName(project.getName());
        reimbursement.setDepartment(project.getDepartment());

        if (payload.containsKey("code")) {
            reimbursement.setCode(asString(payload.get("code")));
        }
        if (payload.containsKey("applicant")) {
            reimbursement.setApplicant(asString(payload.get("applicant")));
        }
        String category = normalizeExpenseCategory(asString(payload.get("category")));
        reimbursement.setCategory(StringUtils.hasText(category) ? category : reimbursement.getCategory());

        BigDecimal amount = asDecimal(payload.get("amount"));
        if (amount == null && payload.containsKey("items")) {
            amount = sumReimbursementItemAmount(payload.get("items"));
        }
        if (amount != null) {
            reimbursement.setAmount(amount.max(BigDecimal.ZERO));
        } else if (reimbursement.getAmount() == null) {
            reimbursement.setAmount(BigDecimal.ZERO);
        }

        LocalDate expenseDate = asLocalDate(payload.get("expenseDate"));
        if (expenseDate != null) {
            reimbursement.setExpenseDate(expenseDate);
        }
        reimbursement.setReason(asString(payload.get("reason")));
        reimbursement.setBankAccount(asString(payload.get("bankAccount")));
        reimbursement.setBankName(asString(payload.get("bankName")));
        reimbursement.setRemark(asString(payload.get("remark")));

        String status = trimToNull(asString(payload.get("status")));
        if (StringUtils.hasText(status)) {
            reimbursement.setStatus(status);
        }
        if (!StringUtils.hasText(reimbursement.getStatus())) {
            reimbursement.setStatus("draft");
        }

        LocalDateTime applyTime = asLocalDateTime(payload.get("applyTime"));
        if (applyTime != null) {
            reimbursement.setApplyTime(applyTime);
        }
        if ("pending".equals(reimbursement.getStatus()) && reimbursement.getApplyTime() == null) {
            reimbursement.setApplyTime(LocalDateTime.now());
        }
    }

    private String generateReimbursementCode() {
        while (true) {
            String timestamp = LocalDateTime.now().toString().replace("-", "")
                    .replace(":", "").replace("T", "").replace(".", "");
            String suffix = String.format("%03d", new Random().nextInt(1000));
            String code = "BX" + timestamp.substring(0, Math.min(14, timestamp.length())) + suffix;
            if (fundReimbursementRepository.findByCode(code).isEmpty()) {
                return code;
            }
        }
    }

    private void replaceReimbursementItems(Long reimbursementId, Object rawItems) {
        fundReimbursementItemRepository.deleteByReimbursementId(reimbursementId);
        List<Map<String, Object>> items = readAnyToListMap(rawItems);
        int index = 1;
        for (Map<String, Object> item : items) {
            FundReimbursementItem entity = new FundReimbursementItem();
            entity.setReimbursementId(reimbursementId);
            entity.setDescription(defaultIfBlank(asString(item.get("description")), "Expense item " + index));
            entity.setAmount(defaultDecimal(asDecimal(item.get("amount"))));
            entity.setInvoiceNo(asString(item.get("invoiceNo")));
            entity.setInvoiceDate(asLocalDate(item.get("invoiceDate")));
            entity.setSortOrder(parseInt(asString(item.get("sortOrder")), index));
            fundReimbursementItemRepository.save(entity);
            index++;
        }
    }

    private void syncAttachmentsToReimbursement(Long reimbursementId, Object rawAttachments) {
        if (rawAttachments == null) {
            return;
        }
        Set<Long> targetIds = new LinkedHashSet<>();

        if (rawAttachments instanceof List<?> list) {
            for (Object item : list) {
                Long id = asLong(item);
                if (id == null && item instanceof Map<?, ?> map) {
                    id = asLong(map.get("id"));
                }
                if (id != null) {
                    targetIds.add(id);
                }
            }
        } else if (rawAttachments instanceof String text && StringUtils.hasText(text)) {
            for (Map<String, Object> item : readAnyToListMap(text)) {
                Long id = asLong(item.get("id"));
                if (id != null) {
                    targetIds.add(id);
                }
            }
        }

        List<FundReimbursementAttachment> current = fundReimbursementAttachmentRepository.findByReimbursementIdOrderByIdDesc(reimbursementId);
        for (FundReimbursementAttachment attachment : current) {
            if (!targetIds.contains(attachment.getId())) {
                attachment.setReimbursementId(null);
                fundReimbursementAttachmentRepository.save(attachment);
            }
        }

        for (Long id : targetIds) {
            fundReimbursementAttachmentRepository.findById(id).ifPresent(attachment -> {
                attachment.setReimbursementId(reimbursementId);
                fundReimbursementAttachmentRepository.save(attachment);
            });
        }
    }

    private BigDecimal approvedReimbursementAmount(FundReimbursement reimbursement) {
        if (reimbursement == null) {
            return BigDecimal.ZERO;
        }
        return isApprovedReimbursementStatus(reimbursement.getStatus())
                ? defaultDecimal(reimbursement.getAmount())
                : BigDecimal.ZERO;
    }

    private boolean isApprovedBudgetStatus(String status) {
        return "approved".equals(defaultIfBlank(trimToNull(status), "").toLowerCase(Locale.ROOT));
    }

    private boolean isConfirmedArrivalStatus(String status) {
        String normalized = defaultIfBlank(trimToNull(status), "").toLowerCase(Locale.ROOT);
        return "confirmed".equals(normalized) || "received".equals(normalized);
    }

    private boolean isApprovedReimbursementStatus(String status) {
        String normalized = defaultIfBlank(trimToNull(status), "").toLowerCase(Locale.ROOT);
        return "approved".equals(normalized) || "paid".equals(normalized);
    }

    private String resolveReimbursementStage(String status) {
        String normalized = defaultIfBlank(trimToNull(status), "draft");
        if ("paid".equals(normalized)) {
            return "payment";
        }
        if ("writeoff".equals(normalized)) {
            return "reversal";
        }
        if ("pending".equals(normalized) || "reviewing".equals(normalized) || "approved".equals(normalized)) {
            return "approval";
        }
        return "apply";
    }

    private String resolveReimbursementStageLabel(String status) {
        return switch (resolveReimbursementStage(status)) {
            case "approval" -> "审批";
            case "payment" -> "支付";
            case "reversal" -> "冲销";
            default -> "申请";
        };
    }

    private boolean stageMatchesStatus(String stage, String status) {
        String normalizedStage = defaultIfBlank(trimToNull(stage), "");
        return normalizedStage.equals(resolveReimbursementStage(status));
    }

    private void applyProjectSpentDelta(Long projectId, BigDecimal delta) {
        if (projectId == null || delta == null || delta.compareTo(BigDecimal.ZERO) == 0) {
            return;
        }
        ProjProject project = projProjectRepository.findById(projectId).orElse(null);
        if (project == null) {
            return;
        }
        BigDecimal spent = defaultDecimal(project.getSpent()).add(delta);
        if (spent.compareTo(BigDecimal.ZERO) < 0) {
            spent = BigDecimal.ZERO;
        }
        project.setSpent(spent);
        project.setUpdatedBy(currentUsername());
        projProjectRepository.save(project);
    }

    private Map<String, Object> toReimbursementItemMap(FundReimbursementItem item) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", item.getId());
        map.put("reimbursementId", item.getReimbursementId());
        map.put("description", item.getDescription());
        map.put("amount", defaultDecimal(item.getAmount()));
        map.put("invoiceNo", item.getInvoiceNo());
        map.put("invoiceDate", formatDate(item.getInvoiceDate()));
        map.put("sortOrder", item.getSortOrder());
        return map;
    }

    private Path resolveFundStorageRoot() {
        Path path = Paths.get(fundStoragePath);
        if (!path.isAbsolute()) {
            path = Paths.get(System.getProperty("user.dir")).resolve(path).normalize();
        }
        return path;
    }

    private Map<String, Object> toAttachmentMap(FundReimbursementAttachment attachment) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", attachment.getId());
        map.put("reimbursementId", attachment.getReimbursementId());
        map.put("fileName", attachment.getFileName());
        map.put("name", attachment.getFileName());
        map.put("fileSize", attachment.getFileSize());
        map.put("size", attachment.getFileSize());
        map.put("storagePath", attachment.getStoragePath());
        map.put("uploader", attachment.getUploader());
        map.put("createdAt", formatDateTime(attachment.getCreatedAt()));
        map.put("url", "/fund/reimbursement/attachment/" + attachment.getId());
        return map;
    }

    private void removeFileSilently(String path) {
        if (!StringUtils.hasText(path)) {
            return;
        }
        try {
            Files.deleteIfExists(Paths.get(path));
        } catch (Exception ignored) {
            // Ignore deletion errors to avoid blocking business flow.
        }
    }

    private void refreshWarningsForProject(Long projectId) {
        if (projectId == null) {
            return;
        }
        ProjProject project = projProjectRepository.findById(projectId).orElse(null);
        if (project == null) {
            return;
        }

        bootstrapWarningRulesIfEmpty();

        List<FundWarning> existing = fundWarningRepository.findByProjectIdOrderByIdDesc(projectId);
        List<FundWarning> pending = existing.stream()
                .filter(item -> "pending".equals(item.getStatus()))
                .toList();
        if (!pending.isEmpty()) {
            fundWarningRepository.deleteAll(pending);
        }

        BigDecimal budget = resolveProjectBudget(project);
        BigDecimal expense = resolveProjectExpense(project);
        BigDecimal arrival = resolveProjectArrival(project);
        BigDecimal usageRate = calcRate(expense, budget);

        BigDecimal budgetWarningThreshold = getWarningThreshold("budget_warning", BigDecimal.valueOf(80));
        BigDecimal budgetExceedThreshold = getWarningThreshold("budget_exceed", BigDecimal.valueOf(100));
        BigDecimal lowUsageThreshold = getWarningThreshold("low_usage", BigDecimal.valueOf(30));
        BigDecimal notArrivedDays = getWarningThreshold("not_arrived", BigDecimal.valueOf(90));

        List<FundWarning> warnings = new ArrayList<>();
        if (budget.compareTo(BigDecimal.ZERO) > 0 && usageRate.compareTo(budgetExceedThreshold) >= 0) {
            warnings.add(buildWarning(project, "budget_exceed", "critical",
                    "Budget exceeded", "Project spending has exceeded the approved budget",
                    budget, expense, usageRate));
        } else if (budget.compareTo(BigDecimal.ZERO) > 0 && usageRate.compareTo(budgetWarningThreshold) >= 0) {
            warnings.add(buildWarning(project, "budget_warning", "warning",
                    "Budget warning", "Project spending is close to the approved budget",
                    budget, expense, usageRate));
        }

        if (project.getProgress() != null && project.getProgress() >= 50
                && budget.compareTo(BigDecimal.ZERO) > 0
                && usageRate.compareTo(lowUsageThreshold) < 0) {
            warnings.add(buildWarning(project, "low_usage", "info",
                    "Low usage warning", "Project progress is ahead of fund usage",
                    budget, expense, usageRate));
        }

        LocalDate startDate = project.getStartDate() != null ? project.getStartDate() : project.getApprovalDate();
        if (startDate != null && arrival.compareTo(BigDecimal.ZERO) <= 0) {
            long days = ChronoUnit.DAYS.between(startDate, LocalDate.now());
            if (days >= notArrivedDays.longValue()) {
                warnings.add(buildWarning(project, "not_arrived", "warning",
                        "Arrival warning", "No arrival has been confirmed for this project",
                        budget, expense, usageRate));
            }
        }

        if (!warnings.isEmpty()) {
            fundWarningRepository.saveAll(warnings);
        }
    }

    private void bootstrapWarningRulesIfEmpty() {
        if (fundWarningRuleRepository.count() > 0) {
            return;
        }

        List<FundWarningRule> rules = new ArrayList<>();
        rules.add(buildRule("budget_warning", "Budget warning threshold", BigDecimal.valueOf(80)));
        rules.add(buildRule("budget_exceed", "Budget exceed threshold", BigDecimal.valueOf(100)));
        rules.add(buildRule("low_usage", "Low usage threshold", BigDecimal.valueOf(30)));
        rules.add(buildRule("not_arrived", "No-arrival days threshold", BigDecimal.valueOf(90)));
        fundWarningRuleRepository.saveAll(rules);
    }

    private FundWarningRule buildRule(String ruleType, String ruleName, BigDecimal threshold) {
        FundWarningRule rule = new FundWarningRule();
        rule.setRuleType(ruleType);
        rule.setRuleName(ruleName);
        rule.setThreshold(threshold);
        rule.setEnabled(Boolean.TRUE);
        rule.setRemark("Auto generated");
        rule.setUpdatedBy("system");
        return rule;
    }

    private void bootstrapWarningsFromProjectsIfEmpty() {
        if (fundWarningRepository.count() > 0) {
            return;
        }
        List<ProjProject> projects = projProjectRepository.findAll(Sort.by(Sort.Direction.ASC, "id"));
        if (projects.isEmpty()) {
            return;
        }

        BigDecimal budgetWarningThreshold = getWarningThreshold("budget_warning", BigDecimal.valueOf(80));
        BigDecimal budgetExceedThreshold = getWarningThreshold("budget_exceed", BigDecimal.valueOf(100));
        BigDecimal lowUsageThreshold = getWarningThreshold("low_usage", BigDecimal.valueOf(30));
        BigDecimal notArrivedDays = getWarningThreshold("not_arrived", BigDecimal.valueOf(90));

        List<FundWarning> warnings = new ArrayList<>();
        for (ProjProject project : projects) {
            BigDecimal budget = resolveProjectBudget(project);
            BigDecimal expense = resolveProjectExpense(project);
            BigDecimal arrival = resolveProjectArrival(project);
            BigDecimal usageRate = calcRate(expense, budget);

            if (budget.compareTo(BigDecimal.ZERO) > 0 && usageRate.compareTo(budgetExceedThreshold) >= 0) {
                warnings.add(buildWarning(project, "budget_exceed", "critical",
                        "Budget exceeded", "Project spending has exceeded the approved budget",
                        budget, expense, usageRate));
            } else if (budget.compareTo(BigDecimal.ZERO) > 0 && usageRate.compareTo(budgetWarningThreshold) >= 0) {
                warnings.add(buildWarning(project, "budget_warning", "warning",
                        "Budget warning", "Project spending is close to the approved budget",
                        budget, expense, usageRate));
            }

            if (project.getProgress() != null && project.getProgress() >= 50
                    && budget.compareTo(BigDecimal.ZERO) > 0
                    && usageRate.compareTo(lowUsageThreshold) < 0) {
                warnings.add(buildWarning(project, "low_usage", "info",
                        "Low usage warning", "Project progress is ahead of fund usage",
                        budget, expense, usageRate));
            }

            LocalDate startDate = project.getStartDate() != null ? project.getStartDate() : project.getApprovalDate();
            if (startDate != null && arrival.compareTo(BigDecimal.ZERO) <= 0) {
                long days = ChronoUnit.DAYS.between(startDate, LocalDate.now());
                if (days >= notArrivedDays.longValue()) {
                    warnings.add(buildWarning(project, "not_arrived", "warning",
                            "Arrival warning", "No arrival has been confirmed for this project",
                            budget, expense, usageRate));
                }
            }
        }

        if (warnings.isEmpty()) {
            ProjProject first = projects.get(0);
            BigDecimal firstBudget = resolveProjectBudget(first);
            BigDecimal firstExpense = resolveProjectExpense(first);
            warnings.add(buildWarning(first, "budget_warning", "info",
                    "Funding monitor", "Funding monitor has no anomaly currently",
                    firstBudget, firstExpense,
                    calcRate(firstExpense, firstBudget)));
        }
        fundWarningRepository.saveAll(warnings);
    }

    private FundWarning buildWarning(ProjProject project, String warningType, String level,
                                     String title, String description, BigDecimal budget,
                                     BigDecimal expense, BigDecimal usageRate) {
        FundWarning warning = new FundWarning();
        warning.setWarningType(warningType);
        warning.setLevel(level);
        warning.setTitle(title);
        warning.setDescription(description);
        warning.setProjectId(project.getId());
        warning.setProjectName(project.getName());
        warning.setDepartment(project.getDepartment());
        warning.setLeader(project.getLeader());
        warning.setBudget(defaultDecimal(budget));
        warning.setExpense(defaultDecimal(expense));
        warning.setUsageRate(defaultDecimal(usageRate));
        warning.setStatus("pending");
        return warning;
    }

    private BigDecimal getWarningThreshold(String ruleType, BigDecimal defaultValue) {
        return fundWarningRuleRepository.findByRuleType(ruleType)
                .filter(FundWarningRule::getEnabled)
                .map(FundWarningRule::getThreshold)
                .map(this::defaultDecimal)
                .orElse(defaultValue);
    }

    private Map<String, Object> toWarningListMap(FundWarning warning) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", warning.getId());
        map.put("type", warning.getWarningType());
        map.put("warningType", warning.getWarningType());
        map.put("level", normalizeWarningLevel(warning.getLevel()));
        map.put("title", warning.getTitle());
        map.put("message", warning.getDescription());
        map.put("description", warning.getDescription());
        map.put("projectId", warning.getProjectId());
        map.put("projectName", warning.getProjectName());
        map.put("department", warning.getDepartment());
        map.put("leader", warning.getLeader());
        map.put("budgetAmount", defaultDecimal(warning.getBudget()));
        map.put("usedAmount", defaultDecimal(warning.getExpense()));
        map.put("usageRate", defaultDecimal(warning.getUsageRate()));
        map.put("status", warning.getStatus());
        map.put("createTime", formatDateTime(warning.getCreatedAt()));
        map.put("handleTime", formatDateTime(warning.getHandledTime()));
        map.put("handler", warning.getHandledBy());
        map.put("handleRemark", warning.getHandleNote());
        return map;
    }

    private Map<String, Object> toWarningDetailMap(FundWarning warning) {
        Map<String, Object> map = toWarningListMap(warning);
        BigDecimal budget = defaultDecimal(warning.getBudget());
        BigDecimal expense = defaultDecimal(warning.getExpense());
        map.put("remainAmount", budget.subtract(expense));
        map.put("createdAt", formatDateTime(warning.getCreatedAt()));
        map.put("updatedAt", formatDateTime(warning.getUpdatedAt()));
        return map;
    }

    private Map<String, Object> toWarningRuleMap(FundWarningRule rule) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", rule.getId());
        map.put("ruleType", rule.getRuleType());
        map.put("ruleName", rule.getRuleName());
        map.put("threshold", defaultDecimal(rule.getThreshold()));
        map.put("enabled", rule.getEnabled());
        map.put("remark", rule.getRemark());
        map.put("updatedBy", rule.getUpdatedBy());
        map.put("createdAt", formatDateTime(rule.getCreatedAt()));
        map.put("updatedAt", formatDateTime(rule.getUpdatedAt()));
        return map;
    }

    private Map<String, Object> newYearRow(Integer year) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("year", year);
        row.put("projectCount", 0);
        row.put("totalBudget", ZERO);
        row.put("totalArrival", ZERO);
        row.put("totalExpense", ZERO);
        row.put("balance", ZERO);
        row.put("usageRate", BigDecimal.ZERO);
        return row;
    }

    private Integer resolveProjectYear(ProjProject project) {
        if (project.getApprovalDate() != null) {
            return project.getApprovalDate().getYear();
        }
        if (project.getStartDate() != null) {
            return project.getStartDate().getYear();
        }
        if (project.getApplyDate() != null) {
            return project.getApplyDate().getYear();
        }
        if (project.getCreatedAt() != null) {
            return project.getCreatedAt().getYear();
        }
        return LocalDate.now().getYear();
    }

    private String inferBudgetStatus(String projectStatus) {
        if (!StringUtils.hasText(projectStatus)) {
            return "draft";
        }
        if (List.of("processing", "midterm", "finish", "completed", "archived").contains(projectStatus)) {
            return "approved";
        }
        if (List.of("applying", "pending").contains(projectStatus)) {
            return "pending";
        }
        if (List.of("rejected", "terminated").contains(projectStatus)) {
            return "rejected";
        }
        return "draft";
    }

    private BigDecimal sumBudgetItemAmount(Object rawItems) {
        BigDecimal total = ZERO;
        for (Map<String, Object> item : readAnyToListMap(rawItems)) {
            total = total.add(defaultDecimal(asDecimal(item.get("budgetAmount"))));
        }
        return total;
    }

    private BigDecimal sumBudgetItemAmount(Long budgetId) {
        BigDecimal total = ZERO;
        for (FundBudgetItem item : fundBudgetItemRepository.findByBudgetIdOrderBySortOrderAscIdAsc(budgetId)) {
            total = total.add(defaultDecimal(item.getBudgetAmount()));
        }
        return total;
    }

    private BigDecimal sumReimbursementItemAmount(Object rawItems) {
        BigDecimal total = ZERO;
        for (Map<String, Object> item : readAnyToListMap(rawItems)) {
            total = total.add(defaultDecimal(asDecimal(item.get("amount"))));
        }
        return total;
    }

    private String normalizeWarningLevel(String level) {
        if (!StringUtils.hasText(level)) {
            return "info";
        }
        return switch (level) {
            case "high" -> "critical";
            case "medium" -> "warning";
            case "low" -> "info";
            default -> level;
        };
    }

    private List<Map<String, Object>> loadFundDictOptions(List<Map<String, Object>> defaults, String... dictCodes) {
        for (String dictCode : dictCodes) {
            Optional<SysDictType> dictType = sysDictTypeRepository.findByCodeAndDeletedFalseAndStatus(dictCode, 1);
            if (dictType.isEmpty()) {
                continue;
            }
            List<SysDictData> dictData = sysDictDataRepository.findByDictTypeIdAndDeletedFalseAndStatusOrderBySortAscIdAsc(dictType.get().getId(), 1);
            if (!dictData.isEmpty()) {
                return dictData.stream()
                        .filter(data -> StringUtils.hasText(data.getValue()))
                        .map(data -> typeMap(defaultIfBlank(data.getLabel(), data.getValue()), data.getValue()))
                        .toList();
            }
        }
        return defaults;
    }

    private List<Map<String, Object>> defaultExpenseCategoryOptions() {
        return List.of(
                typeMap("设备费", "equipment"),
                typeMap("材料费", "material"),
                typeMap("测试化验加工费", "test"),
                typeMap("燃料动力费", "fuel"),
                typeMap("差旅费", "travel"),
                typeMap("会议费", "conference"),
                typeMap("国际合作与交流费", "cooperation"),
                typeMap("出版/文献/信息传播费", "publication"),
                typeMap("劳务费", "labor"),
                typeMap("专家咨询费", "expert"),
                typeMap("间接费用", "indirect"),
                typeMap("其他支出", "other")
        );
    }

    private List<Map<String, Object>> defaultFundSourceOptions() {
        return List.of(
                typeMap("国家自然科学基金", "nsfc"),
                typeMap("省部级科研基金", "provincial"),
                typeMap("市级科研基金", "municipal"),
                typeMap("医院自筹", "hospital"),
                typeMap("横向合作", "horizontal"),
                typeMap("其他", "other")
        );
    }

    private List<Map<String, Object>> defaultProjectLevelOptions() {
        return List.of(
                typeMap("国家级", "national"),
                typeMap("省级", "provincial"),
                typeMap("市级", "municipal"),
                typeMap("院级", "hospital"),
                typeMap("其他", "other")
        );
    }

    private Map<String, String> toOptionLabelMap(List<Map<String, Object>> options) {
        Map<String, String> map = new LinkedHashMap<>();
        for (Map<String, Object> option : options) {
            String value = trimToNull(asString(option.get("value")));
            if (!StringUtils.hasText(value)) {
                continue;
            }
            map.put(value, defaultIfBlank(asString(option.get("label")), value));
        }
        return map;
    }

    private String getExpenseCategoryLabel(String value) {
        String normalized = normalizeExpenseCategory(value);
        if (!StringUtils.hasText(normalized)) {
            return value;
        }
        return toOptionLabelMap(getExpenseCategories()).getOrDefault(normalized, normalized);
    }

    private String getFundSourceLabel(String value) {
        String normalized = normalizeFundSource(value);
        if (!StringUtils.hasText(normalized)) {
            return value;
        }
        return toOptionLabelMap(getFundSources()).getOrDefault(normalized, normalized);
    }

    private String getProjectLevelLabel(String value) {
        String normalized = normalizeProjectLevel(value);
        if (!StringUtils.hasText(normalized)) {
            return value;
        }
        return toOptionLabelMap(loadFundDictOptions(defaultProjectLevelOptions(), "project_level"))
                .getOrDefault(normalized, normalized);
    }

    private String normalizeExpenseCategory(String value) {
        String raw = trimToNull(value);
        if (!StringUtils.hasText(raw)) {
            return null;
        }
        return switch (raw.toLowerCase(Locale.ROOT)) {
            case "equipment", "设备费" -> "equipment";
            case "material", "materials", "材料费" -> "material";
            case "test", "testing", "测试化验费", "测试化验加工费" -> "test";
            case "fuel", "燃料动力费" -> "fuel";
            case "travel", "差旅费" -> "travel";
            case "conference", "会议费" -> "conference";
            case "cooperation", "国际合作与交流费" -> "cooperation";
            case "publication", "出版/文献费", "出版/文献/信息传播费", "出版/文献/信息传播/知识产权事务费" -> "publication";
            case "labor", "劳务费" -> "labor";
            case "expert", "consultation", "专家咨询费" -> "expert";
            case "indirect", "间接费用" -> "indirect";
            case "other", "其他", "其他支出" -> "other";
            default -> raw;
        };
    }

    private String normalizeFundSource(String value) {
        String raw = trimToNull(value);
        if (!StringUtils.hasText(raw)) {
            return null;
        }
        return switch (raw.toLowerCase(Locale.ROOT)) {
            case "nsfc", "国家自然科学基金" -> "nsfc";
            case "provincial", "省部级科研基金", "省级科研基金", "省部级" -> "provincial";
            case "municipal", "市级科研基金", "市级" -> "municipal";
            case "hospital", "医院自筹" -> "hospital";
            case "horizontal", "横向合作" -> "horizontal";
            case "other", "其他" -> "other";
            default -> raw;
        };
    }

    private String normalizeProjectLevel(String value) {
        String raw = trimToNull(value);
        if (!StringUtils.hasText(raw)) {
            return null;
        }
        return switch (raw.toLowerCase(Locale.ROOT)) {
            case "national", "国家级", "鍥藉绾?" -> "national";
            case "provincial", "省级", "鐪佺骇" -> "provincial";
            case "municipal", "市级", "甯傜骇" -> "municipal";
            case "hospital", "院级", "闄㈢骇" -> "hospital";
            case "other", "其他", "鍏朵粬" -> "other";
            default -> raw;
        };
    }

    private String formatDate(LocalDate date) {
        return date == null ? null : date.toString();
    }

    private String formatDateTime(LocalDateTime dateTime) {
        return dateTime == null ? null : dateTime.toString().replace('T', ' ');
    }

    private int parseInt(String value, int defaultValue) {
        return ServiceValueParser.parseInt(value, defaultValue);
    }

    private Integer parseNullableInt(String value) {
        return ServiceValueParser.parseNullableInt(value);
    }

    private String trimToNull(String value) {
        return ServiceValueParser.trimToNull(value);
    }

    private String asString(Object value) {
        return ServiceValueParser.asString(value);
    }

    private Long asLong(Object value) {
        return ServiceValueParser.asLong(value);
    }

    private BigDecimal asDecimal(Object value) {
        return ServiceValueParser.asDecimal(value);
    }

    private Boolean asBoolean(Object value) {
        return ServiceValueParser.asBoolean(value);
    }

    private LocalDate asLocalDate(Object value) {
        return ServiceValueParser.asLocalDate(value);
    }

    private LocalDateTime asLocalDateTime(Object value) {
        return ServiceValueParser.asLocalDateTime(value);
    }

    private BigDecimal defaultDecimal(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private String defaultIfBlank(String value, String fallback) {
        return StringUtils.hasText(value) ? value : fallback;
    }

    private boolean containsIgnoreCase(String source, String keyword) {
        return ServiceValueParser.containsIgnoreCase(source, keyword);
    }

    private <T> List<T> slice(List<T> data, int page, int pageSize) {
        return ServiceValueParser.slice(data, page, pageSize);
    }

    private List<Long> asLongList(Object value) {
        return ServiceValueParser.asLongList(value);
    }

    private List<Map<String, Object>> readListMap(String json) {
        return ServiceValueParser.readListMap(json, objectMapper, LIST_MAP_TYPE);
    }

    private List<Map<String, Object>> readAnyToListMap(Object value) {
        return ServiceValueParser.readAnyToListMap(value, objectMapper, LIST_MAP_TYPE);
    }

    private String safeCsv(Object value) {
        if (value == null) {
            return "";
        }
        String text = String.valueOf(value).replace("\"", "\"\"");
        if (text.contains(",") || text.contains("\n") || text.contains("\r")) {
            return "\"" + text + "\"";
        }
        return text;
    }

    private Map<String, Object> typeMap(String label, String value) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("label", label);
        map.put("value", value);
        return map;
    }

    private void assertFundReadPermission() {
        String role = currentRole();
        if (!FUND_DATA_READ_ROLES.contains(role)) {
            throw new BizException(403, "Current role has no permission to access fund module");
        }
    }

    private void assertFundSubmitPermission(String action) {
        String role = currentRole();
        if (!FUND_SUBMIT_ROLES.contains(role)) {
            throw new BizException(403, "Current role has no permission to submit " + action);
        }
    }

    private void assertReimbursementSubmitPermission(String action) {
        String role = currentRole();
        if (!REIMBURSEMENT_SUBMIT_ROLES.contains(role)) {
            throw new BizException(403, "Current role has no permission to submit " + action);
        }
    }

    private void assertFundReviewPermission(String action) {
        String role = currentRole();
        if (!FUND_REVIEW_ROLES.contains(role)) {
            throw new BizException(403, "Current role has no permission to " + action);
        }
    }

    private void assertProjectReadable(ProjProject project) {
        assertFundReadPermission();
        if (!canReadProject(project)) {
            throw new BizException(403, "No permission to access this project");
        }
    }

    private void assertProjectManagePermission(ProjProject project) {
        assertProjectReadable(project);
        if (!canManageProject(project)) {
            throw new BizException(403, "No permission to modify this project fund data");
        }
    }

    private void assertProjectReviewPermission(ProjProject project, String action) {
        assertFundReviewPermission(action);
        if (!canReviewProject(project)) {
            throw new BizException(403, "No permission to review this project's fund data");
        }
    }

    private void assertProjectBudgetStageGate(ProjProject project, String action) {
        String projectStatus = defaultIfBlank(trimToNull(project == null ? null : project.getStatus()), "draft");
        if (!BUDGET_GATE_ALLOWED_PROJECT_STATUS.contains(projectStatus)) {
            throw new BizException(400, "Current project status [" + projectStatus + "] does not allow " + action);
        }
    }

    private void assertProjectFundGate(ProjProject project, String action, Set<String> allowedProjectStatuses) {
        String projectStatus = defaultIfBlank(trimToNull(project == null ? null : project.getStatus()), "draft");
        if (allowedProjectStatuses == null || !allowedProjectStatuses.contains(projectStatus)) {
            throw new BizException(400, "Current project status [" + projectStatus + "] does not allow " + action);
        }
        if (!isProjectReviewApproved(project)) {
            throw new BizException(400, "Project review gate is not passed, cannot " + action);
        }
    }

    private void promoteProjectToProcessingWhenReady(ProjProject project) {
        if (project == null || project.getId() == null) {
            return;
        }
        String status = defaultIfBlank(trimToNull(project.getStatus()), "draft");
        if (!"pending".equals(status) && !"ethics_pending".equals(status) && !"suspended".equals(status)) {
            return;
        }
        if (!isProjectReviewApproved(project) || !isProjectEthicsGatePassed(project) || !isProjectFundGatePassed(project)) {
            return;
        }
        project.setStatus("processing");
        project.setUpdatedBy(currentUsername());
        projProjectRepository.save(project);
    }

    private ProjProjectReview findLatestProjectReview(ProjProject project, String stage) {
        if (project == null || project.getId() == null) {
            return null;
        }
        List<ProjProjectReview> reviews = projProjectReviewRepository.findByProjectIdOrderByCreatedAtAsc(project.getId());
        for (int index = reviews.size() - 1; index >= 0; index--) {
            ProjProjectReview review = reviews.get(index);
            if (stage.equals(defaultIfBlank(trimToNull(review.getReviewStage()), ""))) {
                return review;
            }
        }
        return null;
    }

    private boolean isProjectManagerReviewApproved(ProjProject project) {
        ProjProjectReview latestReview = findLatestProjectReview(project, "pending");
        return latestReview != null
                && "approved".equals(defaultIfBlank(latestReview.getResult(), "").toLowerCase(Locale.ROOT));
    }

    private boolean isProjectReviewApproved(ProjProject project) {
        return isProjectManagerReviewApproved(project);
    }

    private boolean isProjectEthicsGatePassed(ProjProject project) {
        if (project == null) {
            return false;
        }
        boolean needsEthics = Boolean.TRUE.equals(project.getNeedsEthics());
        if (!needsEthics) {
            return true;
        }
        return "passed".equals(normalizeProjectEthicsGateStatus(project.getEthicsGateStatus(), true));
    }

    private boolean isProjectFundGatePassed(ProjProject project) {
        if (project == null || project.getId() == null) {
            return false;
        }
        return fundBudgetRepository.findByProjectIdOrderByIdDesc(project.getId()).stream()
                .findFirst()
                .map(budget -> "approved".equals(defaultIfBlank(budget.getStatus(), "").toLowerCase(Locale.ROOT)))
                .orElse(false);
    }

    private String normalizeProjectEthicsGateStatus(String gateStatus, boolean needsEthics) {
        if (!needsEthics) {
            return "none";
        }
        String status = defaultIfBlank(trimToNull(gateStatus), "pending").toLowerCase(Locale.ROOT);
        if ("approved".equals(status) || "pass".equals(status) || "valid".equals(status)) {
            return "passed";
        }
        if ("rejected".equals(status) || "reject".equals(status) || "revoked".equals(status) || "expired".equals(status)) {
            return "blocked";
        }
        if ("none".equals(status)) {
            return "pending";
        }
        return status;
    }

    private boolean canReadProject(ProjProject project) {
        if (project == null) {
            return false;
        }
        String role = currentRole();
        // Finance reviews cross-department fund records, so do not limit by project department scope here.
        if (ROLE_FINANCE_STAFF.equals(role)) {
            return isProjectManagerReviewApproved(project);
        }
        boolean owner = isProjectOwner(project);
        boolean baseAllowed;
        if ("admin".equals(role) || "research_manager".equals(role)) {
            baseAllowed = true;
        } else if (ROLE_DEPARTMENT_HEAD.equals(role)) {
            baseAllowed = true;
        } else if ("researcher".equals(role)) {
            baseAllowed = owner;
        } else {
            baseAllowed = false;
        }
        return baseAllowed && roleDataScopeService.canAccessDepartment(project.getDepartment(), owner);
    }

    private boolean canManageProject(ProjProject project) {
        if (project == null) {
            return false;
        }
        String role = currentRole();
        // Finance needs full module-level manage access for budget/reimbursement/arrival.
        if (ROLE_FINANCE_STAFF.equals(role)) {
            return isProjectManagerReviewApproved(project);
        }
        boolean owner = isProjectOwner(project);
        boolean baseAllowed;
        if ("research_manager".equals(role)) {
            baseAllowed = true;
        } else if ("researcher".equals(role)) {
            baseAllowed = owner;
        } else {
            baseAllowed = false;
        }
        return baseAllowed && roleDataScopeService.canAccessDepartment(project.getDepartment(), owner);
    }

    private boolean canReviewProject(ProjProject project) {
        if (project == null) {
            return false;
        }
        String role = currentRole();
        if (ROLE_FINANCE_STAFF.equals(role)) {
            return isProjectManagerReviewApproved(project);
        }
        boolean owner = isProjectOwner(project);
        boolean baseAllowed = "research_manager".equals(role) || ROLE_DEPARTMENT_HEAD.equals(role);
        return baseAllowed && roleDataScopeService.canAccessDepartment(project.getDepartment(), owner);
    }

    private boolean canReadBudget(FundBudget budget) {
        if (budget == null) {
            return false;
        }
        ProjProject project = projProjectRepository.findById(budget.getProjectId()).orElse(null);
        return project != null && canReadProject(project);
    }

    private boolean canReadArrival(FundArrival arrival) {
        if (arrival == null) {
            return false;
        }
        ProjProject project = projProjectRepository.findById(arrival.getProjectId()).orElse(null);
        return project != null && canReadProject(project);
    }

    private boolean canReadReimbursement(FundReimbursement reimbursement) {
        if (reimbursement == null) {
            return false;
        }
        ProjProject project = projProjectRepository.findById(reimbursement.getProjectId()).orElse(null);
        return project != null && canReadProject(project);
    }

    private boolean canReadWarning(FundWarning warning) {
        if (warning == null) {
            return false;
        }
        if (warning.getProjectId() == null) {
            return "admin".equals(currentRole()) || ROLE_FINANCE_STAFF.equals(currentRole());
        }
        ProjProject project = projProjectRepository.findById(warning.getProjectId()).orElse(null);
        return project != null && canReadProject(project);
    }

    private boolean isProjectOwner(ProjProject project) {
        String username = currentUsername();
        String displayName = currentDisplayName();
        if (StringUtils.hasText(project.getCreatedBy()) && project.getCreatedBy().equals(username)) {
            return true;
        }
        if (StringUtils.hasText(project.getLeader())
                && (project.getLeader().equals(displayName) || project.getLeader().equals(username))) {
            return true;
        }
        for (Map<String, Object> member : readListMap(project.getMembersJson())) {
            String name = trimToNull(asString(member.get("name")));
            String memberUsername = trimToNull(asString(member.get("username")));
            if (StringUtils.hasText(name) && (name.equals(displayName) || name.equals(username))) {
                return true;
            }
            if (StringUtils.hasText(memberUsername) && memberUsername.equals(username)) {
                return true;
            }
        }
        return false;
    }

    private boolean sameDepartment(String department) {
        String currentDepartment = currentDepartment();
        return StringUtils.hasText(currentDepartment) && currentDepartment.equals(trimToNull(department));
    }

    private String currentDepartment() {
        return currentUser().map(SysUser::getDepartment).orElse(null);
    }

    private Optional<SysUser> currentUser() {
        String username = currentUsername();
        if (!StringUtils.hasText(username) || "system".equals(username)) {
            return Optional.empty();
        }
        return sysUserRepository.findByUsernameAndDeletedFalse(username);
    }

    private String currentUsername() {
        return CurrentUserUtils.currentUsername();
    }

    private String currentRole() {
        return CurrentUserUtils.currentRole();
    }

    private String currentDisplayName() {
        return CurrentUserUtils.currentDisplayName(sysUserRepository);
    }
}
