package com.yiyuankeyan.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yiyuankeyan.domain.entity.AchAchievement;
import com.yiyuankeyan.domain.entity.AchAchievementProject;
import com.yiyuankeyan.domain.entity.EthApplication;
import com.yiyuankeyan.domain.entity.EthApplicationFile;
import com.yiyuankeyan.domain.entity.EthArchive;
import com.yiyuankeyan.domain.entity.EthCertificate;
import com.yiyuankeyan.domain.entity.EthDecision;
import com.yiyuankeyan.domain.entity.EthPrecheckRecord;
import com.yiyuankeyan.domain.entity.EthReviewTask;
import com.yiyuankeyan.domain.entity.FundBudget;
import com.yiyuankeyan.domain.entity.FundReimbursement;
import com.yiyuankeyan.domain.entity.ProjProject;
import com.yiyuankeyan.domain.entity.ProjProjectReview;
import com.yiyuankeyan.domain.entity.SysUser;
import com.yiyuankeyan.exception.BizException;
import com.yiyuankeyan.repository.AchAchievementProjectRepository;
import com.yiyuankeyan.repository.AchAchievementRepository;
import com.yiyuankeyan.repository.EthApplicationFileRepository;
import com.yiyuankeyan.repository.EthApplicationRepository;
import com.yiyuankeyan.repository.EthArchiveRepository;
import com.yiyuankeyan.repository.EthCertificateRepository;
import com.yiyuankeyan.repository.EthDecisionRepository;
import com.yiyuankeyan.repository.EthPrecheckRecordRepository;
import com.yiyuankeyan.repository.EthReviewTaskRepository;
import com.yiyuankeyan.repository.FundBudgetRepository;
import com.yiyuankeyan.repository.FundReimbursementRepository;
import com.yiyuankeyan.repository.ProjProjectRepository;
import com.yiyuankeyan.repository.ProjProjectReviewRepository;
import com.yiyuankeyan.repository.SysUserRepository;
import com.yiyuankeyan.security.JwtUserPrincipal;
import com.yiyuankeyan.security.RoleConstants;
import com.yiyuankeyan.service.EthicsService;
import com.yiyuankeyan.service.SystemLogService;
import com.yiyuankeyan.service.support.RoleDataScopeService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Service
@RequiredArgsConstructor
public class EthicsServiceImpl implements EthicsService {

    private static final TypeReference<List<Map<String, Object>>> LIST_MAP_TYPE = new TypeReference<>() {};

    private static final Set<String> APP_STATUS_SET = Set.of(
            "draft", "pending", "prechecked", "reviewing", "waiting", "approved", "rejected", "revision"
    );

    private static final Set<String> DECISION_STATUS_SET = Set.of(
            "pending", "approved", "conditional", "resubmit", "rejected"
    );

    private static final Set<String> TASK_SUBMITTED_SET = Set.of("submitted", "completed");
    private static final Set<String> ETHICS_DATA_READ_ROLES = Set.of(
            "admin", "research_manager", "researcher", "ethics_committee"
    );
    private static final Set<String> ETHICS_SUBMIT_ROLES = Set.of(
            "researcher"
    );
    private static final Set<String> ETHICS_REVIEW_ROLES = Set.of(
            "ethics_committee"
    );
    private static final Set<String> ETHICS_ASSIGN_READ_ROLES = Set.of(
            "admin", "research_manager", "ethics_committee"
    );

    private final EthApplicationRepository applicationRepository;
    private final EthApplicationFileRepository applicationFileRepository;
    private final EthPrecheckRecordRepository precheckRecordRepository;
    private final EthReviewTaskRepository reviewTaskRepository;
    private final EthDecisionRepository decisionRepository;
    private final EthCertificateRepository certificateRepository;
    private final EthArchiveRepository archiveRepository;
    private final ProjProjectRepository projectRepository;
    private final ProjProjectReviewRepository projectReviewRepository;
    private final FundBudgetRepository fundBudgetRepository;
    private final FundReimbursementRepository fundReimbursementRepository;
    private final AchAchievementRepository achievementRepository;
    private final AchAchievementProjectRepository achievementProjectRepository;
    private final SysUserRepository sysUserRepository;
    private final SystemLogService systemLogService;
    private final RoleDataScopeService roleDataScopeService;
    private final ObjectMapper objectMapper;

    @Value("${ethics.storage-path:uploads/ethics}")
    private String ethicsStoragePath;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> submitApplication(Map<String, Object> payload, String ip) {
        assertApplicationSubmitPermission();
        EthApplication application = new EthApplication();
        fillApplicationFromPayload(application, payload, true);
        application.setStatus("pending");
        application.setAssignStatus("pending");
        application.setApplyDate(LocalDate.now());
        if (!StringUtils.hasText(application.getApplicationNo())) {
            application.setApplicationNo(generateApplicationNo());
        }
        if (!StringUtils.hasText(application.getApplicant())) {
            application.setApplicant(currentDisplayName());
        }

        application.setCreatedBy(currentUsername());
        application.setUpdatedBy(currentUsername());
        EthApplication saved = applicationRepository.save(application);

        syncApplicationFiles(saved, payload.get("files"));
        ensureArchiveRecord(saved);
        if (Boolean.TRUE.equals(saved.getNeedDecision())) {
            ensureDecisionRecord(saved);
        }

        systemLogService.recordOper("ethics", "application-submit", "提交伦理申请", 1,
                String.valueOf(payload), "{\"id\":" + saved.getId() + "}", ip);
        return getApplicationDetail(saved.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> saveApplicationDraft(Map<String, Object> payload, String ip) {
        assertApplicationSubmitPermission();
        Long id = asLong(payload.get("id"));
        EthApplication application = id == null
                ? new EthApplication()
                : applicationRepository.findById(id).orElse(new EthApplication());
        if (application.getId() != null) {
            assertApplicationManagePermission(application);
        }

        fillApplicationFromPayload(application, payload, id == null);
        application.setStatus("draft");
        application.setAssignStatus(defaultIfBlank(application.getAssignStatus(), "pending"));
        if (!StringUtils.hasText(application.getApplicationNo())) {
            application.setApplicationNo(generateApplicationNo());
        }
        if (application.getApplyDate() == null) {
            application.setApplyDate(LocalDate.now());
        }
        if (!StringUtils.hasText(application.getApplicant())) {
            application.setApplicant(currentDisplayName());
        }
        if (!StringUtils.hasText(application.getCreatedBy())) {
            application.setCreatedBy(currentUsername());
        }
        application.setUpdatedBy(currentUsername());

        EthApplication saved = applicationRepository.save(application);
        if (payload.containsKey("files")) {
            syncApplicationFiles(saved, payload.get("files"));
        }
        ensureArchiveRecord(saved);

        systemLogService.recordOper("ethics", "application-draft", "保存伦理申请草稿", 1,
                String.valueOf(payload), "{\"id\":" + saved.getId() + "}", ip);
        return getApplicationDetail(saved.getId());
    }

    @Override
    public Map<String, Object> listApplications(Map<String, String> queryParams) {
        assertEthicsReadPermission();
        int page = parseInt(queryParams.get("page"), 1);
        int pageSize = parsePageSize(queryParams, 10);

        String keyword = trimToNull(queryParams.get("keyword"));
        String projectName = trimToNull(queryParams.get("projectName"));
        String applicant = trimToNull(queryParams.get("applicant"));
        String reviewType = normalizeReviewType(queryParams.get("reviewType"));
        String researchType = trimToNull(queryParams.get("researchType"));
        String status = normalizeApplicationStatus(queryParams.get("status"));
        LocalDate startDate = asLocalDate(queryParams.get("startDate"));
        LocalDate endDate = asLocalDate(queryParams.get("endDate"));

        Stream<EthApplication> stream = applicationRepository.findAllByOrderByIdDesc().stream()
                .filter(this::canReadApplication);
        if (StringUtils.hasText(keyword)) {
            stream = stream.filter(app -> containsIgnoreCase(app.getApplicationNo(), keyword)
                    || containsIgnoreCase(app.getProjectName(), keyword)
                    || containsIgnoreCase(app.getApplicant(), keyword)
                    || containsIgnoreCase(app.getLeader(), keyword));
        }
        if (StringUtils.hasText(projectName)) {
            stream = stream.filter(app -> containsIgnoreCase(app.getProjectName(), projectName));
        }
        if (StringUtils.hasText(applicant)) {
            stream = stream.filter(app -> containsIgnoreCase(app.getApplicant(), applicant)
                    || containsIgnoreCase(app.getLeader(), applicant));
        }
        if (StringUtils.hasText(reviewType)) {
            stream = stream.filter(app -> reviewType.equals(normalizeReviewType(app.getReviewType())));
        }
        if (StringUtils.hasText(researchType)) {
            stream = stream.filter(app -> researchType.equals(app.getResearchType()));
        }
        if (StringUtils.hasText(status)) {
            stream = stream.filter(app -> normalizeApplicationStatus(app.getStatus()).equals(status));
        }
        if (startDate != null) {
            stream = stream.filter(app -> app.getApplyDate() != null && !app.getApplyDate().isBefore(startDate));
        }
        if (endDate != null) {
            stream = stream.filter(app -> app.getApplyDate() != null && !app.getApplyDate().isAfter(endDate));
        }

        List<EthApplication> filtered = stream.toList();
        List<Map<String, Object>> rows = slice(filtered, page, pageSize).stream()
                .map(this::toApplicationListMap)
                .toList();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("list", rows);
        result.put("total", filtered.size());
        result.put("page", page);
        result.put("pageSize", pageSize);
        return result;
    }

    @Override
    public Map<String, Object> getApplicationDetail(Long id) {
        EthApplication application = getApplicationOrThrow(id);
        Map<String, Object> map = toApplicationDetailMap(application);
        map.put("precheckHistory", getPrecheckHistory(id));
        map.put("reviewTasks", reviewTaskRepository.findByApplicationIdOrderByIdDesc(id).stream()
                .map(this::toTaskMap).toList());
        map.put("projectSummary", buildProjectSummary(application.getProjectId()));
        if (canViewCrossModuleSummary()) {
            map.put("fundSummary", buildFundSummary(application.getProjectId()));
            map.put("achievementSummary", buildAchievementSummary(application.getProjectId()));
        } else {
            map.put("fundSummary", Collections.emptyMap());
            map.put("achievementSummary", Collections.emptyMap());
        }
        return map;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> updateApplication(Long id, Map<String, Object> payload, String ip) {
        EthApplication application = getApplicationOrThrow(id);
        assertApplicationManagePermission(application);
        fillApplicationFromPayload(application, payload, false);
        if (payload.containsKey("status")) {
            String targetStatus = normalizeApplicationStatus(asString(payload.get("status")));
            if (!canUpdateApplicationStatus(targetStatus)) {
                throw new BizException(403, "Current role cannot set this application status");
            }
            application.setStatus(targetStatus);
        }
        application.setUpdatedBy(currentUsername());
        EthApplication saved = applicationRepository.save(application);
        if (payload.containsKey("files")) {
            syncApplicationFiles(saved, payload.get("files"));
        }
        refreshArchiveByApplication(saved);

        systemLogService.recordOper("ethics", "application-update", "修改伦理申请", 1,
                String.valueOf(payload), "{\"id\":" + saved.getId() + "}", ip);
        return getApplicationDetail(saved.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteApplication(Long id, String ip) {
        EthApplication application = getApplicationOrThrow(id);
        assertApplicationManagePermission(application);
        List<EthApplicationFile> files = applicationFileRepository.findByApplicationIdOrderByIdDesc(id);
        for (EthApplicationFile file : files) {
            removeFileSilently(file.getFileUrl());
        }
        applicationFileRepository.deleteByApplicationId(id);
        precheckRecordRepository.deleteByApplicationId(id);
        reviewTaskRepository.deleteByApplicationId(id);
        decisionRepository.findByApplicationId(id).ifPresent(decision -> {
            certificateRepository.findByDecisionId(decision.getId()).ifPresent(certificateRepository::delete);
            decisionRepository.delete(decision);
        });
        certificateRepository.findByApplicationId(id).ifPresent(certificateRepository::delete);
        archiveRepository.findByApplicationId(id).ifPresent(archiveRepository::delete);
        applicationRepository.delete(application);

        systemLogService.recordOper("ethics", "application-delete", "删除伦理申请", 1,
                "{\"id\":" + id + "}", "{}", ip);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> uploadApplicationFile(MultipartFile file, String fileType, String ip) {
        if (file == null || file.isEmpty()) {
            throw new BizException(400, "File is required");
        }

        Path root = resolveStorageRoot();
        Path dayDir = root.resolve(LocalDate.now().toString());
        try {
            Files.createDirectories(dayDir);
            String originalName = StringUtils.hasText(file.getOriginalFilename()) ? file.getOriginalFilename() : "file.bin";
            String targetName = UUID.randomUUID().toString().replace("-", "") + "_" + originalName;
            Path target = dayDir.resolve(targetName);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

            EthApplicationFile saved = new EthApplicationFile();
            saved.setApplicationId(null);
            saved.setFileType(defaultIfBlank(fileType, resolveFileType(originalName)));
            saved.setFileName(originalName);
            saved.setFileUrl(target.toString());
            saved.setFileSize(file.getSize());
            saved.setUploader(currentDisplayName());
            saved = applicationFileRepository.save(saved);

            Map<String, Object> result = toAttachmentMap(saved);
            result.put("url", saved.getFileUrl());
            result.put("path", saved.getFileUrl());

            systemLogService.recordOper("ethics", "application-upload", "上传伦理申请文件", 1,
                    "{\"name\":\"" + originalName + "\"}", "{\"id\":" + saved.getId() + "}", ip);
            return result;
        } catch (IOException ex) {
            throw new BizException(500, "Failed to store file");
        }
    }

    @Override
    public Map<String, Object> listPrecheckApplications(Map<String, String> queryParams) {
        assertEthicsReviewPermission("precheck list");
        assertSecretaryPermission("view precheck list");
        Map<String, String> merged = new LinkedHashMap<>(queryParams);
        if (!StringUtils.hasText(merged.get("status"))) {
            merged.put("status", "pending");
        }
        return listApplications(merged);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitPrecheck(Long applicationId, Map<String, Object> payload, String ip) {
        assertEthicsReviewPermission("precheck");
        assertSecretaryPermission("submit precheck");
        EthApplication application = getApplicationOrThrow(applicationId);

        String result = defaultIfBlank(trimToNull(asString(payload.get("result"))), "passed");
        String targetStatus = switch (result) {
            case "passed" -> "prechecked";
            case "supplement" -> "waiting";
            case "rejected" -> "rejected";
            default -> "pending";
        };

        EthPrecheckRecord record = new EthPrecheckRecord();
        record.setApplicationId(applicationId);
        record.setResult(result);
        record.setComment(asString(payload.get("comment")));
        record.setSupplementList(asString(payload.get("supplementList")));
        record.setCheckItemsJson(asString(payload.get("checkItems")));
        record.setRiskLevel(asString(payload.get("riskLevel")));
        record.setNeedDecision(asBoolean(payload.get("needDecision")));
        record.setIsFirstReview(asBoolean(payload.get("isFirstReview")));
        record.setOperator(currentDisplayName());
        precheckRecordRepository.save(record);

        application.setStatus(targetStatus);
        application.setPrecheckDate(LocalDate.now());
        application.setUpdatedBy(currentUsername());
        if (payload.containsKey("riskLevel")) {
            application.setRiskLevel(asString(payload.get("riskLevel")));
        }
        if (payload.containsKey("needDecision")) {
            Boolean needDecision = asBoolean(payload.get("needDecision"));
            application.setNeedDecision(needDecision == null ? Boolean.TRUE : needDecision);
        }
        if (payload.containsKey("researchType")) {
            application.setResearchType(asString(payload.get("researchType")));
        }
        if (payload.containsKey("subjects")) {
            application.setSubjects(asString(payload.get("subjects")));
        }
        if (payload.containsKey("purpose")) {
            application.setPurpose(asString(payload.get("purpose")));
        }
        if (payload.containsKey("method")) {
            application.setMethod(asString(payload.get("method")));
        }
        if ("passed".equals(result)) {
            application.setAssignStatus("pending");
        }
        applicationRepository.save(application);
        refreshArchiveByApplication(application);
        syncProjectEthicsFeedback(application, null, null, ip);

        systemLogService.recordOper("ethics", "precheck-submit", "提交伦理预审结果", 1,
                String.valueOf(payload), "{\"id\":" + applicationId + "}", ip);
    }

    @Override
    public List<Map<String, Object>> getPrecheckHistory(Long applicationId) {
        getApplicationOrThrow(applicationId);
        return precheckRecordRepository.findByApplicationIdOrderByIdDesc(applicationId).stream()
                .map(this::toPrecheckMap)
                .toList();
    }

    @Override
    public Map<String, Object> listAssignApplications(Map<String, String> queryParams) {
        assertEthicsAssignReadPermission("assign list");
        assertSecretaryPermission("view assign list");
        int page = parseInt(queryParams.get("page"), 1);
        int pageSize = parsePageSize(queryParams, 10);
        String keyword = trimToNull(queryParams.get("keyword"));

        Stream<EthApplication> stream = applicationRepository.findAllByOrderByIdDesc().stream()
                .filter(this::canReadApplication)
                .filter(app -> !"draft".equals(normalizeApplicationStatus(app.getStatus())))
                .filter(app -> !"pending".equals(normalizeApplicationStatus(app.getStatus())))
                .filter(app -> !"completed".equals(defaultIfBlank(app.getAssignStatus(), "pending")));
        if (StringUtils.hasText(keyword)) {
            stream = stream.filter(app -> containsIgnoreCase(app.getApplicationNo(), keyword)
                    || containsIgnoreCase(app.getProjectName(), keyword));
        }

        List<EthApplication> filtered = stream.toList();
        List<Map<String, Object>> rows = slice(filtered, page, pageSize).stream()
                .map(app -> {
                    Map<String, Object> map = new LinkedHashMap<>();
                    map.put("id", app.getId());
                    map.put("applicationId", app.getId());
                    map.put("applicationNo", app.getApplicationNo());
                    map.put("projectName", app.getProjectName());
                    map.put("applicant", defaultIfBlank(app.getApplicant(), app.getLeader()));
                    String reviewType = normalizeReviewType(app.getReviewType());
                    String reviewMethod = trimToNull(app.getReviewMethod());
                    if (StringUtils.hasText(reviewMethod)) {
                        reviewMethod = normalizeReviewMethod(reviewMethod);
                    }
                    String assignStatus = defaultIfBlank(app.getAssignStatus(), "pending");
                    map.put("reviewType", reviewType);
                    map.put("reviewTypeLabel", reviewTypeLabel(reviewType));
                    map.put("reviewMethod", reviewMethod);
                    map.put("reviewMethodLabel", reviewMethodLabel(reviewMethod));
                    map.put("needDecision", app.getNeedDecision());
                    map.put("riskLevel", defaultIfBlank(app.getRiskLevel(), "medium"));
                    map.put("assignStatus", assignStatus);
                    map.put("assignStatusLabel", assignStatusLabel(assignStatus));
                    map.put("assignedReviewers", readStringList(app.getAssignedReviewerNamesJson()));
                    return map;
                }).toList();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("list", rows);
        result.put("total", filtered.size());
        result.put("page", page);
        result.put("pageSize", pageSize);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignReviewTask(Long applicationId, Map<String, Object> payload, String ip) {
        assertEthicsReviewPermission("assign review task");
        assertSecretaryPermission("assign review tasks");
        EthApplication application = getApplicationOrThrow(applicationId);
        Boolean needDecision = null;
        if (payload.containsKey("needDecision")) {
            needDecision = asBoolean(payload.get("needDecision"));
            application.setNeedDecision(needDecision == null ? Boolean.TRUE : needDecision);
        }

        List<Long> reviewerIds = asLongList(payload.get("reviewerIds"));
        List<String> reviewerNames = asStringList(payload.get("reviewerNames"));
        List<String> roleTypes = asStringList(payload.get("roleTypes"));
        if (reviewerIds.isEmpty() && reviewerNames.isEmpty()) {
            throw new BizException(400, "reviewerIds or reviewerNames is required");
        }

        Map<Long, SysUser> userMap = sysUserRepository.findAllById(reviewerIds).stream()
                .collect(Collectors.toMap(SysUser::getId, user -> user));
        if (reviewerNames.isEmpty()) {
            reviewerNames = reviewerIds.stream()
                    .map(userMap::get)
                    .filter(Objects::nonNull)
                    .map(SysUser::getName)
                    .toList();
        }
        if (reviewerIds.isEmpty()) {
            List<Long> ids = new ArrayList<>();
            for (String reviewerName : reviewerNames) {
                Optional<SysUser> user = sysUserRepository.findByRoleAndDeletedFalseOrderByIdDesc("ethics_committee")
                        .stream().filter(item -> reviewerName.equals(item.getName())).findFirst();
                user.ifPresent(value -> ids.add(value.getId()));
            }
            reviewerIds = ids;
        }
        if (reviewerNames.isEmpty()) {
            throw new BizException(400, "reviewers is required");
        }

        reviewTaskRepository.deleteByApplicationId(applicationId);
        if (Boolean.FALSE.equals(needDecision)) {
            decisionRepository.findByApplicationId(applicationId)
                    .filter(decision -> "pending".equals(normalizeDecisionStatus(decision.getStatus())))
                    .ifPresent(decisionRepository::delete);
        }

        String reviewMethod = normalizeReviewMethod(defaultIfBlank(asString(payload.get("reviewMethod")), defaultReviewMethod(application)));
        Long meetingId = asLong(payload.get("meetingId"));
        LocalDate deadline = asLocalDate(payload.get("deadline"));
        String remark = asString(payload.get("remark"));

        int size = Math.max(reviewerNames.size(), reviewerIds.size());
        List<Long> assignedIds = new ArrayList<>();
        List<String> assignedNames = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            Long reviewerId = i < reviewerIds.size() ? reviewerIds.get(i) : null;
            String reviewerName = i < reviewerNames.size() ? reviewerNames.get(i) : null;
            if (!StringUtils.hasText(reviewerName) && reviewerId != null) {
                reviewerName = Optional.ofNullable(userMap.get(reviewerId)).map(SysUser::getName).orElse(null);
            }
            if (!StringUtils.hasText(reviewerName)) {
                continue;
            }

            EthReviewTask task = new EthReviewTask();
            task.setApplicationId(applicationId);
            task.setReviewerId(reviewerId);
            task.setReviewerName(reviewerName);
            task.setReviewerRole(i < roleTypes.size() ? roleTypes.get(i) : inferReviewerRole(i, reviewMethod));
            task.setReviewMethod(reviewMethod);
            task.setStatus("pending");
            task.setMeetingId(meetingId);
            task.setDeadline(deadline);
            task.setRemark(remark);
            reviewTaskRepository.save(task);

            if (reviewerId != null) {
                assignedIds.add(reviewerId);
            }
            assignedNames.add(reviewerName);
        }
        if (assignedNames.isEmpty()) {
            throw new BizException(400, "No valid reviewer found");
        }

        application.setReviewMethod(reviewMethod);
        application.setAssignStatus("assigned");
        application.setStatus("reviewing");
        application.setAssignedReviewerIdsJson(writeJson(assignedIds));
        application.setAssignedReviewerNamesJson(writeJson(assignedNames));
        application.setUpdatedBy(currentUsername());
        applicationRepository.save(application);

        refreshArchiveByApplication(application);

        systemLogService.recordOper("ethics", "assign-task", "分配伦理审查任务", 1,
                String.valueOf(payload), "{\"id\":" + applicationId + "}", ip);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> batchAssignTasks(Map<String, Object> payload, String ip) {
        assertEthicsReviewPermission("batch assign review tasks");
        assertSecretaryPermission("batch assign review tasks");
        List<Long> applicationIds = asLongList(payload.get("applicationIds"));
        if (applicationIds.isEmpty()) {
            applicationIds = asLongList(payload.get("ids"));
        }
        if (applicationIds.isEmpty()) {
            throw new BizException(400, "applicationIds is required");
        }

        List<SysUser> reviewers = sysUserRepository.findByRoleAndDeletedFalseOrderByIdDesc("ethics_committee")
                .stream()
                .filter(user -> user.getStatus() != null && user.getStatus() == 1)
                .toList();
        if (reviewers.isEmpty()) {
            throw new BizException(400, "No available committee reviewer");
        }

        int success = 0;
        for (Long applicationId : applicationIds) {
            EthApplication application = getApplicationOrThrow(applicationId);
            String reviewMethod = defaultReviewMethod(application);
            int needCount = "meeting".equals(reviewMethod) ? 2 : 1;
            List<SysUser> selected = reviewers.stream().limit(Math.max(1, needCount)).toList();

            Map<String, Object> assignPayload = new LinkedHashMap<>();
            assignPayload.put("reviewMethod", reviewMethod);
            assignPayload.put("reviewerIds", selected.stream().map(SysUser::getId).toList());
            assignPayload.put("reviewerNames", selected.stream().map(SysUser::getName).toList());
            assignPayload.put("roleTypes", buildDefaultRoleTypes(selected.size(),
                    reviewMethod));
            assignPayload.put("remark", "Batch assign");
            assignReviewTask(applicationId, assignPayload, ip);
            success++;
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("total", applicationIds.size());
        result.put("success", success);
        return result;
    }

    @Override
    public List<Map<String, Object>> getReviewerWorkload() {
        assertEthicsAssignReadPermission("reviewer workload");
        List<SysUser> reviewers = sysUserRepository.findByRoleAndDeletedFalseOrderByIdDesc("ethics_committee");
        List<EthReviewTask> allTasks = reviewTaskRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));
        YearMonth currentMonth = YearMonth.now();

        List<Map<String, Object>> rows = new ArrayList<>();
        for (SysUser reviewer : reviewers) {
            List<EthReviewTask> mine = allTasks.stream()
                    .filter(task -> Objects.equals(task.getReviewerId(), reviewer.getId())
                            || Objects.equals(task.getReviewerName(), reviewer.getName()))
                    .toList();
            long pendingCount = mine.stream().filter(task -> "pending".equals(task.getStatus())).count();
            long completedCount = mine.stream()
                    .filter(task -> TASK_SUBMITTED_SET.contains(defaultIfBlank(task.getStatus(), "")))
                    .filter(task -> task.getSubmitTime() != null && currentMonth.equals(YearMonth.from(task.getSubmitTime())))
                    .count();

            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", reviewer.getId());
            map.put("name", reviewer.getName());
            map.put("role", roleFromEthicsSubRole(reviewer.getEthicsSubRole()));
            map.put("title", roleTitle(roleFromEthicsSubRole(reviewer.getEthicsSubRole())));
            map.put("specialty", defaultIfBlank(reviewer.getDepartment(), "伦理审查"));
            map.put("pendingCount", pendingCount);
            map.put("completedCount", completedCount);
            map.put("totalCount", mine.size());
            map.put("status", reviewer.getStatus() != null && reviewer.getStatus() == 1 ? "available" : "paused");
            rows.add(map);
        }
        rows.sort(Comparator.comparingLong(item -> asLongValue(item.get("pendingCount"))));
        return rows;
    }

    @Override
    public Map<String, Object> listMyReviewTasks(Map<String, String> queryParams) {
        assertEthicsReviewPermission("my review tasks");
        assertReviewerPermission("view my review tasks");
        int page = parseInt(queryParams.get("page"), 1);
        int pageSize = parsePageSize(queryParams, 10);
        String status = trimToNull(queryParams.get("status"));

        Long currentUserId = currentUserId();
        String currentName = currentDisplayName();
        Stream<EthReviewTask> stream = reviewTaskRepository.findAll(Sort.by(Sort.Direction.DESC, "id")).stream()
                .filter(task -> Objects.equals(task.getReviewerId(), currentUserId)
                        || containsIgnoreCase(task.getReviewerName(), currentName));
        if ("pending".equals(status)) {
            stream = stream.filter(task -> "pending".equals(task.getStatus()));
        } else if ("completed".equals(status)) {
            stream = stream.filter(task -> TASK_SUBMITTED_SET.contains(defaultIfBlank(task.getStatus(), "")));
        }

        List<EthReviewTask> filtered = stream.toList();
        List<Map<String, Object>> rows = slice(filtered, page, pageSize).stream()
                .map(this::toTaskMap)
                .toList();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("list", rows);
        result.put("total", filtered.size());
        result.put("page", page);
        result.put("pageSize", pageSize);
        return result;
    }

    @Override
    public Map<String, Object> getReviewTaskDetail(Long taskId) {
        assertEthicsReviewPermission("review task detail");
        EthReviewTask task = getReviewTaskOrThrow(taskId);
        Map<String, Object> map = toTaskMap(task);
        EthApplication application = getApplicationOrThrow(task.getApplicationId());
        map.put("application", toApplicationDetailMap(application));
        map.put("attachments", readApplicationAttachments(application));
        map.put("reviewPoints", readListMap(defaultIfBlank(task.getDraftReviewPointsJson(), task.getReviewPointsJson())));
        return map;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveReviewDraft(Long taskId, Map<String, Object> payload, String ip) {
        assertEthicsReviewPermission("save review draft");
        assertReviewerPermission("save review draft");
        EthReviewTask task = getReviewTaskOrThrow(taskId);
        task.setDraftSuggestion(normalizeSuggestion(asString(payload.get("suggestion"))));
        task.setDraftMainIssues(asString(payload.get("mainIssues")));
        task.setDraftModificationSuggestions(asString(payload.get("modificationSuggestions")));
        task.setDraftOpinion(defaultIfBlank(asString(payload.get("draftOpinion")), asString(payload.get("opinion"))));
        task.setDraftReviewPointsJson(asString(payload.get("reviewPoints")));
        reviewTaskRepository.save(task);

        systemLogService.recordOper("ethics", "review-draft", "保存伦理审查草稿", 1,
                String.valueOf(payload), "{\"id\":" + taskId + "}", ip);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitReview(Long taskId, Map<String, Object> payload, String ip) {
        assertEthicsReviewPermission("submit review");
        assertReviewerPermission("submit review");
        EthReviewTask task = getReviewTaskOrThrow(taskId);
        String suggestion = normalizeSuggestion(asString(payload.get("suggestion")));
        if (!StringUtils.hasText(suggestion)) {
            throw new BizException(400, "suggestion is required");
        }

        task.setSuggestion(suggestion);
        task.setMainIssues(asString(payload.get("mainIssues")));
        task.setModificationSuggestions(asString(payload.get("modificationSuggestions")));
        task.setOpinion(asString(payload.get("opinion")));
        task.setReviewPointsJson(asString(payload.get("reviewPoints")));
        task.setStatus("submitted");
        task.setSubmitTime(LocalDateTime.now());
        reviewTaskRepository.save(task);

        EthApplication application = getApplicationOrThrow(task.getApplicationId());
        List<EthReviewTask> allTasks = reviewTaskRepository.findByApplicationIdOrderByIdDesc(task.getApplicationId());
        boolean allSubmitted = allTasks.stream().allMatch(item -> TASK_SUBMITTED_SET.contains(defaultIfBlank(item.getStatus(), "")));
        if (allSubmitted) {
            application.setAssignStatus("completed");
            application.setReviewDate(LocalDate.now());
            if (Boolean.TRUE.equals(application.getNeedDecision())) {
                application.setStatus("waiting");
                ensureDecisionRecord(application);
            } else {
                applyAppFinalStatusFromTasks(application, allTasks);
            }
            application.setUpdatedBy(currentUsername());
            applicationRepository.save(application);
            refreshArchiveByApplication(application);
            syncProjectEthicsFeedback(application, null, null, ip);
        }

        systemLogService.recordOper("ethics", "review-submit", "提交伦理审查意见", 1,
                String.valueOf(payload), "{\"id\":" + taskId + "}", ip);
    }

    @Override
    public byte[] downloadReviewMaterials(Long taskId) {
        assertEthicsReviewPermission("download review materials");
        EthReviewTask task = getReviewTaskOrThrow(taskId);
        EthApplication app = getApplicationOrThrow(task.getApplicationId());

        Map<String, byte[]> entries = new LinkedHashMap<>();
        StringBuilder summary = new StringBuilder();
        summary.append("ApplicationNo: ").append(defaultIfBlank(app.getApplicationNo(), "")).append('\n');
        summary.append("ProjectName: ").append(defaultIfBlank(app.getProjectName(), "")).append('\n');
        summary.append("Applicant: ").append(defaultIfBlank(app.getApplicant(), "")).append('\n');
        summary.append("ReviewMethod: ").append(defaultIfBlank(app.getReviewMethod(), "")).append('\n');
        summary.append("TaskId: ").append(task.getId()).append('\n');
        entries.put("summary.txt", summary.toString().getBytes(StandardCharsets.UTF_8));

        List<Map<String, Object>> files = readApplicationAttachments(app);
        entries.put("attachments.json", writeJson(defaultIfBlank(writeJson(files), "[]")).getBytes(StandardCharsets.UTF_8));
        return createZip(entries);
    }

    @Override
    public Map<String, Object> listDecisions(Map<String, String> queryParams) {
        assertEthicsReviewPermission("decision list");
        assertDecisionMakerPermission("view decision list");
        int page = parseInt(queryParams.get("page"), 1);
        int pageSize = parsePageSize(queryParams, 10);
        String keyword = trimToNull(queryParams.get("keyword"));
        String result = normalizeDecisionStatus(trimToNull(queryParams.get("result")));
        if (!StringUtils.hasText(result)) {
            result = normalizeDecisionStatus(trimToNull(queryParams.get("status")));
        }

        ensureDecisionRowsFromApplications();

        List<EthDecision> all = decisionRepository.findAllByOrderByIdDesc();
        Stream<EthDecision> stream = all.stream()
                .filter(this::canReadDecision)
                .filter(this::canDisplayDecision);
        if (StringUtils.hasText(keyword)) {
            stream = stream.filter(decision -> {
                EthApplication app = applicationRepository.findById(decision.getApplicationId()).orElse(null);
                if (app == null) {
                    return false;
                }
                return containsIgnoreCase(app.getProjectName(), keyword)
                        || containsIgnoreCase(app.getApplicationNo(), keyword)
                        || containsIgnoreCase(app.getApplicant(), keyword);
            });
        }
        if (StringUtils.hasText(result)) {
            String finalResult = result;
            stream = stream.filter(decision -> finalResult.equals(normalizeDecisionStatus(decision.getStatus())));
        }

        List<EthDecision> filtered = stream.toList();
        List<Map<String, Object>> rows = slice(filtered, page, pageSize).stream()
                .map(this::toDecisionMap)
                .toList();

        Map<String, Object> map = new LinkedHashMap<>();
        map.put("list", rows);
        map.put("total", filtered.size());
        map.put("page", page);
        map.put("pageSize", pageSize);
        return map;
    }

    @Override
    public Map<String, Object> getDecisionDetail(Long decisionId) {
        assertEthicsReviewPermission("decision detail");
        EthDecision decision = resolveDecisionByAnyId(decisionId);
        Map<String, Object> map = toDecisionMap(decision);
        map.put("opinions", getReviewOpinionsSummary(decision.getApplicationId()));
        EthApplication app = getApplicationOrThrow(decision.getApplicationId());
        map.put("projectSummary", buildProjectSummary(app.getProjectId()));
        if (canViewCrossModuleSummary()) {
            map.put("fundSummary", buildFundSummary(app.getProjectId()));
            map.put("achievementSummary", buildAchievementSummary(app.getProjectId()));
        } else {
            map.put("fundSummary", Collections.emptyMap());
            map.put("achievementSummary", Collections.emptyMap());
        }
        return map;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void makeDecision(Long decisionId, Map<String, Object> payload, String ip) {
        assertEthicsReviewPermission("make decision");
        assertDecisionMakerPermission("make decision");
        EthDecision decision = resolveDecisionByAnyId(decisionId);
        EthApplication application = getApplicationOrThrow(decision.getApplicationId());
        assertDecisionReady(application);
        String result = normalizeDecisionStatus(asString(payload.get("result")));
        if (!StringUtils.hasText(result)) {
            throw new BizException(400, "result is required");
        }

        decision.setStatus(result);
        decision.setComment(asString(payload.get("comment")));
        decision.setConditions(asString(payload.get("conditions")));
        decision.setRejectReason(asString(payload.get("rejectReason")));
        decision.setValidUntil(asLocalDate(payload.get("validUntil")));
        decision.setDecisionBy(currentDisplayName());
        decision.setDecisionTime(LocalDateTime.now());
        decisionRepository.save(decision);

        applyApplicationStatusByDecision(application, result);
        application.setUpdatedBy(currentUsername());
        applicationRepository.save(application);
        refreshArchiveByApplication(application);
        syncProjectEthicsFeedback(application, decision, null, ip);

        systemLogService.recordOper("ethics", "decision-make", "做出伦理决定", 1,
                String.valueOf(payload), "{\"id\":" + decision.getId() + "}", ip);
    }

    @Override
    public List<Map<String, Object>> getReviewOpinionsSummary(Long id) {
        assertEthicsReviewPermission("review opinions summary");
        Long applicationId = id;
        if (applicationRepository.findById(id).isEmpty()) {
            Optional<EthDecision> byDecision = decisionRepository.findById(id);
            if (byDecision.isPresent()) {
                applicationId = byDecision.get().getApplicationId();
            }
        }
        final Long targetApplicationId = applicationId;
        return reviewTaskRepository.findByApplicationIdOrderByIdDesc(targetApplicationId).stream()
                .filter(task -> TASK_SUBMITTED_SET.contains(defaultIfBlank(task.getStatus(), "")))
                .map(task -> {
                    Map<String, Object> map = new LinkedHashMap<>();
                    map.put("taskId", task.getId());
                    map.put("reviewer", task.getReviewerName());
                    map.put("role", task.getReviewerRole());
                    map.put("suggestion", task.getSuggestion());
                    map.put("opinion", task.getOpinion());
                    map.put("submitTime", formatDateTime(task.getSubmitTime()));
                    return map;
                }).toList();
    }

    @Override
    public Map<String, Object> getDecisionStats() {
        assertEthicsReviewPermission("decision statistics");
        List<EthDecision> all = decisionRepository.findAllByOrderByIdDesc().stream()
                .filter(this::canReadDecision)
                .filter(this::canDisplayDecision)
                .toList();
        long pending = all.stream().filter(item -> "pending".equals(normalizeDecisionStatus(item.getStatus()))).count();
        long approved = all.stream().filter(item -> "approved".equals(normalizeDecisionStatus(item.getStatus()))).count();
        long conditional = all.stream().filter(item -> "conditional".equals(normalizeDecisionStatus(item.getStatus()))).count();
        long resubmit = all.stream().filter(item -> "resubmit".equals(normalizeDecisionStatus(item.getStatus()))).count();
        long rejected = all.stream().filter(item -> "rejected".equals(normalizeDecisionStatus(item.getStatus()))).count();

        Map<String, Object> map = new LinkedHashMap<>();
        map.put("total", all.size());
        map.put("pending", pending);
        map.put("approved", approved);
        map.put("conditional", conditional);
        map.put("resubmit", resubmit);
        map.put("rejected", rejected);
        map.put("approvalRate", all.isEmpty() ? 0 : round2((approved + conditional) * 100.0 / all.size()));
        return map;
    }

    @Override
    public Map<String, Object> listCertificates(Map<String, String> queryParams) {
        assertEthicsReviewPermission("certificate list");
        int page = parseInt(queryParams.get("page"), 1);
        int pageSize = parsePageSize(queryParams, 10);
        String keyword = trimToNull(queryParams.get("keyword"));
        String status = trimToNull(queryParams.get("status"));

        Stream<EthCertificate> stream = certificateRepository.findAllByOrderByIdDesc().stream()
                .filter(this::canReadCertificate);
        if (StringUtils.hasText(keyword)) {
            stream = stream.filter(cert -> {
                EthApplication app = applicationRepository.findById(cert.getApplicationId()).orElse(null);
                if (app == null) {
                    return containsIgnoreCase(cert.getCertificateNo(), keyword);
                }
                return containsIgnoreCase(cert.getCertificateNo(), keyword)
                        || containsIgnoreCase(app.getProjectName(), keyword)
                        || containsIgnoreCase(app.getApplicationNo(), keyword);
            });
        }
        if (StringUtils.hasText(status)) {
            stream = stream.filter(cert -> status.equals(certStatusForView(cert)));
        }

        List<EthCertificate> filtered = stream.toList();
        List<Map<String, Object>> rows = slice(filtered, page, pageSize).stream()
                .map(this::toCertificateMap)
                .toList();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("list", rows);
        result.put("total", filtered.size());
        result.put("page", page);
        result.put("pageSize", pageSize);
        return result;
    }

    @Override
    public Map<String, Object> getCertificateDetail(Long certificateId) {
        assertEthicsReviewPermission("certificate detail");
        EthCertificate certificate = resolveCertificateByAnyId(certificateId);
        return toCertificateMap(certificate);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> generateCertificate(Long id, Map<String, Object> payload, String ip) {
        assertEthicsReviewPermission("generate certificate");
        EthDecision decision = null;
        EthApplication application = null;

        Optional<EthDecision> decisionById = decisionRepository.findById(id);
        if (decisionById.isPresent()) {
            decision = decisionById.get();
            application = getApplicationOrThrow(decision.getApplicationId());
        } else {
            Optional<EthArchive> archive = archiveRepository.findById(id);
            if (archive.isPresent()) {
                application = getApplicationOrThrow(archive.get().getApplicationId());
                decision = decisionRepository.findByApplicationId(application.getId()).orElse(null);
            } else if (applicationRepository.findById(id).isPresent()) {
                application = getApplicationOrThrow(id);
                decision = decisionRepository.findByApplicationId(application.getId()).orElse(null);
            }
        }
        if (application == null) {
            throw new BizException(404, "Application not found");
        }

        if (decision == null) {
            if (Boolean.TRUE.equals(application.getNeedDecision())) {
                throw new BizException(400, "Decision record not found");
            }
            if (!"approved".equals(normalizeApplicationStatus(application.getStatus()))) {
                throw new BizException(400, "Only approved application can generate certificate");
            }
            decision = new EthDecision();
            decision.setApplicationId(application.getId());
            decision.setStatus("approved");
            decision.setComment("Application approved");
            decision.setDecisionBy(currentDisplayName());
            decision.setDecisionTime(LocalDateTime.now());
            decision = decisionRepository.save(decision);
        }

        String decisionStatus = normalizeDecisionStatus(decision.getStatus());
        if (!"approved".equals(decisionStatus) && !"conditional".equals(decisionStatus)) {
            throw new BizException(400, "Current decision does not support certificate generation");
        }

        Long finalApplicationId = application.getId();
        EthCertificate certificate = certificateRepository.findByDecisionId(decision.getId())
                .or(() -> certificateRepository.findByApplicationId(finalApplicationId))
                .orElseGet(EthCertificate::new);

        if (!StringUtils.hasText(certificate.getCertificateNo())) {
            certificate.setCertificateNo(generateCertificateNo());
        }
        certificate.setApplicationId(application.getId());
        certificate.setDecisionId(decision.getId());
        certificate.setStatus("valid");
        LocalDate validUntil = asLocalDate(payload.get("validUntil"));
        if (validUntil == null) {
            validUntil = decision.getValidUntil();
        }
        if (validUntil == null) {
            validUntil = LocalDate.now().plusYears(1);
        }
        certificate.setValidUntil(validUntil);
        certificate.setApprovalDate(LocalDate.now());
        certificate.setRemark(asString(payload.get("remark")));
        certificate.setChairman(currentDisplayName());
        if (!StringUtils.hasText(certificate.getCreatedBy())) {
            certificate.setCreatedBy(currentUsername());
        }
        EthCertificate saved = certificateRepository.save(certificate);

        refreshArchiveByApplication(application);
        syncProjectEthicsFeedback(application, decision, saved, ip);
        systemLogService.recordOper("ethics", "certificate-generate", "生成伦理证书", 1,
                String.valueOf(payload), "{\"id\":" + saved.getId() + "}", ip);
        return toCertificateMap(saved);
    }

    @Override
    public byte[] downloadCertificate(Long certificateId) {
        assertEthicsReviewPermission("download certificate");
        EthCertificate certificate = resolveCertificateByAnyId(certificateId);
        return buildCertificatePdfBytes(certificate);
    }

    @Override
    public byte[] printCertificate(Long certificateId) {
        assertEthicsReviewPermission("print certificate");
        EthCertificate certificate = resolveCertificateByAnyId(certificateId);
        return buildCertificatePdfBytes(certificate);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void revokeCertificate(Long id, Map<String, Object> payload, String ip) {
        assertEthicsReviewPermission("revoke certificate");
        EthCertificate certificate = resolveCertificateByAnyId(id);
        certificate.setStatus("revoked");
        certificate.setRevokeReason(asString(payload.get("reason")));
        certificate.setRevokeDescription(asString(payload.get("description")));
        certificate.setRevokeTime(LocalDateTime.now());
        certificateRepository.save(certificate);

        applicationRepository.findById(certificate.getApplicationId()).ifPresent(application -> {
            refreshArchiveByApplication(application);
            syncProjectEthicsFeedback(application, null, certificate, ip);
        });
        systemLogService.recordOper("ethics", "certificate-revoke", "撤销伦理证书", 1,
                String.valueOf(payload), "{\"id\":" + certificate.getId() + "}", ip);
    }

    @Override
    public byte[] batchExportCertificates(List<Long> ids) {
        assertEthicsReviewPermission("export certificates");
        List<EthCertificate> rows;
        if (ids == null || ids.isEmpty()) {
            rows = certificateRepository.findAllByOrderByIdDesc();
        } else {
            rows = certificateRepository.findAllById(ids);
            rows.sort(Comparator.comparing(EthCertificate::getId).reversed());
        }
        rows = rows.stream().filter(this::canReadCertificate).toList();

        StringBuilder sb = new StringBuilder();
        sb.append("ID,批件编号,申请编号,项目名称,负责人,状态,批准日期,有效期至\n");
        for (EthCertificate certificate : rows) {
            EthApplication app = applicationRepository.findById(certificate.getApplicationId()).orElse(null);
            sb.append(certificate.getId()).append(',')
                    .append(safeCsv(certificate.getCertificateNo())).append(',')
                    .append(safeCsv(app == null ? null : app.getApplicationNo())).append(',')
                    .append(safeCsv(app == null ? null : app.getProjectName())).append(',')
                    .append(safeCsv(app == null ? null : defaultIfBlank(app.getLeader(), app.getApplicant()))).append(',')
                    .append(safeCsv(certStatusForView(certificate))).append(',')
                    .append(safeCsv(formatDate(certificate.getApprovalDate()))).append(',')
                    .append(safeCsv(formatDate(certificate.getValidUntil())))
                    .append('\n');
        }
        return utf8WithBom(sb.toString());
    }

    @Override
    public Map<String, Object> getCertificateStats() {
        assertEthicsReviewPermission("certificate statistics");
        List<EthCertificate> rows = certificateRepository.findAllByOrderByIdDesc().stream()
                .filter(this::canReadCertificate)
                .toList();
        long valid = rows.stream().filter(cert -> "valid".equals(certStatusForView(cert))).count();
        long expiring = rows.stream().filter(cert -> "expiring".equals(certStatusForView(cert))).count();
        long expired = rows.stream().filter(cert -> "expired".equals(certStatusForView(cert))).count();
        long revoked = rows.stream().filter(cert -> "revoked".equals(certStatusForView(cert))).count();

        long pendingGenerate = decisionRepository.findAllByOrderByIdDesc().stream()
                .filter(this::canReadDecision)
                .filter(decision -> {
                    String status = normalizeDecisionStatus(decision.getStatus());
                    return "approved".equals(status) || "conditional".equals(status);
                })
                .filter(decision -> certificateRepository.findByDecisionId(decision.getId()).isEmpty())
                .count();

        Map<String, Object> map = new LinkedHashMap<>();
        map.put("total", rows.size());
        map.put("valid", valid);
        map.put("expiring", expiring);
        map.put("expired", expired);
        map.put("revoked", revoked);
        map.put("pendingGenerate", pendingGenerate);
        return map;
    }

    @Override
    public Map<String, Object> listCommitteeMembers(Map<String, String> queryParams) {
        assertEthicsReviewPermission("committee member list");
        int page = parseInt(queryParams.get("page"), 1);
        int pageSize = parsePageSize(queryParams, 10);
        String keyword = trimToNull(queryParams.get("keyword"));
        String status = trimToNull(queryParams.get("status"));

        String roleFilter = trimToNull(queryParams.get("role"));
        if (!StringUtils.hasText(roleFilter)) {
            roleFilter = trimToNull(queryParams.get("ethicsSubRole"));
        }
        if (StringUtils.hasText(roleFilter)) {
            roleFilter = normalizeCommitteeRole(roleFilter);
        }

        Stream<SysUser> stream = sysUserRepository.findByRoleAndDeletedFalseOrderByIdDesc("ethics_committee").stream();
        if (StringUtils.hasText(keyword)) {
            stream = stream.filter(user -> containsIgnoreCase(user.getName(), keyword)
                    || containsIgnoreCase(user.getUsername(), keyword)
                    || containsIgnoreCase(user.getPhone(), keyword)
                    || containsIgnoreCase(user.getEmail(), keyword)
                    || containsIgnoreCase(user.getDepartment(), keyword));
        }
        if (StringUtils.hasText(status)) {
            if ("active".equalsIgnoreCase(status)) {
                stream = stream.filter(user -> user.getStatus() != null && user.getStatus() == 1);
            } else if ("inactive".equalsIgnoreCase(status) || "disabled".equalsIgnoreCase(status)) {
                stream = stream.filter(user -> user.getStatus() == null || user.getStatus() != 1);
            }
        }
        if (StringUtils.hasText(roleFilter)) {
            String finalRoleFilter = roleFilter;
            stream = stream.filter(user -> finalRoleFilter.equals(roleFromEthicsSubRole(user.getEthicsSubRole())));
        }

        List<SysUser> filtered = stream.toList();
        List<Map<String, Object>> rows = slice(filtered, page, pageSize).stream()
                .map(this::toCommitteeMemberMap)
                .toList();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("list", rows);
        result.put("total", filtered.size());
        result.put("page", page);
        result.put("pageSize", pageSize);
        return result;
    }

    @Override
    public Map<String, Object> getCommitteeMemberDetail(Long userId) {
        assertEthicsReviewPermission("committee member detail");
        SysUser user = getUserOrThrow(userId);
        if (!"ethics_committee".equals(user.getRole())) {
            throw new BizException(404, "Committee member not found");
        }
        return toCommitteeMemberMap(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeMemberRole(Long userId, Map<String, Object> payload, String ip) {
        assertEthicsReviewPermission("change committee member role");
        SysUser user = getUserOrThrow(userId);
        if (!"ethics_committee".equals(user.getRole())) {
            throw new BizException(400, "User is not ethics committee member");
        }
        String ethicsSubRole = normalizeEthicsSubRole(asString(payload.get("ethicsSubRole")));
        if (!StringUtils.hasText(ethicsSubRole)) {
            throw new BizException(400, "ethicsSubRole is required");
        }
        user.setEthicsSubRole(ethicsSubRole);
        sysUserRepository.save(user);

        systemLogService.recordOper("ethics", "committee-change-role", "修改委员角色", 1,
                String.valueOf(payload), "{\"id\":" + userId + "}", ip);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> addMember(Map<String, Object> payload, String ip) {
        assertEthicsReviewPermission("add committee member");
        Long userId = asLong(payload.get("userId"));
        SysUser user;
        if (userId != null) {
            user = getUserOrThrow(userId);
        } else {
            String username = trimToNull(asString(payload.get("username")));
            String name = trimToNull(asString(payload.get("name")));
            if (!StringUtils.hasText(username) || !StringUtils.hasText(name)) {
                throw new BizException(400, "username and name are required");
            }
            if (sysUserRepository.findByUsernameAndDeletedFalse(username).isPresent()) {
                throw new BizException(400, "username already exists");
            }
            user = new SysUser();
            user.setUsername(username);
            user.setName(name);
            user.setPassword(defaultIfBlank(trimToNull(asString(payload.get("password"))), "{noop}Ethics@123"));
            user.setDeleted(Boolean.FALSE);
        }

        user.setRole("ethics_committee");
        user.setEthicsSubRole(defaultIfBlank(
                normalizeEthicsSubRole(asString(payload.get("ethicsSubRole"))),
                "ethics_member"));
        if (payload.containsKey("department")) {
            user.setDepartment(asString(payload.get("department")));
        }
        if (payload.containsKey("phone")) {
            user.setPhone(asString(payload.get("phone")));
        }
        if (payload.containsKey("email")) {
            user.setEmail(asString(payload.get("email")));
        }
        if (payload.containsKey("remark")) {
            user.setRemark(asString(payload.get("remark")));
        }
        if (payload.containsKey("status")) {
            user.setStatus(parseStatus(payload.get("status")));
        }
        if (user.getStatus() == null) {
            user.setStatus(1);
        }

        SysUser saved = sysUserRepository.save(user);
        systemLogService.recordOper("ethics", "committee-add", "添加委员", 1,
                String.valueOf(payload), "{\"id\":" + saved.getId() + "}", ip);
        return toCommitteeMemberMap(saved);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteMember(Long userId, String ip) {
        assertEthicsReviewPermission("delete committee member");
        SysUser user = getUserOrThrow(userId);
        if (!"ethics_committee".equals(user.getRole())) {
            return;
        }
        user.setRole("researcher");
        user.setEthicsSubRole(null);
        sysUserRepository.save(user);
        systemLogService.recordOper("ethics", "committee-remove", "移除委员", 1,
                "{\"id\":" + userId + "}", "{}", ip);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> updateMember(Long userId, Map<String, Object> payload, String ip) {
        assertEthicsReviewPermission("update committee member");
        SysUser user = getUserOrThrow(userId);
        if (payload.containsKey("phone")) {
            user.setPhone(asString(payload.get("phone")));
        }
        if (payload.containsKey("email")) {
            user.setEmail(asString(payload.get("email")));
        }
        if (payload.containsKey("remark")) {
            user.setRemark(asString(payload.get("remark")));
        }
        if (payload.containsKey("department")) {
            user.setDepartment(asString(payload.get("department")));
        }
        if (payload.containsKey("status")) {
            user.setStatus(parseStatus(payload.get("status")));
        }
        SysUser saved = sysUserRepository.save(user);

        systemLogService.recordOper("ethics", "committee-update", "修改委员信息", 1,
                String.valueOf(payload), "{\"id\":" + userId + "}", ip);
        return toCommitteeMemberMap(saved);
    }

    @Override
    public byte[] exportMemberList() {
        assertEthicsReviewPermission("export committee members");
        List<SysUser> rows = sysUserRepository.findByRoleAndDeletedFalseOrderByIdDesc("ethics_committee");
        StringBuilder sb = new StringBuilder();
        sb.append("ID,姓名,用户名,职务,科室,电话,邮箱,状态\n");
        for (SysUser row : rows) {
            Map<String, Object> map = toCommitteeMemberMap(row);
            sb.append(safeCsv(String.valueOf(map.get("id")))).append(',')
                    .append(safeCsv(asString(map.get("name")))).append(',')
                    .append(safeCsv(asString(map.get("username")))).append(',')
                    .append(safeCsv(asString(map.get("roleText")))).append(',')
                    .append(safeCsv(asString(map.get("department")))).append(',')
                    .append(safeCsv(asString(map.get("phone")))).append(',')
                    .append(safeCsv(asString(map.get("email")))).append(',')
                    .append(safeCsv("active".equals(map.get("status")) ? "在任" : "停用"))
                    .append('\n');
        }
        return utf8WithBom(sb.toString());
    }

    @Override
    public Map<String, Object> getCommitteeStats() {
        assertEthicsReviewPermission("committee statistics");
        List<SysUser> rows = sysUserRepository.findByRoleAndDeletedFalseOrderByIdDesc("ethics_committee");
        long active = rows.stream().filter(item -> item.getStatus() != null && item.getStatus() == 1).count();
        long chairman = rows.stream().filter(item -> "chairman".equals(roleFromEthicsSubRole(item.getEthicsSubRole()))).count();
        long vice = rows.stream().filter(item -> "vice_chairman".equals(roleFromEthicsSubRole(item.getEthicsSubRole()))).count();
        long member = rows.stream().filter(item -> "member".equals(roleFromEthicsSubRole(item.getEthicsSubRole()))).count();
        long secretary = rows.stream().filter(item -> "secretary".equals(roleFromEthicsSubRole(item.getEthicsSubRole()))).count();

        Map<String, Object> map = new LinkedHashMap<>();
        map.put("total", rows.size());
        map.put("active", active);
        map.put("inactive", rows.size() - active);
        map.put("chairman", chairman);
        map.put("viceChairman", vice);
        map.put("member", member);
        map.put("secretary", secretary);
        return map;
    }

    @Override
    public Map<String, Object> listArchives(Map<String, String> queryParams) {
        assertEthicsReviewPermission("archive list");
        ensureArchiveRowsFromApplications();

        int page = parseInt(queryParams.get("page"), 1);
        int pageSize = parsePageSize(queryParams, 10);
        String keyword = trimToNull(queryParams.get("keyword"));
        String status = trimToNull(queryParams.get("status"));
        Integer year = parseInteger(queryParams.get("year"));

        Stream<EthArchive> stream = archiveRepository.findAllByOrderByIdDesc().stream()
                .filter(this::canReadArchive);
        if (StringUtils.hasText(status)) {
            stream = stream.filter(item -> status.equals(item.getStatus()));
        }
        if (year != null) {
            stream = stream.filter(item -> {
                LocalDate date = item.getArchiveDate();
                if (date == null && item.getCreatedAt() != null) {
                    date = item.getCreatedAt().toLocalDate();
                }
                return date != null && date.getYear() == year;
            });
        }
        if (StringUtils.hasText(keyword)) {
            String finalKeyword = keyword;
            stream = stream.filter(item -> {
                EthApplication app = applicationRepository.findById(item.getApplicationId()).orElse(null);
                return containsIgnoreCase(item.getArchiveNo(), finalKeyword)
                        || (app != null && (containsIgnoreCase(app.getProjectName(), finalKeyword)
                        || containsIgnoreCase(app.getApplicationNo(), finalKeyword)
                        || containsIgnoreCase(app.getLeader(), finalKeyword)
                        || containsIgnoreCase(app.getApplicant(), finalKeyword)));
            });
        }

        List<EthArchive> filtered = stream.toList();
        List<Map<String, Object>> rows = slice(filtered, page, pageSize).stream()
                .map(this::toArchiveMap)
                .toList();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("list", rows);
        result.put("total", filtered.size());
        result.put("page", page);
        result.put("pageSize", pageSize);
        return result;
    }

    @Override
    public Map<String, Object> getArchiveDetail(Long archiveId) {
        assertEthicsReviewPermission("archive detail");
        EthArchive archive = resolveArchiveByAnyId(archiveId);
        return toArchiveMap(archive);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void archiveProject(Long id, Map<String, Object> payload, String ip) {
        assertEthicsReviewPermission("archive project");
        EthArchive archive = resolveArchiveByAnyId(id);
        EthApplication app = getApplicationOrThrow(archive.getApplicationId());

        String archiveType = defaultIfBlank(trimToNull(asString(payload.get("archiveType"))), "normal");
        String remark = asString(payload.get("remark"));
        archive.setArchiveType(archiveType);
        archive.setArchiveDate(LocalDate.now());
        archive.setArchiveRemark(remark);
        archive.setStatus("archived");
        archive.setTimelineJson(buildArchiveTimelineJson(app, archive, "archive", "项目归档", remark, currentDisplayName()));
        archiveRepository.save(archive);

        app.setUpdatedBy(currentUsername());
        if ("approved".equals(normalizeApplicationStatus(app.getStatus()))) {
            app.setStatus("approved");
        }
        applicationRepository.save(app);

        systemLogService.recordOper("ethics", "archive-project", "归档伦理项目", 1,
                String.valueOf(payload), "{\"id\":" + archive.getId() + "}", ip);
    }

    @Override
    public byte[] downloadArchive(Long archiveId) {
        assertEthicsReviewPermission("download archive");
        EthArchive archive = resolveArchiveByAnyId(archiveId);
        Map<String, Object> detail = toArchiveMap(archive);

        Map<String, byte[]> entries = new LinkedHashMap<>();
        String summary = writeJson(detail);
        entries.put("archive_" + archive.getId() + "_summary.json", summary.getBytes(StandardCharsets.UTF_8));

        entries.put("archive_" + archive.getId() + "_timeline.json",
                defaultIfBlank(asString(archive.getTimelineJson()), "[]").getBytes(StandardCharsets.UTF_8));

        String documentsJson = defaultIfBlank(asString(archive.getDocumentsJson()), "[]");
        entries.put("archive_" + archive.getId() + "_documents.json", documentsJson.getBytes(StandardCharsets.UTF_8));
        return createZip(entries);
    }

    @Override
    public byte[] batchExportArchives(List<Long> ids) {
        assertEthicsReviewPermission("export archives");
        List<EthArchive> rows;
        if (ids == null || ids.isEmpty()) {
            rows = archiveRepository.findAllByOrderByIdDesc();
        } else {
            rows = archiveRepository.findAllById(ids);
            rows.sort(Comparator.comparing(EthArchive::getId).reversed());
        }
        rows = rows.stream().filter(this::canReadArchive).toList();

        StringBuilder csv = new StringBuilder();
        csv.append("ID,档案编号,申请编号,项目名称,负责人,科室,决议结果,批件编号,批件状态,档案状态,归档日期\n");
        for (EthArchive archive : rows) {
            Map<String, Object> map = toArchiveMap(archive);
            csv.append(safeCsv(asString(map.get("id")))).append(',')
                    .append(safeCsv(asString(map.get("archiveNo")))).append(',')
                    .append(safeCsv(asString(map.get("applicationNo")))).append(',')
                    .append(safeCsv(asString(map.get("projectName")))).append(',')
                    .append(safeCsv(asString(map.get("leader")))).append(',')
                    .append(safeCsv(asString(map.get("department")))).append(',')
                    .append(safeCsv(asString(map.get("decisionResult")))).append(',')
                    .append(safeCsv(asString(map.get("certNo")))).append(',')
                    .append(safeCsv(asString(map.get("certStatus")))).append(',')
                    .append(safeCsv(asString(map.get("status")))).append(',')
                    .append(safeCsv(asString(map.get("archiveDate"))))
                    .append('\n');
        }

        Map<String, byte[]> entries = new LinkedHashMap<>();
        entries.put("ethics_archives_export.csv", utf8WithBom(csv.toString()));
        return createZip(entries);
    }

    @Override
    public Map<String, Object> getArchiveStats() {
        assertEthicsReviewPermission("archive statistics");
        ensureArchiveRowsFromApplications();
        List<EthArchive> rows = archiveRepository.findAllByOrderByIdDesc().stream()
                .filter(this::canReadArchive)
                .toList();

        long ongoing = rows.stream().filter(item -> "ongoing".equals(item.getStatus())).count();
        long archived = rows.stream().filter(item -> "archived".equals(item.getStatus())).count();
        long completed = rows.stream().filter(item -> "completed".equals(item.getStatus())).count();

        long certValid = 0;
        long certExpiring = 0;
        long certExpired = 0;
        long certRevoked = 0;
        for (EthArchive row : rows) {
            Optional<EthCertificate> certOpt = certificateRepository.findByApplicationId(row.getApplicationId());
            if (certOpt.isEmpty()) {
                continue;
            }
            String status = certStatusForView(certOpt.get());
            switch (status) {
                case "valid" -> certValid++;
                case "expiring" -> certExpiring++;
                case "expired" -> certExpired++;
                case "revoked" -> certRevoked++;
                default -> {
                }
            }
        }

        Map<String, Object> map = new LinkedHashMap<>();
        map.put("total", rows.size());
        map.put("ongoing", ongoing);
        map.put("archived", archived);
        map.put("completed", completed);
        map.put("certValid", certValid);
        map.put("certExpiring", certExpiring);
        map.put("certExpired", certExpired);
        map.put("certRevoked", certRevoked);
        return map;
    }

    @Override
    public Map<String, Object> getEthicsStats(Map<String, String> queryParams) {
        assertEthicsReadPermission();
        List<EthApplication> rows = filteredApplicationsByDate(queryParams).toList();
        long pending = rows.stream().filter(item -> "pending".equals(normalizeApplicationStatus(item.getStatus()))
                || "draft".equals(normalizeApplicationStatus(item.getStatus()))).count();
        long prechecked = rows.stream().filter(item -> "prechecked".equals(normalizeApplicationStatus(item.getStatus()))).count();
        long reviewing = rows.stream().filter(item -> "reviewing".equals(normalizeApplicationStatus(item.getStatus()))).count();
        long waiting = rows.stream().filter(item -> "waiting".equals(normalizeApplicationStatus(item.getStatus()))).count();
        long approved = rows.stream().filter(item -> "approved".equals(normalizeApplicationStatus(item.getStatus()))).count();
        long rejected = rows.stream().filter(item -> "rejected".equals(normalizeApplicationStatus(item.getStatus()))).count();
        long revision = rows.stream().filter(item -> "revision".equals(normalizeApplicationStatus(item.getStatus()))).count();

        Map<String, Object> map = new LinkedHashMap<>();
        map.put("total", rows.size());
        map.put("pending", pending);
        map.put("prechecked", prechecked);
        map.put("reviewing", reviewing);
        map.put("waiting", waiting);
        map.put("approved", approved);
        map.put("rejected", rejected);
        map.put("revision", revision);
        map.put("approvalRate", rows.isEmpty() ? 0 : round2(approved * 100.0 / rows.size()));
        return map;
    }

    @Override
    public Map<String, Object> getReviewTrend(Map<String, String> queryParams) {
        assertEthicsReadPermission();
        int months = parseInt(queryParams.get("months"), 12);
        if (months <= 0 || months > 36) {
            months = 12;
        }
        YearMonth end = YearMonth.now();
        YearMonth start = end.minusMonths(months - 1L);

        List<String> labels = new ArrayList<>();
        List<Long> applications = new ArrayList<>();
        List<Long> approvals = new ArrayList<>();
        List<Double> rates = new ArrayList<>();

        List<EthApplication> all = applicationRepository.findAllByOrderByIdDesc();
        for (int i = 0; i < months; i++) {
            YearMonth current = start.plusMonths(i);
            labels.add(current.getYear() + "-" + String.format(Locale.ROOT, "%02d", current.getMonthValue()));

            long totalCount = all.stream()
                    .filter(item -> item.getApplyDate() != null && YearMonth.from(item.getApplyDate()).equals(current))
                    .count();
            long approvedCount = all.stream()
                    .filter(item -> item.getApplyDate() != null && YearMonth.from(item.getApplyDate()).equals(current))
                    .filter(item -> "approved".equals(normalizeApplicationStatus(item.getStatus())))
                    .count();
            applications.add(totalCount);
            approvals.add(approvedCount);
            rates.add(totalCount == 0 ? 0 : round2(approvedCount * 100.0 / totalCount));
        }

        Map<String, Object> map = new LinkedHashMap<>();
        map.put("months", labels);
        map.put("applications", applications);
        map.put("approvals", approvals);
        map.put("approvalRates", rates);
        return map;
    }

    @Override
    public List<Map<String, Object>> getReviewTypeDistribution() {
        assertEthicsReadPermission();
        Map<String, Long> counter = applicationRepository.findAllByOrderByIdDesc().stream()
                .collect(Collectors.groupingBy(item -> defaultIfBlank(normalizeReviewType(item.getReviewType()), "unknown"),
                        LinkedHashMap::new, Collectors.counting()));
        List<Map<String, Object>> list = new ArrayList<>();
        counter.forEach((key, value) -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("type", key);
            map.put("name", reviewTypeLabel(key));
            map.put("value", value);
            list.add(map);
        });
        return list;
    }

    @Override
    public List<Map<String, Object>> getReviewResultDistribution() {
        assertEthicsReadPermission();
        Map<String, Long> counter = decisionRepository.findAllByOrderByIdDesc().stream()
                .collect(Collectors.groupingBy(item -> defaultIfBlank(normalizeDecisionStatus(item.getStatus()), "pending"),
                        LinkedHashMap::new, Collectors.counting()));
        List<Map<String, Object>> list = new ArrayList<>();
        counter.forEach((key, value) -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("result", key);
            map.put("name", key);
            map.put("value", value);
            list.add(map);
        });
        return list;
    }

    @Override
    public List<Map<String, Object>> getDepartmentStats() {
        assertEthicsReadPermission();
        List<EthApplication> rows = applicationRepository.findAllByOrderByIdDesc();
        Map<String, List<EthApplication>> grouped = rows.stream()
                .collect(Collectors.groupingBy(item -> defaultIfBlank(trimToNull(item.getDepartment()), "未知科室"),
                        LinkedHashMap::new, Collectors.toList()));

        List<Map<String, Object>> list = new ArrayList<>();
        grouped.forEach((dept, items) -> {
            long approved = items.stream().filter(item -> "approved".equals(normalizeApplicationStatus(item.getStatus()))).count();
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("department", dept);
            map.put("total", items.size());
            map.put("approved", approved);
            map.put("approvalRate", items.isEmpty() ? 0 : round2(approved * 100.0 / items.size()));
            list.add(map);
        });
        list.sort((a, b) -> Long.compare(asLongValue(b.get("total")), asLongValue(a.get("total"))));
        return list;
    }

    private EthApplication getApplicationOrThrow(Long id) {
        assertEthicsReadPermission();
        if (id == null) {
            throw new BizException(400, "id is required");
        }
        EthApplication application = applicationRepository.findById(id)
                .orElseThrow(() -> new BizException(404, "Application not found"));
        if (!canReadApplication(application)) {
            throw new BizException(403, "No permission to access this ethics application");
        }
        return application;
    }

    private EthReviewTask getReviewTaskOrThrow(Long id) {
        if (id == null) {
            throw new BizException(400, "task id is required");
        }
        EthReviewTask task = reviewTaskRepository.findById(id)
                .orElseThrow(() -> new BizException(404, "Review task not found"));
        String role = currentRole();
        if ("ethics_committee".equals(role)) {
            Long userId = currentUserId();
            String username = currentUsername();
            String displayName = currentDisplayName();
            boolean matched = Objects.equals(task.getReviewerId(), userId)
                    || StringUtils.hasText(task.getReviewerName()) && (
                    task.getReviewerName().equals(displayName) || task.getReviewerName().equals(username));
            if (!matched) {
                throw new BizException(403, "No permission to access this review task");
            }
        }
        return task;
    }

    private SysUser getUserOrThrow(Long id) {
        if (id == null) {
            throw new BizException(400, "user id is required");
        }
        return sysUserRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new BizException(404, "User not found"));
    }

    private EthDecision resolveDecisionByAnyId(Long id) {
        if (id == null) {
            throw new BizException(400, "decision id is required");
        }
        Optional<EthDecision> decision = decisionRepository.findById(id);
        if (decision.isPresent()) {
            return decision.get();
        }
        if (applicationRepository.findById(id).isPresent()) {
            EthApplication app = getApplicationOrThrow(id);
            return decisionRepository.findByApplicationId(app.getId())
                    .orElseThrow(() -> new BizException(404, "Decision not found"));
        }
        Optional<EthArchive> archive = archiveRepository.findById(id);
        if (archive.isPresent()) {
            Long appId = archive.get().getApplicationId();
            return decisionRepository.findByApplicationId(appId)
                    .orElseThrow(() -> new BizException(404, "Decision not found"));
        }
        throw new BizException(404, "Decision not found");
    }

    private EthCertificate resolveCertificateByAnyId(Long id) {
        if (id == null) {
            throw new BizException(400, "certificate id is required");
        }
        Optional<EthCertificate> cert = certificateRepository.findById(id);
        if (cert.isPresent()) {
            return cert.get();
        }
        Optional<EthDecision> decision = decisionRepository.findById(id);
        if (decision.isPresent()) {
            return certificateRepository.findByDecisionId(decision.get().getId())
                    .orElseThrow(() -> new BizException(404, "Certificate not found"));
        }
        if (applicationRepository.findById(id).isPresent()) {
            return certificateRepository.findByApplicationId(id)
                    .orElseThrow(() -> new BizException(404, "Certificate not found"));
        }
        Optional<EthArchive> archive = archiveRepository.findById(id);
        if (archive.isPresent()) {
            return certificateRepository.findByApplicationId(archive.get().getApplicationId())
                    .orElseThrow(() -> new BizException(404, "Certificate not found"));
        }
        throw new BizException(404, "Certificate not found");
    }

    private EthArchive resolveArchiveByAnyId(Long id) {
        if (id == null) {
            throw new BizException(400, "archive id is required");
        }
        Optional<EthArchive> archive = archiveRepository.findById(id);
        if (archive.isPresent()) {
            return archive.get();
        }
        if (applicationRepository.findById(id).isPresent()) {
            EthApplication app = getApplicationOrThrow(id);
            return archiveRepository.findByApplicationId(app.getId())
                    .orElseGet(() -> ensureArchiveRecord(app));
        }
        throw new BizException(404, "Archive not found");
    }

    private void assertEthicsReadPermission() {
        String role = currentRole();
        if (!ETHICS_DATA_READ_ROLES.contains(role)) {
            throw new BizException(403, "Current role has no permission to access ethics module");
        }
    }

    private void assertApplicationSubmitPermission() {
        String role = currentRole();
        if (!ETHICS_SUBMIT_ROLES.contains(role)) {
            throw new BizException(403, "Current role has no permission to submit ethics applications");
        }
    }

    private void assertEthicsReviewPermission(String action) {
        String role = currentRole();
        if (!ETHICS_REVIEW_ROLES.contains(role)) {
            throw new BizException(403, "Current role has no permission to " + action);
        }
    }

    private void assertEthicsAssignReadPermission(String action) {
        String role = currentRole();
        if (!ETHICS_ASSIGN_READ_ROLES.contains(role)) {
            throw new BizException(403, "Current role has no permission to " + action);
        }
    }

    private void assertApplicationManagePermission(EthApplication application) {
        if (!canManageApplication(application)) {
            throw new BizException(403, "No permission to modify this ethics application");
        }
    }

    private void assertSecretaryPermission(String action) {
        String role = currentRole();
        if ("admin".equals(role) || "research_manager".equals(role)) {
            return;
        }
<<<<<<< HEAD
        if (!RoleConstants.ETHICS_SUB_SECRETARY_ACTIONS.contains(normalizeCommitteeRole(currentEthicsSubRole()))) {
=======
        if (!RoleConstants.ETHICS_SUB_SECRETARY_ACTIONS.contains(
                defaultIfBlank(currentEthicsSubRole(), ""))) {
>>>>>>> 208364dc9867f748e971b78d1ec9829cd2e8c7bf
            throw new BizException(403, "Only ethics committee secretary can " + action);
        }
    }

    private void assertReviewerPermission(String action) {
        String role = currentRole();
        if ("admin".equals(role) || "research_manager".equals(role)) {
            return;
        }
<<<<<<< HEAD
        if (!RoleConstants.ETHICS_SUB_REVIEWER_ACTIONS.contains(normalizeCommitteeRole(currentEthicsSubRole()))) {
=======
        if (!RoleConstants.ETHICS_SUB_REVIEWER_ACTIONS.contains(
                defaultIfBlank(currentEthicsSubRole(), ""))) {
>>>>>>> 208364dc9867f748e971b78d1ec9829cd2e8c7bf
            throw new BizException(403, "Only ethics committee reviewer (member) can " + action);
        }
    }

    private void assertDecisionMakerPermission(String action) {
        String role = currentRole();
        if ("admin".equals(role) || "research_manager".equals(role)) {
            return;
        }
<<<<<<< HEAD
        if (!RoleConstants.ETHICS_SUB_DECISION_MAKER_ACTIONS.contains(normalizeCommitteeRole(currentEthicsSubRole()))) {
=======
        if (!RoleConstants.ETHICS_SUB_DECISION_MAKER_ACTIONS.contains(
                defaultIfBlank(currentEthicsSubRole(), ""))) {
>>>>>>> 208364dc9867f748e971b78d1ec9829cd2e8c7bf
            throw new BizException(403, "Only ethics committee chairman / vice-chairman can " + action);
        }
    }

    private boolean canReadApplication(EthApplication application) {
        if (application == null) {
            return false;
        }
        String role = currentRole();
        if (application.getProjectId() != null) {
            ProjProject project = projectRepository.findById(application.getProjectId()).orElse(null);
            if (project != null && !isProjectManagerReviewApproved(project) && !"admin".equals(role)) {
                return false;
            }
        }
        if (isEthicsCommitteeRole(role)) {
            // Ethics workflows are committee-wide. Restricting by source department
            // blocks committee members from processing project-bound applications.
            return true;
        }
        boolean owner = isApplicationOwner(application);
        String department = resolveApplicationDepartment(application);
        boolean baseAllowed;
        if ("admin".equals(role) || "research_manager".equals(role)) {
            baseAllowed = true;
        } else if ("researcher".equals(role)) {
            baseAllowed = owner;
        } else {
            baseAllowed = false;
        }
        return baseAllowed && roleDataScopeService.canAccessDepartment(department, owner);
    }

    private boolean canManageApplication(EthApplication application) {
        if (application == null) {
            return false;
        }
        String role = currentRole();
        if (application.getProjectId() != null) {
            ProjProject project = projectRepository.findById(application.getProjectId()).orElse(null);
            if (project != null && !isProjectManagerReviewApproved(project) && !"admin".equals(role)) {
                return false;
            }
        }
        boolean owner = isApplicationOwner(application);
        String department = resolveApplicationDepartment(application);
        boolean baseAllowed = false;
        if ("researcher".equals(role)) {
            if (!owner) {
                return false;
            }
            String status = normalizeApplicationStatus(application.getStatus());
            baseAllowed = "draft".equals(status) || "waiting".equals(status) || "revision".equals(status) || "pending".equals(status);
        }
        return baseAllowed && roleDataScopeService.canAccessDepartment(department, owner);
    }

    private boolean canUpdateApplicationStatus(String status) {
        String normalized = normalizeApplicationStatus(status);
        String role = currentRole();
        return "researcher".equals(role)
                && ("draft".equals(normalized)
                || "pending".equals(normalized)
                || "waiting".equals(normalized)
                || "revision".equals(normalized));
    }

    private boolean isApplicationOwner(EthApplication application) {
        String username = currentUsername();
        String displayName = currentDisplayName();
        if (StringUtils.hasText(application.getCreatedBy()) && application.getCreatedBy().equals(username)) {
            return true;
        }
        if (StringUtils.hasText(application.getApplicant())
                && (application.getApplicant().equals(displayName) || application.getApplicant().equals(username))) {
            return true;
        }
        if (StringUtils.hasText(application.getLeader())
                && (application.getLeader().equals(displayName) || application.getLeader().equals(username))) {
            return true;
        }
        if (application.getProjectId() != null) {
            Optional<ProjProject> project = projectRepository.findById(application.getProjectId());
            if (project.isPresent()) {
                ProjProject item = project.get();
                if (StringUtils.hasText(item.getCreatedBy()) && item.getCreatedBy().equals(username)) {
                    return true;
                }
                if (StringUtils.hasText(item.getLeader())
                        && (item.getLeader().equals(displayName) || item.getLeader().equals(username))) {
                    return true;
                }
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

    private String currentEthicsSubRole() {
        return currentUser().map(SysUser::getEthicsSubRole).orElse(null);
    }

<<<<<<< HEAD
    private String normalizeCommitteeRole(String value) {
        String role = trimToNull(value);
        if (!StringUtils.hasText(role)) {
            return null;
        }
        role = role.toLowerCase(Locale.ROOT);
        if (role.startsWith("ethics_")) {
            role = role.substring("ethics_".length());
        }
        if ("chairman".equals(role) || "vice_chairman".equals(role) || "member".equals(role) || "secretary".equals(role)) {
            return role;
        }
        return null;
    }

=======
>>>>>>> 208364dc9867f748e971b78d1ec9829cd2e8c7bf
    private Optional<SysUser> currentUser() {
        String username = currentUsername();
        if (!StringUtils.hasText(username) || "system".equals(username)) {
            return Optional.empty();
        }
        return sysUserRepository.findByUsernameAndDeletedFalse(username);
    }

    private boolean canViewCrossModuleSummary() {
        return !"ethics_committee".equals(currentRole());
    }

    private boolean canReadLinkedProject(ProjProject project) {
        if (project == null) {
            return false;
        }
        String role = currentRole();
        if (!isProjectManagerReviewApproved(project) && !"admin".equals(role)) {
            return false;
        }
        if (isEthicsCommitteeRole(role)) {
            // Committee members need to inspect linked projects regardless of the
            // owning business department when reviewing ethics applications.
            return true;
        }
        boolean owner = false;
        boolean baseAllowed;
        if ("admin".equals(role) || "research_manager".equals(role)) {
            baseAllowed = true;
        } else if ("researcher".equals(role)) {
            String username = currentUsername();
            String displayName = currentDisplayName();
            if (StringUtils.hasText(project.getCreatedBy()) && project.getCreatedBy().equals(username)) {
                owner = true;
            } else if (StringUtils.hasText(project.getLeader())
                    && (project.getLeader().equals(displayName) || project.getLeader().equals(username))) {
                owner = true;
            }
            baseAllowed = owner;
        } else {
            baseAllowed = false;
        }
        return baseAllowed && roleDataScopeService.canAccessDepartment(project.getDepartment(), owner);
    }

    private String resolveApplicationDepartment(EthApplication application) {
        if (application == null) {
            return null;
        }
        String department = trimToNull(application.getDepartment());
        if (StringUtils.hasText(department)) {
            return department;
        }
        if (application.getProjectId() == null) {
            return null;
        }
        return projectRepository.findById(application.getProjectId())
                .map(ProjProject::getDepartment)
                .map(this::trimToNull)
                .orElse(null);
    }

    private boolean canReadDecision(EthDecision decision) {
        if (decision == null || decision.getApplicationId() == null) {
            return false;
        }
        EthApplication app = applicationRepository.findById(decision.getApplicationId()).orElse(null);
        return app != null && canReadApplication(app);
    }

    private boolean canDisplayDecision(EthDecision decision) {
        if (decision == null || decision.getApplicationId() == null) {
            return false;
        }
        EthApplication application = applicationRepository.findById(decision.getApplicationId()).orElse(null);
        if (application == null || !Boolean.TRUE.equals(application.getNeedDecision())) {
            return false;
        }
        String decisionStatus = normalizeDecisionStatus(decision.getStatus());
        if (!"pending".equals(decisionStatus)) {
            return true;
        }
        return "waiting".equals(normalizeApplicationStatus(application.getStatus()));
    }

    private void assertDecisionReady(EthApplication application) {
        if (application == null || application.getId() == null) {
            throw new BizException(400, "application is required");
        }
        if (!Boolean.TRUE.equals(application.getNeedDecision())) {
            throw new BizException(400, "Current application does not require a decision");
        }
        List<EthReviewTask> tasks = reviewTaskRepository.findByApplicationIdOrderByIdDesc(application.getId());
        boolean allSubmitted = !tasks.isEmpty()
                && tasks.stream().allMatch(item -> TASK_SUBMITTED_SET.contains(defaultIfBlank(item.getStatus(), "")));
        if (!allSubmitted || !"waiting".equals(normalizeApplicationStatus(application.getStatus()))) {
            throw new BizException(400, "Decision can only be made after assigned review tasks are all submitted");
        }
    }

    private boolean canReadCertificate(EthCertificate certificate) {
        if (certificate == null || certificate.getApplicationId() == null) {
            return false;
        }
        EthApplication app = applicationRepository.findById(certificate.getApplicationId()).orElse(null);
        return app != null && canReadApplication(app);
    }

    private boolean canReadArchive(EthArchive archive) {
        if (archive == null || archive.getApplicationId() == null) {
            return false;
        }
        EthApplication app = applicationRepository.findById(archive.getApplicationId()).orElse(null);
        return app != null && canReadApplication(app);
    }

    private boolean isEthicsCommitteeRole(String role) {
        return "ethics_committee".equals(role);
    }

    private void syncProjectEthicsFeedback(EthApplication application, EthDecision decision,
                                           EthCertificate certificate, String ip) {
        if (application == null || application.getProjectId() == null) {
            return;
        }
        ProjProject project = projectRepository.findById(application.getProjectId()).orElse(null);
        if (project == null) {
            return;
        }

        EthDecision targetDecision = decision != null
                ? decision
                : decisionRepository.findByApplicationId(application.getId()).orElse(null);
        EthCertificate targetCertificate = certificate != null
                ? certificate
                : certificateRepository.findByApplicationId(application.getId()).orElse(null);

        String gateStatus = resolveProjectGateStatusByEthics(application, targetCertificate);
        String gateReason = resolveProjectGateReasonByEthics(application, targetCertificate, gateStatus);
        LocalDateTime passedAt = resolveProjectGatePassedAt(application, targetCertificate, gateStatus, project.getEthicsPassedAt());

        project.setNeedsEthics(Boolean.TRUE);
        project.setEthicsGateStatus(gateStatus);
        project.setEthicsGateReason(gateReason);
        project.setEthicsPassedAt(passedAt);
        String statusBefore = defaultIfBlank(trimToNull(project.getStatus()), "draft");
        boolean reviewGatePassed = isProjectManagerReviewApproved(project);
        boolean fundGatePassed = isProjectFundGatePassed(project);
        if ("passed".equals(gateStatus)) {
            if (reviewGatePassed
                    && ("pending".equals(statusBefore) || "ethics_pending".equals(statusBefore) || "suspended".equals(statusBefore))) {
                project.setStatus(fundGatePassed ? "processing" : "pending");
            }
        } else if ("blocked".equals(gateStatus)) {
            if ("processing".equals(statusBefore) || "midterm".equals(statusBefore)
                    || "finishing".equals(statusBefore) || "ethics_pending".equals(statusBefore) || "pending".equals(statusBefore)) {
                project.setStatus("suspended");
            }
        } else if ("pending".equals(gateStatus)) {
            if ("processing".equals(statusBefore) || "midterm".equals(statusBefore)
                    || "finishing".equals(statusBefore) || "suspended".equals(statusBefore)) {
                project.setStatus("ethics_pending");
            } else if (reviewGatePassed && "pending".equals(statusBefore)) {
                project.setStatus("ethics_pending");
            }
        }

        project.setUpdatedBy(currentUsername());
        projectRepository.save(project);

        Map<String, Object> feedback = new LinkedHashMap<>();
        feedback.put("projectId", project.getId());
        feedback.put("projectName", project.getName());
        feedback.put("applicationId", application.getId());
        feedback.put("applicationNo", application.getApplicationNo());
        feedback.put("ethicsStatus", normalizeApplicationStatus(application.getStatus()));
        feedback.put("decisionStatus", targetDecision == null ? null : normalizeDecisionStatus(targetDecision.getStatus()));
        feedback.put("conditions", targetDecision == null ? null : targetDecision.getConditions());
        feedback.put("decisionTime", targetDecision == null ? null : formatDateTime(targetDecision.getDecisionTime()));
        feedback.put("certificateNo", targetCertificate == null ? null : targetCertificate.getCertificateNo());
        feedback.put("certificateStatus", targetCertificate == null ? null : certStatusForView(targetCertificate));
        feedback.put("projectStatus", defaultIfBlank(trimToNull(project.getStatus()), "draft"));
        feedback.put("ethicsGateStatus", gateStatus);
        feedback.put("ethicsGateReason", gateReason);
        feedback.put("ethicsPassedAt", formatDateTime(passedAt));

        String result = writeJson(feedback);
        systemLogService.recordOper("project", "ethics-feedback", "同步伦理决定反馈至项目模块",
                1, "{\"projectId\":" + project.getId() + "}", result, ip);
        systemLogService.recordOper("notice", "research-manager-notify",
                "通知科研管理员伦理决定结果", 1,
                "{\"projectId\":" + project.getId() + "}", result, ip);
    }

    private ProjProjectReview findLatestProjectReview(ProjProject project, String stage) {
        if (project == null || project.getId() == null) {
            return null;
        }
        List<ProjProjectReview> reviews = projectReviewRepository.findByProjectIdOrderByCreatedAtAsc(project.getId());
        for (int index = reviews.size() - 1; index >= 0; index--) {
            ProjProjectReview review = reviews.get(index);
            if (stage.equals(defaultIfBlank(trimToNull(review.getReviewStage()), ""))) {
                return review;
            }
        }
        return null;
    }

    private boolean isProjectManagerReviewApproved(ProjProject project) {
        ProjProjectReview review = findLatestProjectReview(project, "pending");
        return review != null
                && "approved".equals(defaultIfBlank(review.getResult(), "").toLowerCase(Locale.ROOT));
    }

    private boolean isProjectReviewApproved(ProjProject project) {
        return isProjectManagerReviewApproved(project);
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

    private String resolveProjectGateStatusByEthics(EthApplication application, EthCertificate certificate) {
        String appStatus = normalizeApplicationStatus(application == null ? null : application.getStatus());
        String certStatus = certStatusForView(certificate);
        if ("approved".equals(appStatus)
                && ("none".equals(certStatus) || "valid".equals(certStatus) || "expiring".equals(certStatus))) {
            return "passed";
        }
        if ("rejected".equals(appStatus)) {
            return "blocked";
        }
        if ("approved".equals(appStatus) && ("revoked".equals(certStatus) || "expired".equals(certStatus))) {
            return "blocked";
        }
        return "pending";
    }

    private String resolveProjectGateReasonByEthics(EthApplication application, EthCertificate certificate, String gateStatus) {
        if ("passed".equals(gateStatus)) {
            return null;
        }
        String appStatus = normalizeApplicationStatus(application == null ? null : application.getStatus());
        String certStatus = certStatusForView(certificate);
        if ("blocked".equals(gateStatus)) {
            if ("rejected".equals(appStatus)) {
                return "ETHICS_REJECTED";
            }
            if ("revoked".equals(certStatus)) {
                return "CERT_REVOKED";
            }
            if ("expired".equals(certStatus)) {
                return "CERT_EXPIRED";
            }
            return "ETHICS_NOT_APPROVED";
        }
        if ("draft".equals(appStatus)) {
            return "ETHICS_NOT_SUBMITTED";
        }
        return "ETHICS_NOT_APPROVED";
    }

    private LocalDateTime resolveProjectGatePassedAt(EthApplication application, EthCertificate certificate,
                                                     String gateStatus, LocalDateTime fallback) {
        if (!"passed".equals(gateStatus)) {
            return null;
        }
        if (certificate != null && certificate.getApprovalDate() != null) {
            return certificate.getApprovalDate().atStartOfDay();
        }
        if (application != null && application.getApprovedDate() != null) {
            return application.getApprovedDate().atStartOfDay();
        }
        return fallback;
    }

    private Integer parseStatus(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number number) {
            return number.intValue() == 0 ? 0 : 1;
        }
        String text = trimToNull(String.valueOf(value));
        if (!StringUtils.hasText(text)) {
            return null;
        }
        text = text.toLowerCase(Locale.ROOT);
        if ("active".equals(text) || "enable".equals(text) || "enabled".equals(text) || "1".equals(text) || "true".equals(text)) {
            return 1;
        }
        if ("inactive".equals(text) || "disabled".equals(text) || "disable".equals(text) || "0".equals(text) || "false".equals(text)) {
            return 0;
        }
        return parseInt(text, 1) == 0 ? 0 : 1;
    }

    private String normalizeEthicsSubRole(String value) {
        String role = normalizeCommitteeRole(value);
        if (!StringUtils.hasText(role)) {
            return null;
        }
        return "ethics_" + role;
    }

    private String roleFromEthicsSubRole(String ethicsSubRole) {
        String role = trimToNull(ethicsSubRole);
        if (!StringUtils.hasText(role)) {
            return "member";
        }
        role = role.toLowerCase(Locale.ROOT);
        if (role.startsWith("ethics_")) {
            role = role.substring("ethics_".length());
        }
        return switch (role) {
            case "chairman", "vice_chairman", "secretary", "member" -> role;
            default -> "member";
        };
    }

    private String roleTitle(String role) {
        return switch (defaultIfBlank(role, "")) {
            case "chairman" -> "主任委员";
            case "vice_chairman" -> "副主任委员";
            case "secretary" -> "秘书";
            case "primary" -> "主审委员";
            case "secondary" -> "参审委员";
            case "expedited" -> "快速审查委员";
            default -> "委员";
        };
    }

    private String inferReviewerRole(int index, String reviewMethod) {
        if ("expedited".equals(reviewMethod)) {
            return "expedited";
        }
        return index == 0 ? "primary" : "secondary";
    }

    private List<String> buildDefaultRoleTypes(int size, String reviewMethod) {
        List<String> roleTypes = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            roleTypes.add(inferReviewerRole(i, reviewMethod));
        }
        return roleTypes;
    }

    private String normalizeReviewType(String reviewType) {
        String value = trimToNull(reviewType);
        if (!StringUtils.hasText(value)) {
            return "";
        }
        value = value.toLowerCase(Locale.ROOT);
        return switch (value) {
            case "init", "first", "new" -> "initial";
            case "track", "tracking", "followup", "follow-up", "annual_review" -> "annual";
            case "change", "modify", "modification", "amend", "amendment_review", "revision_review" -> "amendment";
            default -> value;
        };
    }

    private String reviewTypeLabel(String reviewType) {
        return switch (defaultIfBlank(normalizeReviewType(reviewType), "")) {
            case "initial" -> "初始审查";
            case "annual" -> "年度跟踪审查";
            case "amendment" -> "修正案审查";
            case "unknown" -> "未知类型";
            default -> StringUtils.hasText(reviewType) ? reviewType : "-";
        };
    }

    private String normalizeReviewMethod(String reviewMethod) {
        String value = trimToNull(reviewMethod);
        if (!StringUtils.hasText(value)) {
            return "meeting";
        }
        value = value.toLowerCase(Locale.ROOT);
        return switch (value) {
            case "expedited", "quick", "fast", "rapid" -> "expedited";
            default -> "meeting";
        };
    }

    private String normalizeRiskLevel(String riskLevel) {
        String value = trimToNull(riskLevel);
        if (!StringUtils.hasText(value)) {
            return "";
        }
        value = value.toLowerCase(Locale.ROOT);
        return switch (value) {
            case "low", "low_risk", "low-risk", "minimal", "minimal_risk", "minimal-risk", "低风险", "低" -> "low";
            case "medium", "mid", "middle", "moderate", "中风险", "中等风险", "中等", "中" -> "medium";
            case "high", "high_risk", "high-risk", "高风险", "高" -> "high";
            default -> value;
        };
    }

    private String defaultReviewMethod(EthApplication application) {
        if (application == null) {
            return "meeting";
        }
        String reviewMethod = trimToNull(application.getReviewMethod());
        if (StringUtils.hasText(reviewMethod)) {
            return normalizeReviewMethod(reviewMethod);
        }
        return "low".equals(normalizeRiskLevel(application.getRiskLevel())) ? "expedited" : "meeting";
    }

    private String reviewMethodLabel(String reviewMethod) {
        String value = trimToNull(reviewMethod);
        if (!StringUtils.hasText(value)) {
            return "待选择";
        }
        return "expedited".equals(value) ? "快速审查" : "会议审查";
    }

    private String applicationStatusLabel(String status) {
        return switch (defaultIfBlank(normalizeApplicationStatus(status), "")) {
            case "draft" -> "草稿";
            case "pending" -> "待审核";
            case "prechecked" -> "预审通过";
            case "reviewing" -> "评审中";
            case "waiting" -> "待决议";
            case "approved" -> "已通过";
            case "rejected" -> "未通过";
            case "revision" -> "需修改";
            default -> StringUtils.hasText(status) ? status : "-";
        };
    }

    private String assignStatusLabel(String status) {
        return switch (defaultIfBlank(trimToNull(status), "pending")) {
            case "pending" -> "待分配";
            case "assigned" -> "已分配";
            case "completed" -> "已完成";
            default -> StringUtils.hasText(status) ? status : "-";
        };
    }

    private String taskStatusLabel(String status) {
        return switch (defaultIfBlank(trimToNull(status), "pending")) {
            case "pending" -> "待审查";
            case "completed" -> "已完成";
            default -> StringUtils.hasText(status) ? status : "-";
        };
    }

    private String normalizeApplicationStatus(String status) {
        String value = trimToNull(status);
        if (!StringUtils.hasText(value)) {
            return "";
        }
        value = value.toLowerCase(Locale.ROOT);
        if ("precheck".equals(value)) {
            value = "prechecked";
        }
        if ("assigned".equals(value)) {
            value = "reviewing";
        }
        if ("pass".equals(value) || "passed".equals(value)) {
            value = "approved";
        }
        if ("submit".equals(value) || "submitted".equals(value)) {
            value = "pending";
        }
        if (APP_STATUS_SET.contains(value)) {
            return value;
        }
        return value;
    }

    private String normalizeDecisionStatus(String status) {
        String value = trimToNull(status);
        if (!StringUtils.hasText(value)) {
            return "";
        }
        value = value.toLowerCase(Locale.ROOT);
        if ("approve".equals(value) || "approved_pass".equals(value)) {
            value = "approved";
        }
        if ("conditional_approve".equals(value)) {
            value = "conditional";
        }
        if ("resubmission".equals(value) || "resubmit_required".equals(value)) {
            value = "resubmit";
        }
        if ("reject".equals(value)) {
            value = "rejected";
        }
        if (DECISION_STATUS_SET.contains(value)) {
            return value;
        }
        return value;
    }

    private String normalizeSuggestion(String suggestion) {
        String value = trimToNull(suggestion);
        if (!StringUtils.hasText(value)) {
            return "";
        }
        value = value.toLowerCase(Locale.ROOT);
        return switch (value) {
            case "approved" -> "approve";
            case "rejected" -> "reject";
            default -> value;
        };
    }

    private String certStatusForView(EthCertificate certificate) {
        if (certificate == null) {
            return "none";
        }
        if ("revoked".equalsIgnoreCase(certificate.getStatus())) {
            return "revoked";
        }
        LocalDate validUntil = certificate.getValidUntil();
        if (validUntil != null) {
            if (validUntil.isBefore(LocalDate.now())) {
                return "expired";
            }
            if (!validUntil.isAfter(LocalDate.now().plusDays(30))) {
                return "expiring";
            }
        }
        return defaultIfBlank(trimToNull(certificate.getStatus()), "valid");
    }

    private String currentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getPrincipal() == null) {
            return "system";
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof JwtUserPrincipal jwt) {
            return defaultIfBlank(jwt.username(), "system");
        }
        return defaultIfBlank(authentication.getName(), "system");
    }

    private String currentRole() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getPrincipal() == null) {
            return "system";
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof JwtUserPrincipal jwt) {
            return defaultIfBlank(jwt.role(), "system");
        }
        return "system";
    }

    private Long currentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getPrincipal() == null) {
            return null;
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof JwtUserPrincipal jwt) {
            return jwt.userId();
        }
        return null;
    }

    private String currentDisplayName() {
        Long userId = currentUserId();
        if (userId != null) {
            Optional<SysUser> user = sysUserRepository.findByIdAndDeletedFalse(userId);
            if (user.isPresent() && StringUtils.hasText(user.get().getName())) {
                return user.get().getName();
            }
        }
        return currentUsername();
    }

    private int parseInt(String value, int defaultValue) {
        try {
            return Integer.parseInt(value);
        } catch (Exception ignored) {
            return defaultValue;
        }
    }

    private Integer parseInteger(String value) {
        try {
            return Integer.parseInt(value);
        } catch (Exception ignored) {
            return null;
        }
    }

    private int parsePageSize(Map<String, String> queryParams, int defaultValue) {
        int pageSize = parseInt(defaultIfBlank(queryParams.get("pageSize"), queryParams.get("size")), defaultValue);
        return Math.max(1, Math.min(pageSize, 200));
    }

    private Long asLong(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number number) {
            return number.longValue();
        }
        try {
            return Long.parseLong(String.valueOf(value).trim());
        } catch (Exception ignored) {
            return null;
        }
    }

    private long asLongValue(Object value) {
        Long result = asLong(value);
        return result == null ? 0L : result;
    }

    private String asString(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    private String trimToNull(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        String text = value.trim();
        return text.isEmpty() ? null : text;
    }

    private String defaultIfBlank(String value, String defaultValue) {
        return StringUtils.hasText(value) ? value : defaultValue;
    }

    private byte[] buildCertificatePdfBytes(EthCertificate certificate) {
        Map<String, Object> detail = toCertificateMap(certificate);
        String html = buildCertificatePdfHtml(detail);
        Path tempDir = null;
        try {
            tempDir = Files.createTempDirectory("ethics-certificate-");
            Path profileDir = tempDir.resolve("edge-profile");
            Files.createDirectories(profileDir);

            Path htmlFile = tempDir.resolve("certificate.html");
            Path pdfFile = tempDir.resolve("certificate.pdf");
            Files.writeString(htmlFile, html, StandardCharsets.UTF_8);

            String browserExecutable = resolveBrowserExecutable();
            ProcessBuilder builder = new ProcessBuilder(
                    browserExecutable,
                    "--headless",
                    "--disable-gpu",
                    "--disable-extensions",
                    "--no-first-run",
                    "--no-sandbox",
                    "--user-data-dir=" + profileDir.toAbsolutePath(),
                    "--print-to-pdf=" + pdfFile.toAbsolutePath(),
                    "--print-to-pdf-no-header",
                    htmlFile.toUri().toString()
            );
            builder.redirectErrorStream(true);

            Process process = builder.start();
            String output;
            try (InputStream inputStream = process.getInputStream()) {
                output = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
            }
            boolean finished = process.waitFor(120, TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                throw new BizException(500, "生成批件PDF超时");
            }
            if (process.exitValue() != 0) {
                String message = defaultIfBlank(trimToNull(output), "browser exit " + process.exitValue());
                throw new BizException(500, "生成批件PDF失败: " + message);
            }

            byte[] pdf = Files.readAllBytes(pdfFile);
            if (pdf.length == 0) {
                throw new BizException(500, "生成批件PDF失败");
            }
            return pdf;
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new BizException(500, "生成批件PDF被中断");
        } catch (IOException ex) {
            throw new BizException(500, "生成批件PDF失败: " + ex.getMessage());
        } finally {
            cleanupTempDirectory(tempDir);
        }
    }

    private String buildCertificatePdfHtml(Map<String, Object> detail) {
        String certificateNo = defaultIfBlank(asString(detail.get("certificateNo")), "-");
        String projectName = defaultIfBlank(asString(detail.get("projectName")), "-");
        String applicationNo = defaultIfBlank(asString(detail.get("applicationNo")), "-");
        String researchType = defaultIfBlank(asString(detail.get("researchType")), "-");
        String leader = defaultIfBlank(asString(detail.get("leader")), defaultIfBlank(asString(detail.get("applicant")), "-"));
        String department = defaultIfBlank(asString(detail.get("department")), "-");
        String approvalDate = defaultIfBlank(asString(detail.get("approvalDate")), "-");
        String validUntil = defaultIfBlank(asString(detail.get("validUntil")), "-");
        String chairman = defaultIfBlank(asString(detail.get("chairman")), "王建国");
        String decisionComment = defaultIfBlank(asString(detail.get("decisionComment")),
                "经伦理委员会审查，该研究符合伦理要求，同意开展。");

        StringBuilder html = new StringBuilder();
        html.append("<!doctype html><html lang=\"zh-CN\"><head><meta charset=\"utf-8\">");
        html.append("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">");
        html.append("<style>");
        html.append("@page{size:A4;margin:12mm;}*{box-sizing:border-box;}body{margin:0;");
        html.append("font-family:'Microsoft YaHei','PingFang SC','Noto Sans CJK SC',sans-serif;");
        html.append("color:#303133;background:#f6f8fb;-webkit-print-color-adjust:exact;print-color-adjust:exact;}");
        html.append(".page{width:100%;min-height:100%;}.certificate-preview{padding:20px;border:2px solid #1a3a5f;");
        html.append("border-radius:8px;background:#fafafa;}.cert-header{text-align:center;margin-bottom:24px;");
        html.append("padding-bottom:16px;border-bottom:2px solid #1a3a5f;}.cert-header h2{font-size:24px;color:#1a3a5f;");
        html.append("margin:0 0 8px 0;}.cert-no{font-size:14px;color:#606266;margin:0;}.cert-meta{width:100%;border-collapse:collapse;");
        html.append("margin-top:8px;background:#fff;border:1px solid #ebeef5;}.cert-meta th,.cert-meta td{border:1px solid #ebeef5;");
        html.append("padding:10px 12px;font-size:14px;vertical-align:top;}.cert-meta th{width:18%;background:#f7f9fc;color:#1a3a5f;");
        html.append("text-align:left;}.cert-meta td{color:#303133;}.cert-decision{margin:20px 0;padding:16px;background:#fff;");
        html.append("border-radius:8px;border:1px solid #ebeef5;}.cert-decision h4{font-size:14px;font-weight:600;color:#1a3a5f;");
        html.append("margin:0 0 12px 0;}.cert-decision p{font-size:14px;color:#303133;line-height:1.8;margin:0;white-space:pre-wrap;}");
        html.append(".cert-footer{display:flex;justify-content:space-between;gap:24px;margin-top:30px;padding-top:20px;border-top:1px dashed #dcdfe6;}");
        html.append(".cert-seal,.cert-sign{text-align:center;flex:1;}.cert-seal p,.cert-sign p{font-size:14px;color:#303133;margin:0 0 8px 0;}");
        html.append(".seal-placeholder{width:100px;height:100px;border:2px dashed #c0c4cc;border-radius:50%;display:flex;align-items:center;");
        html.append("justify-content:center;color:#909399;font-size:12px;margin:0 auto;}.cert-notes{margin-top:24px;padding:16px;background:#fff9e6;");
        html.append("border-radius:8px;border:1px solid #faecd8;}.cert-notes h4{font-size:14px;font-weight:600;color:#e6a23c;margin:0 0 12px 0;}");
        html.append(".cert-notes ol{margin:0;padding-left:20px;}.cert-notes li{font-size:13px;color:#606266;line-height:1.8;}");
        html.append("</style></head><body><div class=\"page\"><div class=\"certificate-preview\">");
        html.append("<div class=\"cert-header\"><h2>伦理审查批件</h2><p class=\"cert-no\">批件编号：")
                .append(escapeHtml(certificateNo))
                .append("</p></div>");
        html.append("<table class=\"cert-meta\"><tr><th>项目名称</th><td colspan=\"3\">")
                .append(escapeHtml(projectName))
                .append("</td></tr><tr><th>申请编号</th><td>")
                .append(escapeHtml(applicationNo))
                .append("</td><th>研究类型</th><td>")
                .append(escapeHtml(researchType))
                .append("</td></tr><tr><th>项目负责人</th><td>")
                .append(escapeHtml(leader))
                .append("</td><th>所属科室</th><td>")
                .append(escapeHtml(department))
                .append("</td></tr><tr><th>审查日期</th><td>")
                .append(escapeHtml(approvalDate))
                .append("</td><th>有效期至</th><td>")
                .append(escapeHtml(validUntil))
                .append("</td></tr></table>");
        html.append("<div class=\"cert-decision\"><h4>审查决议</h4><p>")
                .append(escapeHtmlWithBreaks(decisionComment))
                .append("</p></div>");
        html.append("<div class=\"cert-footer\"><div class=\"cert-seal\"><p>伦理委员会（盖章）</p>");
        html.append("<div class=\"seal-placeholder\">电子印章</div></div><div class=\"cert-sign\"><p>主任委员签字：")
                .append(escapeHtml(chairman))
                .append("</p><p>日期：")
                .append(escapeHtml(approvalDate))
                .append("</p></div></div>");
        html.append("<div class=\"cert-notes\"><h4>注意事项</h4><ol>");
        html.append("<li>本批件仅对上述研究项目有效</li>");
        html.append("<li>研究过程中如有重大变更，须重新申请伦理审查</li>");
        html.append("<li>批件有效期届满前30天，如需继续研究，应申请延期审查</li>");
        html.append("<li>研究结束后应及时提交结题报告</li>");
        html.append("</ol></div></div></div></body></html>");
        return html.toString();
    }

    private String resolveBrowserExecutable() {
        String configured = trimToNull(System.getenv("EDGE_EXECUTABLE"));
        if (StringUtils.hasText(configured)) {
            return configured;
        }

        List<String> candidates = List.of(
                "C:\\Program Files (x86)\\Microsoft\\Edge\\Application\\msedge.exe",
                "C:\\Program Files\\Microsoft\\Edge\\Application\\msedge.exe"
        );
        for (String candidate : candidates) {
            if (Files.exists(Paths.get(candidate))) {
                return candidate;
            }
        }
        throw new BizException(500, "未找到可用的 Edge 浏览器，无法生成批件PDF");
    }

    private String escapeHtml(String value) {
        if (!StringUtils.hasText(value)) {
            return "";
        }
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private String escapeHtmlWithBreaks(String value) {
        return escapeHtml(value).replace("\r\n", "<br/>").replace("\n", "<br/>").replace("\r", "<br/>");
    }

    private void cleanupTempDirectory(Path tempDir) {
        if (tempDir == null) {
            return;
        }
        try (Stream<Path> paths = Files.walk(tempDir)) {
            paths.sorted(Comparator.reverseOrder()).forEach(path -> {
                try {
                    Files.deleteIfExists(path);
                } catch (IOException ignored) {
                    // ignore cleanup errors
                }
            });
        } catch (IOException ignored) {
            // ignore cleanup errors
        }
    }

    private Boolean asBoolean(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Boolean bool) {
            return bool;
        }
        String text = String.valueOf(value).trim().toLowerCase(Locale.ROOT);
        if (text.isEmpty()) {
            return null;
        }
        if ("true".equals(text) || "1".equals(text) || "yes".equals(text) || "y".equals(text)) {
            return Boolean.TRUE;
        }
        if ("false".equals(text) || "0".equals(text) || "no".equals(text) || "n".equals(text)) {
            return Boolean.FALSE;
        }
        return null;
    }

    private LocalDate asLocalDate(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof LocalDate date) {
            return date;
        }
        if (value instanceof LocalDateTime dateTime) {
            return dateTime.toLocalDate();
        }
        String text = trimToNull(String.valueOf(value));
        if (!StringUtils.hasText(text)) {
            return null;
        }
        if (text.length() >= 10) {
            text = text.substring(0, 10);
        }
        try {
            return LocalDate.parse(text);
        } catch (Exception ignored) {
            return null;
        }
    }

    private boolean containsIgnoreCase(String source, String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return true;
        }
        if (!StringUtils.hasText(source)) {
            return false;
        }
        return source.toLowerCase(Locale.ROOT).contains(keyword.toLowerCase(Locale.ROOT));
    }

    private <T> List<T> slice(List<T> list, int page, int pageSize) {
        if (list == null || list.isEmpty()) {
            return List.of();
        }
        int safePage = Math.max(page, 1);
        int safeSize = Math.max(pageSize, 1);
        int from = (safePage - 1) * safeSize;
        if (from >= list.size()) {
            return List.of();
        }
        int to = Math.min(from + safeSize, list.size());
        return list.subList(from, to);
    }

    private List<Long> asLongList(Object value) {
        if (value == null) {
            return new ArrayList<>();
        }
        if (value instanceof List<?> list) {
            List<Long> rows = new ArrayList<>();
            for (Object item : list) {
                Long num = asLong(item);
                if (num != null) {
                    rows.add(num);
                }
            }
            return rows;
        }
        if (value instanceof String text) {
            String[] parts = text.split(",");
            List<Long> rows = new ArrayList<>();
            for (String part : parts) {
                Long num = asLong(part.trim());
                if (num != null) {
                    rows.add(num);
                }
            }
            return rows;
        }
        return new ArrayList<>();
    }

    private List<String> asStringList(Object value) {
        if (value == null) {
            return new ArrayList<>();
        }
        if (value instanceof List<?> list) {
            return list.stream()
                    .filter(Objects::nonNull)
                    .map(String::valueOf)
                    .map(String::trim)
                    .filter(StringUtils::hasText)
                    .toList();
        }
        if (value instanceof String text) {
            return Arrays.stream(text.split(","))
                    .map(String::trim)
                    .filter(StringUtils::hasText)
                    .toList();
        }
        return new ArrayList<>();
    }

    private void fillApplicationFromPayload(EthApplication application, Map<String, Object> payload, boolean creating) {
        if (payload == null) {
            return;
        }

        Long projectId = asLong(payload.get("projectId"));
        String projectNo = trimToNull(asString(payload.get("projectNo")));
        boolean linkedByProject = false;

        if (projectId != null) {
            ProjProject project = projectRepository.findById(projectId)
                    .orElseThrow(() -> new BizException(400, "projectId is invalid"));
            if (!canReadLinkedProject(project)) {
                throw new BizException(403, "No permission to bind this project");
            }
            assertLinkedProjectConsistent(payload, project);
            bindApplicationProject(application, project);
            linkedByProject = true;
        } else if (StringUtils.hasText(projectNo)) {
            ProjProject project = projectRepository.findByCode(projectNo)
                    .orElseThrow(() -> new BizException(400, "projectNo is invalid"));
            if (!canReadLinkedProject(project)) {
                throw new BizException(403, "No permission to bind this project");
            }
            if (payload.containsKey("projectId") && asLong(payload.get("projectId")) == null) {
                throw new BizException(400, "projectId is null but projectNo is specified");
            }
            assertLinkedProjectConsistent(payload, project);
            bindApplicationProject(application, project);
            linkedByProject = true;
        }

        if (payload.containsKey("projectId") && !linkedByProject) {
            application.setProjectId(asLong(payload.get("projectId")));
        }
        if (payload.containsKey("projectNo") && !linkedByProject) {
            application.setProjectNo(asString(payload.get("projectNo")));
        }
        if (payload.containsKey("projectName") && !linkedByProject) {
            application.setProjectName(asString(payload.get("projectName")));
        }
        if (payload.containsKey("applicant")) {
            application.setApplicant(asString(payload.get("applicant")));
        }
        if (payload.containsKey("leader") && !linkedByProject) {
            application.setLeader(asString(payload.get("leader")));
        }
        if (payload.containsKey("department") && !linkedByProject) {
            application.setDepartment(asString(payload.get("department")));
        }
        if (payload.containsKey("reviewType")) {
            application.setReviewType(normalizeReviewType(asString(payload.get("reviewType"))));
        }
        if (payload.containsKey("researchType")) {
            application.setResearchType(asString(payload.get("researchType")));
        }
        if (payload.containsKey("reviewMethod")) {
            application.setReviewMethod(normalizeReviewMethod(asString(payload.get("reviewMethod"))));
        }
        if (payload.containsKey("riskLevel")) {
            application.setRiskLevel(asString(payload.get("riskLevel")));
        }
        if (payload.containsKey("needDecision")) {
            Boolean needDecision = asBoolean(payload.get("needDecision"));
            application.setNeedDecision(needDecision == null ? Boolean.TRUE : needDecision);
        }
        if (payload.containsKey("isUrgent")) {
            Boolean urgent = asBoolean(payload.get("isUrgent"));
            application.setIsUrgent(urgent == null ? Boolean.FALSE : urgent);
        }
        if (payload.containsKey("urgentReason")) {
            application.setUrgentReason(asString(payload.get("urgentReason")));
        }
        if (payload.containsKey("phone")) {
            application.setPhone(asString(payload.get("phone")));
        }
        if (payload.containsKey("email")) {
            application.setEmail(asString(payload.get("email")));
        }
        if (payload.containsKey("startDate")) {
            application.setStartDate(asLocalDate(payload.get("startDate")));
        }
        if (payload.containsKey("endDate")) {
            application.setEndDate(asLocalDate(payload.get("endDate")));
        }
        if (payload.containsKey("purpose")) {
            application.setPurpose(asString(payload.get("purpose")));
        }
        if (payload.containsKey("background")) {
            application.setBackground(asString(payload.get("background")));
        }
        if (payload.containsKey("method")) {
            application.setMethod(asString(payload.get("method")));
        }
        if (payload.containsKey("subjects")) {
            application.setSubjects(asString(payload.get("subjects")));
        }
        if (payload.containsKey("sampleSize")) {
            application.setSampleSize(asString(payload.get("sampleSize")));
        }
        if (payload.containsKey("duration")) {
            application.setDuration(asString(payload.get("duration")));
        }
        if (payload.containsKey("primaryEndpoint")) {
            application.setPrimaryEndpoint(asString(payload.get("primaryEndpoint")));
        }
        if (payload.containsKey("secondaryEndpoint")) {
            application.setSecondaryEndpoint(asString(payload.get("secondaryEndpoint")));
        }
        if (payload.containsKey("risks")) {
            application.setRisks(asString(payload.get("risks")));
        }
        if (payload.containsKey("riskMeasures")) {
            application.setRiskMeasures(asString(payload.get("riskMeasures")));
        }
        if (payload.containsKey("benefits")) {
            application.setBenefits(asString(payload.get("benefits")));
        }
        if (payload.containsKey("consentProcess")) {
            application.setConsentProcess(asString(payload.get("consentProcess")));
        }
        if (payload.containsKey("privacyMeasures")) {
            application.setPrivacyMeasures(asString(payload.get("privacyMeasures")));
        }
        if (payload.containsKey("compensation")) {
            application.setCompensation(asString(payload.get("compensation")));
        }
        if (payload.containsKey("hasConflict")) {
            Boolean hasConflict = asBoolean(payload.get("hasConflict"));
            application.setHasConflict(hasConflict == null ? Boolean.FALSE : hasConflict);
        }
        if (payload.containsKey("conflictDetail")) {
            application.setConflictDetail(asString(payload.get("conflictDetail")));
        }
        if (payload.containsKey("remark")) {
            application.setRemark(asString(payload.get("remark")));
        }
        if (payload.containsKey("applyDate")) {
            application.setApplyDate(asLocalDate(payload.get("applyDate")));
        }
        if (payload.containsKey("files")) {
            application.setFilesJson(writeJson(payload.get("files")));
        }
        if (payload.containsKey("assignedReviewerIds")) {
            application.setAssignedReviewerIdsJson(writeJson(payload.get("assignedReviewerIds")));
        }
        if (payload.containsKey("assignedReviewerNames")) {
            application.setAssignedReviewerNamesJson(writeJson(payload.get("assignedReviewerNames")));
        }

        if (creating && !StringUtils.hasText(application.getProjectName())) {
            throw new BizException(400, "projectName is required");
        }
    }

    private void bindApplicationProject(EthApplication application, ProjProject project) {
        application.setProjectId(project.getId());
        application.setProjectNo(project.getCode());
        application.setProjectName(project.getName());
        application.setDepartment(project.getDepartment());
        application.setLeader(project.getLeader());
    }

    private void assertLinkedProjectConsistent(Map<String, Object> payload, ProjProject project) {
        String payloadProjectNo = trimToNull(asString(payload.get("projectNo")));
        String payloadProjectName = trimToNull(asString(payload.get("projectName")));
        String payloadDepartment = trimToNull(asString(payload.get("department")));
        String payloadLeader = trimToNull(asString(payload.get("leader")));

        if (StringUtils.hasText(payloadProjectNo) && !Objects.equals(payloadProjectNo, project.getCode())) {
            throw new BizException(400, "projectNo does not match projectId");
        }
        if (StringUtils.hasText(payloadProjectName) && !Objects.equals(payloadProjectName, project.getName())) {
            throw new BizException(400, "projectName does not match projectId");
        }
        if (StringUtils.hasText(payloadDepartment) && !Objects.equals(payloadDepartment, project.getDepartment())) {
            throw new BizException(400, "department does not match projectId");
        }
        if (StringUtils.hasText(payloadLeader) && !Objects.equals(payloadLeader, project.getLeader())) {
            throw new BizException(400, "leader does not match projectId");
        }
    }

    private void syncApplicationFiles(EthApplication application, Object filesPayload) {
        List<Map<String, Object>> normalized = normalizeFilesPayload(filesPayload);
        applicationFileRepository.deleteByApplicationId(application.getId());
        if (normalized.isEmpty()) {
            application.setFilesJson("[]");
            applicationRepository.save(application);
            return;
        }

        List<Map<String, Object>> rows = new ArrayList<>();
        for (Map<String, Object> item : normalized) {
            EthApplicationFile file = new EthApplicationFile();
            file.setApplicationId(application.getId());
            file.setFileType(defaultIfBlank(asString(item.get("type")), "other"));
            String name = asString(item.get("name"));
            String url = asString(item.get("url"));
            if (!StringUtils.hasText(url)) {
                url = asString(item.get("path"));
            }
            if (!StringUtils.hasText(name) && StringUtils.hasText(url)) {
                int idx = url.lastIndexOf('\\');
                if (idx < 0) {
                    idx = url.lastIndexOf('/');
                }
                name = idx >= 0 ? url.substring(idx + 1) : url;
            }
            file.setFileName(defaultIfBlank(name, "attachment"));
            file.setFileUrl(defaultIfBlank(url, ""));
            file.setFileSize(asLong(item.get("size")));
            file.setUploader(defaultIfBlank(asString(item.get("uploader")), currentDisplayName()));
            EthApplicationFile saved = applicationFileRepository.save(file);
            rows.add(toAttachmentMap(saved));
        }

        application.setFilesJson(writeJson(rows));
        applicationRepository.save(application);
    }

    private List<Map<String, Object>> readApplicationAttachments(EthApplication application) {
        if (application == null || application.getId() == null) {
            return List.of();
        }
        List<EthApplicationFile> rows = applicationFileRepository.findByApplicationIdOrderByIdDesc(application.getId());
        if (!rows.isEmpty()) {
            return rows.stream().map(this::toAttachmentMap).toList();
        }
        return normalizeFilesPayload(readJsonObject(application.getFilesJson()));
    }

    private Map<String, Object> toAttachmentMap(EthApplicationFile file) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", file.getId());
        map.put("name", file.getFileName());
        map.put("fileName", file.getFileName());
        map.put("type", defaultIfBlank(file.getFileType(), "other"));
        map.put("fileType", defaultIfBlank(file.getFileType(), "other"));
        map.put("url", file.getFileUrl());
        map.put("path", file.getFileUrl());
        map.put("size", file.getFileSize());
        map.put("fileSize", file.getFileSize());
        map.put("uploader", file.getUploader());
        map.put("uploadTime", formatDateTime(file.getCreatedAt()));
        map.put("createdAt", formatDateTime(file.getCreatedAt()));
        return map;
    }

    private Map<String, Object> toApplicationListMap(EthApplication app) {
        Map<String, Object> map = new LinkedHashMap<>();
        String reviewType = normalizeReviewType(app.getReviewType());
        String appStatus = normalizeApplicationStatus(app.getStatus());
        String assignStatus = defaultIfBlank(app.getAssignStatus(), "pending");
        String reviewMethod = trimToNull(app.getReviewMethod());
        if (StringUtils.hasText(reviewMethod)) {
            reviewMethod = normalizeReviewMethod(reviewMethod);
        }
        map.put("id", app.getId());
        map.put("applicationNo", app.getApplicationNo());
        map.put("projectId", app.getProjectId());
        map.put("projectNo", app.getProjectNo());
        map.put("projectName", app.getProjectName());
        map.put("applicant", defaultIfBlank(app.getApplicant(), app.getLeader()));
        map.put("leader", defaultIfBlank(app.getLeader(), app.getApplicant()));
        map.put("department", app.getDepartment());
        map.put("reviewType", reviewType);
        map.put("reviewTypeLabel", reviewTypeLabel(reviewType));
        map.put("researchType", app.getResearchType());
        map.put("status", appStatus);
        map.put("statusLabel", applicationStatusLabel(appStatus));
        map.put("assignStatus", assignStatus);
        map.put("assignStatusLabel", assignStatusLabel(assignStatus));
        map.put("reviewMethod", reviewMethod);
        map.put("reviewMethodLabel", reviewMethodLabel(reviewMethod));
        map.put("riskLevel", defaultIfBlank(app.getRiskLevel(), "medium"));
        map.put("needDecision", app.getNeedDecision());
        map.put("isUrgent", app.getIsUrgent());
        map.put("applyDate", formatDate(app.getApplyDate()));
        map.put("precheckDate", formatDate(app.getPrecheckDate()));
        map.put("reviewDate", formatDate(app.getReviewDate()));
        map.put("approvedDate", formatDate(app.getApprovedDate()));
        map.put("rejectedDate", formatDate(app.getRejectedDate()));
        map.put("revisionDate", formatDate(app.getRevisionDate()));
        map.put("assignedReviewers", readStringList(app.getAssignedReviewerNamesJson()));
        return map;
    }

    private Map<String, Object> toApplicationDetailMap(EthApplication app) {
        Map<String, Object> map = toApplicationListMap(app);
        map.put("phone", app.getPhone());
        map.put("email", app.getEmail());
        map.put("startDate", formatDate(app.getStartDate()));
        map.put("endDate", formatDate(app.getEndDate()));
        map.put("purpose", app.getPurpose());
        map.put("background", app.getBackground());
        map.put("method", app.getMethod());
        map.put("subjects", app.getSubjects());
        map.put("sampleSize", app.getSampleSize());
        map.put("duration", app.getDuration());
        map.put("primaryEndpoint", app.getPrimaryEndpoint());
        map.put("secondaryEndpoint", app.getSecondaryEndpoint());
        map.put("risks", app.getRisks());
        map.put("riskMeasures", app.getRiskMeasures());
        map.put("benefits", app.getBenefits());
        map.put("consentProcess", app.getConsentProcess());
        map.put("privacyMeasures", app.getPrivacyMeasures());
        map.put("compensation", app.getCompensation());
        map.put("hasConflict", app.getHasConflict());
        map.put("conflictDetail", app.getConflictDetail());
        map.put("remark", app.getRemark());
        map.put("createdBy", app.getCreatedBy());
        map.put("updatedBy", app.getUpdatedBy());
        map.put("createdAt", formatDateTime(app.getCreatedAt()));
        map.put("updatedAt", formatDateTime(app.getUpdatedAt()));
        map.put("attachments", readApplicationAttachments(app));
        map.put("files", readJsonObject(defaultIfBlank(app.getFilesJson(), "[]")));
        return map;
    }

    private Map<String, Object> toPrecheckMap(EthPrecheckRecord row) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", row.getId());
        map.put("applicationId", row.getApplicationId());
        map.put("result", row.getResult());
        map.put("comment", row.getComment());
        map.put("supplementList", row.getSupplementList());
        map.put("checkItems", readJsonObject(row.getCheckItemsJson()));
        map.put("riskLevel", row.getRiskLevel());
        map.put("reviewMethod", row.getReviewMethod());
        map.put("methodReason", row.getMethodReason());
        map.put("needDecision", row.getNeedDecision());
        map.put("isFirstReview", row.getIsFirstReview());
        map.put("operator", row.getOperator());
        map.put("createdAt", formatDateTime(row.getCreatedAt()));
        return map;
    }

    private Map<String, Object> toTaskMap(EthReviewTask task) {
        Map<String, Object> map = new LinkedHashMap<>();
        EthApplication app = applicationRepository.findById(task.getApplicationId()).orElse(null);
        String reviewType = app == null ? "" : normalizeReviewType(app.getReviewType());
        String appStatus = app == null ? "" : normalizeApplicationStatus(app.getStatus());
        String reviewMethod = normalizeReviewMethod(defaultIfBlank(task.getReviewMethod(), app == null ? "meeting" : app.getReviewMethod()));
        String taskStatus = TASK_SUBMITTED_SET.contains(defaultIfBlank(task.getStatus(), "")) ? "completed" : defaultIfBlank(task.getStatus(), "pending");

        map.put("id", task.getId());
        map.put("taskId", task.getId());
        map.put("applicationId", task.getApplicationId());
        map.put("applicationNo", app == null ? null : app.getApplicationNo());
        map.put("projectName", app == null ? null : app.getProjectName());
        map.put("applicant", app == null ? null : defaultIfBlank(app.getApplicant(), app.getLeader()));
        map.put("department", app == null ? null : app.getDepartment());
        map.put("reviewType", reviewType);
        map.put("reviewTypeLabel", reviewTypeLabel(reviewType));
        map.put("applicationStatus", appStatus);
        map.put("applicationStatusLabel", applicationStatusLabel(appStatus));
        map.put("researchType", app == null ? null : app.getResearchType());
        map.put("subjects", app == null ? null : app.getSubjects());
        map.put("reviewRole", task.getReviewerRole());
        map.put("reviewerRole", task.getReviewerRole());
        map.put("reviewer", task.getReviewerName());
        map.put("reviewerName", task.getReviewerName());
        map.put("reviewMethod", reviewMethod);
        map.put("reviewMethodLabel", reviewMethodLabel(reviewMethod));
        map.put("status", taskStatus);
        map.put("statusLabel", taskStatusLabel(taskStatus));
        map.put("rawStatus", task.getStatus());
        map.put("meetingId", task.getMeetingId());
        map.put("deadline", formatDate(task.getDeadline()));
        map.put("remark", task.getRemark());
        map.put("suggestion", defaultIfBlank(task.getSuggestion(), task.getDraftSuggestion()));
        map.put("mainIssues", defaultIfBlank(task.getMainIssues(), task.getDraftMainIssues()));
        map.put("modificationSuggestions", defaultIfBlank(task.getModificationSuggestions(), task.getDraftModificationSuggestions()));
        map.put("opinion", defaultIfBlank(task.getOpinion(), task.getDraftOpinion()));
        map.put("reviewPoints", readListMap(defaultIfBlank(task.getReviewPointsJson(), task.getDraftReviewPointsJson())));
        map.put("submitTime", formatDateTime(task.getSubmitTime()));
        map.put("createdAt", formatDateTime(task.getCreatedAt()));
        return map;
    }

    private Map<String, Object> toDecisionMap(EthDecision decision) {
        EthApplication app = applicationRepository.findById(decision.getApplicationId()).orElse(null);
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", decision.getId());
        map.put("decisionId", decision.getId());
        map.put("applicationId", decision.getApplicationId());
        map.put("applicationNo", app == null ? null : app.getApplicationNo());
        map.put("projectName", app == null ? null : app.getProjectName());
        map.put("applicant", app == null ? null : defaultIfBlank(app.getApplicant(), app.getLeader()));
        map.put("leader", app == null ? null : defaultIfBlank(app.getLeader(), app.getApplicant()));
        map.put("department", app == null ? null : app.getDepartment());
        map.put("researchType", app == null ? null : app.getResearchType());
        map.put("reviewMethod", app == null ? "meeting" : defaultIfBlank(app.getReviewMethod(), "meeting"));
        map.put("reviewDate", app == null ? null : formatDate(app.getReviewDate()));
        map.put("status", normalizeDecisionStatus(decision.getStatus()));
        map.put("comment", decision.getComment());
        map.put("conditions", decision.getConditions());
        map.put("rejectReason", decision.getRejectReason());
        map.put("finalOpinion", decision.getComment());
        map.put("validUntil", formatDate(decision.getValidUntil()));
        map.put("decisionBy", decision.getDecisionBy());
        map.put("decisionTime", formatDateTime(decision.getDecisionTime()));
        return map;
    }

    private Map<String, Object> toCertificateMap(EthCertificate certificate) {
        EthApplication app = applicationRepository.findById(certificate.getApplicationId()).orElse(null);
        EthArchive archive = archiveRepository.findByApplicationId(certificate.getApplicationId()).orElse(null);
        EthDecision decision = decisionRepository.findByApplicationId(certificate.getApplicationId()).orElse(null);
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", certificate.getId());
        map.put("certificateNo", certificate.getCertificateNo());
        map.put("applicationId", certificate.getApplicationId());
        map.put("decisionId", certificate.getDecisionId());
        map.put("status", certStatusForView(certificate));
        map.put("approvalDate", formatDate(certificate.getApprovalDate()));
        map.put("validUntil", formatDate(certificate.getValidUntil()));
        map.put("remark", certificate.getRemark());
        map.put("chairman", certificate.getChairman());
        map.put("decisionComment", decision == null ? null : decision.getComment());
        map.put("revokeReason", certificate.getRevokeReason());
        map.put("revokeDescription", certificate.getRevokeDescription());
        map.put("revokeTime", formatDateTime(certificate.getRevokeTime()));

        map.put("archiveId", archive == null ? null : archive.getId());
        map.put("archiveNo", archive == null ? null : archive.getArchiveNo());
        map.put("archiveStatus", archive == null ? null : defaultIfBlank(archive.getStatus(), "ongoing"));
        map.put("archiveDate", archive == null ? null : formatDate(archive.getArchiveDate()));
        map.put("applicationNo", app == null ? null : app.getApplicationNo());
        map.put("projectName", app == null ? null : app.getProjectName());
        map.put("leader", app == null ? null : defaultIfBlank(app.getLeader(), app.getApplicant()));
        map.put("applicant", app == null ? null : defaultIfBlank(app.getApplicant(), app.getLeader()));
        map.put("department", app == null ? null : app.getDepartment());
        map.put("researchType", app == null ? null : app.getResearchType());
        return map;
    }

    private Map<String, Object> toCommitteeMemberMap(SysUser user) {
        Map<String, Object> map = new LinkedHashMap<>();
        String role = roleFromEthicsSubRole(user.getEthicsSubRole());
        map.put("id", user.getId());
        map.put("userId", user.getId());
        map.put("username", user.getUsername());
        map.put("name", user.getName());
        map.put("role", role);
        map.put("roleText", roleTitle(role));
        map.put("ethicsSubRole", defaultIfBlank(user.getEthicsSubRole(), "ethics_member"));
        map.put("department", user.getDepartment());
        map.put("title", roleTitle(role));
        map.put("specialty", defaultIfBlank(user.getDepartment(), "伦理审查"));
        map.put("phone", user.getPhone());
        map.put("email", user.getEmail());
        map.put("status", user.getStatus() != null && user.getStatus() == 1 ? "active" : "inactive");
        map.put("remark", user.getRemark());
        return map;
    }

    private Map<String, Object> toArchiveMap(EthArchive archive) {
        EthApplication app = applicationRepository.findById(archive.getApplicationId()).orElse(null);
        EthDecision decision = decisionRepository.findByApplicationId(archive.getApplicationId()).orElse(null);
        EthCertificate certificate = certificateRepository.findByApplicationId(archive.getApplicationId()).orElse(null);

        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", archive.getId());
        map.put("archiveNo", archive.getArchiveNo());
        map.put("applicationId", archive.getApplicationId());
        map.put("applicationNo", app == null ? null : app.getApplicationNo());
        map.put("projectId", app == null ? null : app.getProjectId());
        map.put("projectName", app == null ? null : app.getProjectName());
        map.put("leader", app == null ? null : defaultIfBlank(app.getLeader(), app.getApplicant()));
        map.put("applicant", app == null ? null : defaultIfBlank(app.getApplicant(), app.getLeader()));
        map.put("department", app == null ? null : app.getDepartment());
        map.put("researchType", app == null ? null : app.getResearchType());
        map.put("reviewMethod", app == null ? null : app.getReviewMethod());
        map.put("needDecision", app == null ? null : app.getNeedDecision());
        map.put("applicationStatus", app == null ? null : normalizeApplicationStatus(app.getStatus()));
        map.put("reviewDate", app == null ? null : formatDate(app.getReviewDate()));
        map.put("approvalDate", app == null ? null : formatDate(app.getApprovedDate()));

        map.put("status", defaultIfBlank(archive.getStatus(), "ongoing"));
        map.put("archiveType", archive.getArchiveType());
        map.put("archiveDate", formatDate(archive.getArchiveDate()));
        map.put("archiveRemark", archive.getArchiveRemark());

        map.put("decisionResult", decision == null ? null : normalizeDecisionStatus(decision.getStatus()));
        map.put("decisionComment", decision == null ? null : decision.getComment());
        map.put("certNo", certificate == null ? null : certificate.getCertificateNo());
        map.put("certStatus", certificate == null ? null : certStatusForView(certificate));
        map.put("validUntil", certificate == null ? null : formatDate(certificate.getValidUntil()));
        map.put("chairman", certificate == null ? null : certificate.getChairman());

        List<Map<String, Object>> docs = readListMap(archive.getDocumentsJson());
        if (docs.isEmpty() && app != null) {
            docs = buildArchiveDocuments(app, decision, certificate);
        }
        map.put("documents", docs);

        List<Map<String, Object>> timeline = readListMap(archive.getTimelineJson());
        if (timeline.isEmpty() && app != null) {
            timeline = buildDefaultTimeline(app, decision, certificate, archive);
        }
        map.put("timeline", timeline);
        return map;
    }

    private EthDecision ensureDecisionRecord(EthApplication application) {
        if (application == null || application.getId() == null) {
            throw new BizException(400, "application is required");
        }
        return decisionRepository.findByApplicationId(application.getId())
                .orElseGet(() -> {
                    EthDecision decision = new EthDecision();
                    decision.setApplicationId(application.getId());
                    decision.setStatus("pending");
                    decision.setComment("Waiting for decision");
                    return decisionRepository.save(decision);
                });
    }

    private void ensureDecisionRowsFromApplications() {
        List<EthApplication> applications = applicationRepository.findAllByOrderByIdDesc();
        for (EthApplication application : applications) {
            String status = normalizeApplicationStatus(application.getStatus());
            if (!Boolean.TRUE.equals(application.getNeedDecision())) {
                continue;
            }
            if ("waiting".equals(status)
                    || (application.getReviewDate() != null
                    && ("approved".equals(status)
                    || "rejected".equals(status)
                    || "revision".equals(status)))) {
                ensureDecisionRecord(application);
            }
        }
    }

    private EthArchive ensureArchiveRecord(EthApplication application) {
        if (application == null || application.getId() == null) {
            throw new BizException(400, "application is required");
        }
        Optional<EthArchive> existing = archiveRepository.findByApplicationId(application.getId());
        if (existing.isPresent()) {
            return existing.get();
        }

        EthDecision decision = decisionRepository.findByApplicationId(application.getId()).orElse(null);
        EthCertificate certificate = certificateRepository.findByApplicationId(application.getId()).orElse(null);
        for (int attempt = 0; attempt < 5; attempt++) {
            EthArchive archive = new EthArchive();
            archive.setApplicationId(application.getId());
            archive.setArchiveNo(generateArchiveNo());
            archive.setStatus(archiveStatusFromApplication(application.getStatus()));
            archive.setArchiveType("ongoing");
            archive.setCreatedBy(defaultIfBlank(application.getCreatedBy(), currentUsername()));
            archive.setDocumentsJson(writeJson(buildArchiveDocuments(application, decision, certificate)));
            archive.setTimelineJson(writeJson(buildDefaultTimeline(application, decision, certificate, null)));
            try {
                return archiveRepository.saveAndFlush(archive);
            } catch (DataIntegrityViolationException ex) {
                Optional<EthArchive> concurrent = archiveRepository.findByApplicationId(application.getId());
                if (concurrent.isPresent()) {
                    return concurrent.get();
                }
                if (attempt == 4) {
                    throw ex;
                }
            }
        }

        throw new BizException(500, "Failed to create archive record");
    }

    private void ensureArchiveRowsFromApplications() {
        List<EthApplication> applications = applicationRepository.findAllByOrderByIdDesc();
        for (EthApplication application : applications) {
            ensureArchiveRecord(application);
        }
    }

    private void refreshArchiveByApplication(EthApplication application) {
        EthArchive archive = ensureArchiveRecord(application);
        EthDecision decision = decisionRepository.findByApplicationId(application.getId()).orElse(null);
        EthCertificate certificate = certificateRepository.findByApplicationId(application.getId()).orElse(null);
        archive.setStatus(archiveStatusFromApplication(application.getStatus()));
        archive.setDocumentsJson(writeJson(buildArchiveDocuments(application, decision, certificate)));
        archive.setTimelineJson(writeJson(buildDefaultTimeline(application, decision, certificate, archive)));
        archiveRepository.save(archive);
    }

    private String archiveStatusFromApplication(String status) {
        String appStatus = normalizeApplicationStatus(status);
        if ("approved".equals(appStatus) || "rejected".equals(appStatus)) {
            return "completed";
        }
        return "ongoing";
    }

    private void applyAppFinalStatusFromTasks(EthApplication application, List<EthReviewTask> tasks) {
        Set<String> suggestions = tasks.stream()
                .map(EthReviewTask::getSuggestion)
                .map(this::normalizeSuggestion)
                .collect(Collectors.toSet());
        if (suggestions.contains("reject")) {
            application.setStatus("rejected");
            application.setRejectedDate(LocalDate.now());
            return;
        }
        if (suggestions.contains("resubmit") || suggestions.contains("conditional")) {
            application.setStatus("revision");
            application.setRevisionDate(LocalDate.now());
            return;
        }
        application.setStatus("approved");
        application.setApprovedDate(LocalDate.now());
    }

    private void applyApplicationStatusByDecision(EthApplication application, String result) {
        String decision = normalizeDecisionStatus(result);
        switch (decision) {
            case "approved", "conditional" -> {
                application.setStatus("approved");
                application.setApprovedDate(LocalDate.now());
            }
            case "resubmit" -> {
                application.setStatus("revision");
                application.setRevisionDate(LocalDate.now());
            }
            case "rejected" -> {
                application.setStatus("rejected");
                application.setRejectedDate(LocalDate.now());
            }
            default -> application.setStatus("waiting");
        }
    }

    private String generateApplicationNo() {
        String date = LocalDate.now().toString().replace("-", "");
        long count = applicationRepository.findAllByOrderByIdDesc().stream()
                .filter(item -> item.getApplicationNo() != null && item.getApplicationNo().contains(date))
                .count();
        return "ETH" + date + String.format(Locale.ROOT, "%04d", count + 1);
    }

    private String generateCertificateNo() {
        String date = LocalDate.now().toString().replace("-", "");
        long count = certificateRepository.findAllByOrderByIdDesc().stream()
                .filter(item -> item.getCertificateNo() != null && item.getCertificateNo().contains(date))
                .count();
        return "CERT" + date + String.format(Locale.ROOT, "%04d", count + 1);
    }

    private String generateArchiveNo() {
        String date = LocalDate.now().toString().replace("-", "");
        String prefix = "ARC" + date;
        int sequence = archiveRepository.findFirstByArchiveNoStartingWithOrderByArchiveNoDesc(prefix)
                .map(EthArchive::getArchiveNo)
                .map(no -> no.length() > prefix.length() ? no.substring(prefix.length()) : "")
                .filter(suffix -> suffix.length() == 4 && suffix.chars().allMatch(Character::isDigit))
                .map(Integer::parseInt)
                .orElse(0) + 1;

        String archiveNo = prefix + String.format(Locale.ROOT, "%04d", sequence);
        while (archiveRepository.existsByArchiveNo(archiveNo)) {
            sequence++;
            archiveNo = prefix + String.format(Locale.ROOT, "%04d", sequence);
        }
        return archiveNo;
    }

    private Path resolveStorageRoot() {
        Path path = Paths.get(defaultIfBlank(trimToNull(ethicsStoragePath), "uploads/ethics"));
        if (!path.isAbsolute()) {
            path = Paths.get("").resolve(path).normalize();
        }
        return path;
    }

    private String resolveFileType(String filename) {
        String name = defaultIfBlank(filename, "").toLowerCase(Locale.ROOT);
        if (name.endsWith(".pdf")) {
            return "pdf";
        }
        if (name.endsWith(".doc") || name.endsWith(".docx")) {
            return "word";
        }
        if (name.endsWith(".xls") || name.endsWith(".xlsx")) {
            return "excel";
        }
        if (name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".png")) {
            return "image";
        }
        return "other";
    }

    private void removeFileSilently(String filePath) {
        if (!StringUtils.hasText(filePath)) {
            return;
        }
        try {
            Files.deleteIfExists(Paths.get(filePath));
        } catch (Exception ignored) {
            // ignore
        }
    }

    private Map<String, Object> buildProjectSummary(Long projectId) {
        Map<String, Object> map = new LinkedHashMap<>();
        if (projectId == null) {
            return map;
        }
        projectRepository.findById(projectId).ifPresent(project -> {
            map.put("id", project.getId());
            map.put("code", project.getCode());
            map.put("name", project.getName());
            map.put("department", project.getDepartment());
            map.put("leader", project.getLeader());
            map.put("status", project.getStatus());
            if (!canViewCrossModuleSummary()) {
                return;
            }
            map.put("type", project.getType());
            map.put("level", project.getLevel());
            map.put("startDate", formatDate(project.getStartDate()));
            map.put("endDate", formatDate(project.getEndDate()));
            map.put("budget", project.getBudget());
            map.put("approvedBudget", project.getApprovedBudget());
            map.put("received", project.getReceived());
            map.put("spent", project.getSpent());
        });
        return map;
    }

    private Map<String, Object> buildFundSummary(Long projectId) {
        Map<String, Object> map = new LinkedHashMap<>();
        if (projectId == null || !canViewCrossModuleSummary()) {
            return map;
        }
        List<FundBudget> budgets = fundBudgetRepository.findAllByOrderByIdDesc().stream()
                .filter(item -> Objects.equals(projectId, item.getProjectId()))
                .toList();
        List<FundReimbursement> reimbursements = fundReimbursementRepository.findAllByOrderByIdDesc().stream()
                .filter(item -> Objects.equals(projectId, item.getProjectId()))
                .toList();

        double totalBudget = budgets.stream()
                .map(FundBudget::getTotalBudget)
                .filter(Objects::nonNull)
                .mapToDouble(item -> item.doubleValue())
                .sum();
        double usedAmount = budgets.stream()
                .map(FundBudget::getUsedAmount)
                .filter(Objects::nonNull)
                .mapToDouble(item -> item.doubleValue())
                .sum();
        double reimbursementAmount = reimbursements.stream()
                .map(FundReimbursement::getAmount)
                .filter(Objects::nonNull)
                .mapToDouble(item -> item.doubleValue())
                .sum();

        map.put("budgetCount", budgets.size());
        map.put("reimbursementCount", reimbursements.size());
        map.put("totalBudget", round2(totalBudget));
        map.put("usedAmount", round2(usedAmount));
        map.put("reimbursementAmount", round2(reimbursementAmount));
        map.put("usageRate", totalBudget <= 0 ? 0 : round2(usedAmount * 100.0 / totalBudget));
        return map;
    }

    private Map<String, Object> buildAchievementSummary(Long projectId) {
        Map<String, Object> map = new LinkedHashMap<>();
        if (projectId == null || !canViewCrossModuleSummary()) {
            return map;
        }

        List<AchAchievement> all = achievementRepository.findAllByOrderByIdDesc();
        Map<Long, AchAchievement> achievementIndex = all.stream()
                .collect(Collectors.toMap(AchAchievement::getId, item -> item, (left, right) -> left, LinkedHashMap::new));
        Set<Long> relatedIds = all.stream()
                .filter(item -> Objects.equals(projectId, item.getProjectId()))
                .map(AchAchievement::getId)
                .collect(Collectors.toCollection(LinkedHashSet::new));
        for (AchAchievementProject link : achievementProjectRepository.findByProjectIdOrderByIdAsc(projectId)) {
            if (link.getAchievementId() != null) {
                relatedIds.add(link.getAchievementId());
            }
        }

        List<AchAchievement> rows = relatedIds.stream()
                .map(achievementIndex::get)
                .filter(Objects::nonNull)
                .toList();
        long approved = rows.stream().filter(item -> "approved".equals(item.getStatus())).count();
        long archived = rows.stream().filter(item -> "archived".equals(item.getStatus())).count();
        map.put("total", rows.size());
        map.put("approved", approved);
        map.put("archived", archived);
        return map;
    }

    private Stream<EthApplication> filteredApplicationsByDate(Map<String, String> queryParams) {
        LocalDate startDate = asLocalDate(queryParams == null ? null : queryParams.get("startDate"));
        LocalDate endDate = asLocalDate(queryParams == null ? null : queryParams.get("endDate"));
        Stream<EthApplication> stream = applicationRepository.findAllByOrderByIdDesc().stream()
                .filter(this::canReadApplication);
        if (startDate != null) {
            stream = stream.filter(item -> item.getApplyDate() != null && !item.getApplyDate().isBefore(startDate));
        }
        if (endDate != null) {
            stream = stream.filter(item -> item.getApplyDate() != null && !item.getApplyDate().isAfter(endDate));
        }
        return stream;
    }

    private List<Map<String, Object>> buildArchiveDocuments(EthApplication app, EthDecision decision, EthCertificate certificate) {
        List<Map<String, Object>> docs = new ArrayList<>();
        List<Map<String, Object>> attachments = readApplicationAttachments(app);
        for (Map<String, Object> item : attachments) {
            Map<String, Object> doc = new LinkedHashMap<>();
            doc.put("name", asString(item.get("name")));
            doc.put("type", asString(item.get("type")));
            doc.put("category", "application");
            doc.put("url", asString(item.get("url")));
            doc.put("uploadTime", asString(item.get("uploadTime")));
            doc.put("uploader", asString(item.get("uploader")));
            docs.add(doc);
        }

        if (decision != null) {
            Map<String, Object> decisionDoc = new LinkedHashMap<>();
            decisionDoc.put("name", "伦理审查决议_" + app.getApplicationNo() + ".pdf");
            decisionDoc.put("type", "decision");
            decisionDoc.put("category", "decision");
            decisionDoc.put("url", "");
            decisionDoc.put("uploadTime", formatDateTime(decision.getDecisionTime()));
            decisionDoc.put("uploader", decision.getDecisionBy());
            docs.add(decisionDoc);
        }
        if (certificate != null) {
            Map<String, Object> certDoc = new LinkedHashMap<>();
            certDoc.put("name", "伦理批件_" + certificate.getCertificateNo() + ".pdf");
            certDoc.put("type", "certificate");
            certDoc.put("category", "certificate");
            certDoc.put("url", "");
            certDoc.put("uploadTime", formatDate(certificate.getApprovalDate()));
            certDoc.put("uploader", certificate.getChairman());
            docs.add(certDoc);
        }
        return docs;
    }

    private List<Map<String, Object>> buildDefaultTimeline(EthApplication app, EthDecision decision,
                                                           EthCertificate certificate, EthArchive archive) {
        List<Map<String, Object>> rows = new ArrayList<>();
        Map<String, Object> apply = new LinkedHashMap<>();
        apply.put("time", formatDate(app.getApplyDate()));
        apply.put("type", "primary");
        apply.put("title", "提交伦理申请");
        apply.put("content", "申请编号：" + defaultIfBlank(app.getApplicationNo(), ""));
        apply.put("operator", defaultIfBlank(app.getApplicant(), app.getCreatedBy()));
        rows.add(apply);

        if (app.getPrecheckDate() != null) {
            Map<String, Object> precheck = new LinkedHashMap<>();
            precheck.put("time", formatDate(app.getPrecheckDate()));
            precheck.put("type", "info");
            precheck.put("title", "形式预审");
            precheck.put("content", "完成形式预审");
            precheck.put("operator", "伦理秘书");
            rows.add(precheck);
        }
        if (app.getReviewDate() != null) {
            Map<String, Object> review = new LinkedHashMap<>();
            review.put("time", formatDate(app.getReviewDate()));
            review.put("type", "warning");
            review.put("title", "伦理评审");
            review.put("content", "委员完成评审");
            review.put("operator", "伦理委员");
            rows.add(review);
        }
        if (decision != null && decision.getDecisionTime() != null) {
            Map<String, Object> decisionRow = new LinkedHashMap<>();
            decisionRow.put("time", formatDateTime(decision.getDecisionTime()));
            decisionRow.put("type", "success");
            decisionRow.put("title", "审查决议");
            decisionRow.put("content", "决议结果：" + normalizeDecisionStatus(decision.getStatus()));
            decisionRow.put("operator", decision.getDecisionBy());
            rows.add(decisionRow);
        }
        if (certificate != null && certificate.getApprovalDate() != null) {
            Map<String, Object> cert = new LinkedHashMap<>();
            cert.put("time", formatDate(certificate.getApprovalDate()));
            cert.put("type", "success");
            cert.put("title", "生成伦理批件");
            cert.put("content", "批件编号：" + defaultIfBlank(certificate.getCertificateNo(), ""));
            cert.put("operator", certificate.getChairman());
            rows.add(cert);
        }
        if (archive != null && archive.getArchiveDate() != null) {
            Map<String, Object> archiveRow = new LinkedHashMap<>();
            archiveRow.put("time", formatDate(archive.getArchiveDate()));
            archiveRow.put("type", "info");
            archiveRow.put("title", "项目归档");
            archiveRow.put("content", defaultIfBlank(archive.getArchiveRemark(), "完成归档"));
            archiveRow.put("operator", currentDisplayName());
            rows.add(archiveRow);
        }
        return rows;
    }

    private String buildArchiveTimelineJson(EthApplication app, EthArchive archive, String type,
                                            String title, String content, String operator) {
        List<Map<String, Object>> rows = readListMap(archive.getTimelineJson());
        if (rows.isEmpty()) {
            rows = buildDefaultTimeline(app,
                    decisionRepository.findByApplicationId(app.getId()).orElse(null),
                    certificateRepository.findByApplicationId(app.getId()).orElse(null),
                    archive);
        }
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("time", formatDateTime(LocalDateTime.now()));
        row.put("type", defaultIfBlank(type, "info"));
        row.put("title", defaultIfBlank(title, "更新档案"));
        row.put("content", defaultIfBlank(content, ""));
        row.put("operator", defaultIfBlank(operator, currentDisplayName()));
        rows.add(row);
        return writeJson(rows);
    }

    private Object readJsonObject(String json) {
        String text = trimToNull(json);
        if (!StringUtils.hasText(text)) {
            return List.of();
        }
        try {
            return objectMapper.readValue(text, Object.class);
        } catch (Exception ignored) {
            return List.of();
        }
    }

    private List<Map<String, Object>> readListMap(String json) {
        String text = trimToNull(json);
        if (!StringUtils.hasText(text)) {
            return new ArrayList<>();
        }
        try {
            return objectMapper.readValue(text, LIST_MAP_TYPE);
        } catch (JsonProcessingException ignored) {
            return new ArrayList<>();
        }
    }

    private List<String> readStringList(String json) {
        String text = trimToNull(json);
        if (!StringUtils.hasText(text)) {
            return new ArrayList<>();
        }
        Object value = readJsonObject(text);
        if (value instanceof List<?> list) {
            return list.stream()
                    .filter(Objects::nonNull)
                    .map(String::valueOf)
                    .map(String::trim)
                    .filter(StringUtils::hasText)
                    .toList();
        }
        return Arrays.stream(text.split(","))
                .map(String::trim)
                .filter(StringUtils::hasText)
                .toList();
    }

    private List<Map<String, Object>> normalizeFilesPayload(Object filesPayload) {
        List<Map<String, Object>> result = new ArrayList<>();
        if (filesPayload == null) {
            return result;
        }

        if (filesPayload instanceof Map<?, ?> map) {
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                String fileType = defaultIfBlank(asString(entry.getKey()), "other");
                Object value = entry.getValue();
                if (value instanceof List<?> list) {
                    for (Object item : list) {
                        if (item instanceof Map<?, ?> itemMap) {
                            Map<String, Object> row = new LinkedHashMap<>();
                            row.put("type", fileType);
                            row.put("name", asString(itemMap.get("name")));
                            row.put("url", defaultIfBlank(asString(itemMap.get("url")), asString(itemMap.get("path"))));
                            row.put("size", asLong(itemMap.get("size")));
                            row.put("uploader", asString(itemMap.get("uploader")));
                            result.add(row);
                        } else if (item != null) {
                            Map<String, Object> row = new LinkedHashMap<>();
                            row.put("type", fileType);
                            row.put("url", asString(item));
                            row.put("name", asString(item));
                            result.add(row);
                        }
                    }
                } else if (value instanceof String str) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("type", fileType);
                    row.put("url", str);
                    row.put("name", str);
                    result.add(row);
                }
            }
            return result;
        }

        if (filesPayload instanceof List<?> list) {
            for (Object item : list) {
                if (item instanceof Map<?, ?> itemMap) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("type", defaultIfBlank(asString(itemMap.get("type")), "other"));
                    row.put("name", asString(itemMap.get("name")));
                    row.put("url", defaultIfBlank(asString(itemMap.get("url")), asString(itemMap.get("path"))));
                    row.put("size", asLong(itemMap.get("size")));
                    row.put("uploader", asString(itemMap.get("uploader")));
                    result.add(row);
                } else if (item instanceof String str) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("type", "other");
                    row.put("name", str);
                    row.put("url", str);
                    result.add(row);
                }
            }
            return result;
        }

        if (filesPayload instanceof String text) {
            Object jsonValue = readJsonObject(text);
            if (jsonValue != filesPayload) {
                return normalizeFilesPayload(jsonValue);
            }
        }
        return result;
    }

    private byte[] createZip(Map<String, byte[]> entries) {
        if (entries == null || entries.isEmpty()) {
            return new byte[0];
        }
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
             ZipOutputStream zos = new ZipOutputStream(bos, StandardCharsets.UTF_8)) {
            for (Map.Entry<String, byte[]> entry : entries.entrySet()) {
                String name = defaultIfBlank(trimToNull(entry.getKey()), UUID.randomUUID() + ".bin");
                zos.putNextEntry(new ZipEntry(name));
                byte[] bytes = entry.getValue() == null ? new byte[0] : entry.getValue();
                zos.write(bytes);
                zos.closeEntry();
            }
            zos.finish();
            return bos.toByteArray();
        } catch (IOException e) {
            throw new BizException(500, "Failed to create zip data");
        }
    }

    private String writeJson(Object data) {
        try {
            return objectMapper.writeValueAsString(data);
        } catch (Exception ignored) {
            if (data instanceof List<?>) {
                return "[]";
            }
            return "{}";
        }
    }

    private byte[] utf8WithBom(String value) {
        byte[] bom = new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};
        byte[] content = defaultIfBlank(value, "").getBytes(StandardCharsets.UTF_8);
        byte[] result = new byte[bom.length + content.length];
        System.arraycopy(bom, 0, result, 0, bom.length);
        System.arraycopy(content, 0, result, bom.length, content.length);
        return result;
    }

    private String safeCsv(String value) {
        String text = defaultIfBlank(value, "");
        boolean needQuote = text.contains(",") || text.contains("\"") || text.contains("\n") || text.contains("\r");
        if (text.contains("\"")) {
            text = text.replace("\"", "\"\"");
        }
        return needQuote ? "\"" + text + "\"" : text;
    }

    private String formatDate(LocalDate date) {
        return date == null ? null : date.toString();
    }

    private String formatDateTime(LocalDateTime dateTime) {
        return dateTime == null ? null : dateTime.toString().replace('T', ' ');
    }

    private double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
