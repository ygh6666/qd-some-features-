/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.fasterxml.jackson.core.JsonProcessingException
 *  com.fasterxml.jackson.core.type.TypeReference
 *  com.fasterxml.jackson.databind.ObjectMapper
 *  com.yiyuankeyan.domain.entity.AchAchievement
 *  com.yiyuankeyan.domain.entity.AchAchievementProject
 *  com.yiyuankeyan.domain.entity.EthApplication
 *  com.yiyuankeyan.domain.entity.EthApplicationFile
 *  com.yiyuankeyan.domain.entity.EthCertificate
 *  com.yiyuankeyan.domain.entity.EthDecision
 *  com.yiyuankeyan.domain.entity.FundArrival
 *  com.yiyuankeyan.domain.entity.FundBudget
 *  com.yiyuankeyan.domain.entity.FundBudgetAdjustment
 *  com.yiyuankeyan.domain.entity.FundBudgetItem
 *  com.yiyuankeyan.domain.entity.FundReimbursement
 *  com.yiyuankeyan.domain.entity.FundReimbursementAttachment
 *  com.yiyuankeyan.domain.entity.ProjProject
 *  com.yiyuankeyan.domain.entity.ProjProjectChange
 *  com.yiyuankeyan.domain.entity.ProjProjectDocument
 *  com.yiyuankeyan.domain.entity.ProjProjectFinish
 *  com.yiyuankeyan.domain.entity.ProjProjectMidterm
 *  com.yiyuankeyan.domain.entity.ProjProjectReport
 *  com.yiyuankeyan.domain.entity.ProjProjectReview
 *  com.yiyuankeyan.domain.entity.SysDept
 *  com.yiyuankeyan.domain.entity.SysDictType
 *  com.yiyuankeyan.domain.entity.SysUser
 *  com.yiyuankeyan.exception.BizException
 *  com.yiyuankeyan.repository.AchAchievementProjectRepository
 *  com.yiyuankeyan.repository.AchAchievementRepository
 *  com.yiyuankeyan.repository.EthApplicationFileRepository
 *  com.yiyuankeyan.repository.EthApplicationRepository
 *  com.yiyuankeyan.repository.EthArchiveRepository
 *  com.yiyuankeyan.repository.EthCertificateRepository
 *  com.yiyuankeyan.repository.EthDecisionRepository
 *  com.yiyuankeyan.repository.EthPrecheckRecordRepository
 *  com.yiyuankeyan.repository.EthReviewTaskRepository
 *  com.yiyuankeyan.repository.FundArrivalRepository
 *  com.yiyuankeyan.repository.FundBudgetAdjustmentRepository
 *  com.yiyuankeyan.repository.FundBudgetItemRepository
 *  com.yiyuankeyan.repository.FundBudgetRepository
 *  com.yiyuankeyan.repository.FundReimbursementAttachmentRepository
 *  com.yiyuankeyan.repository.FundReimbursementItemRepository
 *  com.yiyuankeyan.repository.FundReimbursementRepository
 *  com.yiyuankeyan.repository.FundWarningRepository
 *  com.yiyuankeyan.repository.ProjProjectChangeRepository
 *  com.yiyuankeyan.repository.ProjProjectDocumentRepository
 *  com.yiyuankeyan.repository.ProjProjectFinishRepository
 *  com.yiyuankeyan.repository.ProjProjectMidtermRepository
 *  com.yiyuankeyan.repository.ProjProjectReportRepository
 *  com.yiyuankeyan.repository.ProjProjectRepository
 *  com.yiyuankeyan.repository.ProjProjectReviewRepository
 *  com.yiyuankeyan.repository.SysDeptRepository
 *  com.yiyuankeyan.repository.SysDictDataRepository
 *  com.yiyuankeyan.repository.SysDictTypeRepository
 *  com.yiyuankeyan.repository.SysUserRepository
 *  com.yiyuankeyan.service.ProjectService
 *  com.yiyuankeyan.service.SystemLogService
 *  com.yiyuankeyan.service.impl.ProjectServiceImpl$DepartmentCandidate
 *  com.yiyuankeyan.service.support.RoleDataScopeService
 *  com.yiyuankeyan.utils.CurrentUserUtils
 *  com.yiyuankeyan.utils.ServiceValueParser
 *  lombok.Generated
 *  org.springframework.beans.factory.annotation.Value
 *  org.springframework.core.io.FileSystemResource
 *  org.springframework.core.io.Resource
 *  org.springframework.data.domain.Sort
 *  org.springframework.data.domain.Sort$Direction
 *  org.springframework.data.domain.Sort$Order
 *  org.springframework.stereotype.Service
 *  org.springframework.transaction.annotation.Transactional
 *  org.springframework.util.StringUtils
 *  org.springframework.web.multipart.MultipartFile
 */
package com.yiyuankeyan.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yiyuankeyan.domain.entity.AchAchievement;
import com.yiyuankeyan.domain.entity.AchAchievementProject;
import com.yiyuankeyan.domain.entity.EthApplication;
import com.yiyuankeyan.domain.entity.EthApplicationFile;
import com.yiyuankeyan.domain.entity.EthCertificate;
import com.yiyuankeyan.domain.entity.EthDecision;
import com.yiyuankeyan.domain.entity.FundArrival;
import com.yiyuankeyan.domain.entity.FundBudget;
import com.yiyuankeyan.domain.entity.FundBudgetAdjustment;
import com.yiyuankeyan.domain.entity.FundBudgetItem;
import com.yiyuankeyan.domain.entity.FundReimbursement;
import com.yiyuankeyan.domain.entity.FundReimbursementAttachment;
import com.yiyuankeyan.domain.entity.ProjProject;
import com.yiyuankeyan.domain.entity.ProjProjectChange;
import com.yiyuankeyan.domain.entity.ProjProjectDocument;
import com.yiyuankeyan.domain.entity.ProjProjectFinish;
import com.yiyuankeyan.domain.entity.ProjProjectMidterm;
import com.yiyuankeyan.domain.entity.ProjProjectReport;
import com.yiyuankeyan.domain.entity.ProjProjectRemind;
import com.yiyuankeyan.domain.entity.ProjProjectReview;
import com.yiyuankeyan.domain.entity.SysDictData;
import com.yiyuankeyan.domain.entity.SysDept;
import com.yiyuankeyan.domain.entity.SysDictType;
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
import com.yiyuankeyan.repository.FundArrivalRepository;
import com.yiyuankeyan.repository.FundBudgetAdjustmentRepository;
import com.yiyuankeyan.repository.FundBudgetItemRepository;
import com.yiyuankeyan.repository.FundBudgetRepository;
import com.yiyuankeyan.repository.FundReimbursementAttachmentRepository;
import com.yiyuankeyan.repository.FundReimbursementItemRepository;
import com.yiyuankeyan.repository.FundReimbursementRepository;
import com.yiyuankeyan.repository.FundWarningRepository;
import com.yiyuankeyan.repository.ProjProjectChangeRepository;
import com.yiyuankeyan.repository.ProjProjectDocumentRepository;
import com.yiyuankeyan.repository.ProjProjectFinishRepository;
import com.yiyuankeyan.repository.ProjProjectMidtermRepository;
import com.yiyuankeyan.repository.ProjProjectRemindRepository;
import com.yiyuankeyan.repository.ProjProjectReportRepository;
import com.yiyuankeyan.repository.ProjProjectRepository;
import com.yiyuankeyan.repository.ProjProjectReviewRepository;
import com.yiyuankeyan.repository.SysDeptRepository;
import com.yiyuankeyan.repository.SysDictDataRepository;
import com.yiyuankeyan.repository.SysDictTypeRepository;
import com.yiyuankeyan.repository.SysUserRepository;
import com.yiyuankeyan.service.ProjectService;
import com.yiyuankeyan.service.SystemLogService;
import com.yiyuankeyan.service.impl.ProjectServiceImpl;
import com.yiyuankeyan.service.support.RoleDataScopeService;
import com.yiyuankeyan.utils.CurrentUserUtils;
import com.yiyuankeyan.utils.ServiceValueParser;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import lombok.Generated;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ProjectServiceImpl
implements ProjectService {
    private static final String ROLE_FINANCE_STAFF = "finance_staff";
    private static final TypeReference<List<Map<String, Object>>> LIST_MAP_TYPE = new TypeReference<>() {
    };
    private static final Set<String> NON_REVIEWABLE_PROJECT_STATUS = Set.of("draft", "applying", "pending", "rejected");
    private static final Set<String> REPORT_SUBMIT_ROLES = Set.of("researcher");
    private static final Set<String> REPORT_REVIEW_ROLES = Set.of("research_manager");
    private static final Set<String> REPORT_EDITABLE_STATUS = Set.of("draft", "revise");
    private static final Set<String> REPORT_REVIEW_RESULTS = Set.of("approved", "rejected", "revise");
    private static final Set<String> PROJECT_SUBMIT_ROLES = Set.of("research_manager", "researcher");
    private static final Set<String> PROJECT_REVIEW_ROLES = Set.of("research_manager", "department_head");
    private static final Set<String> PROJECT_LIFECYCLE_REVIEW_ROLES = Set.of("research_manager");
    private static final Set<String> PROJECT_CHANGE_REVIEW_RESULTS = Set.of("approved", "rejected", "revise");
    private static final Set<String> MIDTERM_REVIEW_RESULTS = Set.of("approved", "rejected", "revise");
    private static final Set<String> FINISH_REVIEW_RESULTS = Set.of("approved", "rejected", "revise");
    private static final Set<String> PROJECT_DATA_READ_ROLES = Set.of("admin", "research_manager", "department_head", "researcher", "finance_staff");
    private static final Set<String> PROJECT_NON_APPLICANT_DEPARTMENT_NAMES = Set.of("\u8d22\u52a1\u90e8", "\u79d1\u7814\u7ba1\u7406\u90e8", "\u4f26\u7406\u59d4\u5458\u4f1a");
    private static final Set<String> PROJECT_NON_APPLICANT_DEPARTMENT_CODES = Set.of("FINANCE_OFFICE", "RESEARCH_OFFICE", "ETHICS_COMMITTEE");
    private static final Set<String> ETHICS_GATE_STATUS_SET = Set.of("none", "pending", "passed", "blocked");
    private static final Set<String> FUND_GATE_ALLOWED_PROJECT_STATUS = Set.of("processing", "midterm", "finishing");
    private static final Set<String> PROGRESS_MONITOR_EXCLUDED_PROJECT_STATUS = Set.of("draft", "applying", "pending", "ethics_pending", "suspended", "archived", "terminated");
    private final ProjProjectRepository projectRepository;
    private final ProjProjectReviewRepository projectReviewRepository;
    private final ProjProjectChangeRepository projectChangeRepository;
    private final ProjProjectMidtermRepository projectMidtermRepository;
    private final ProjProjectFinishRepository projectFinishRepository;
    private final ProjProjectReportRepository projectReportRepository;
    private final ProjProjectDocumentRepository projectDocumentRepository;
    private final ProjProjectRemindRepository projectRemindRepository;
    private final FundBudgetRepository fundBudgetRepository;
    private final FundBudgetItemRepository fundBudgetItemRepository;
    private final FundBudgetAdjustmentRepository fundBudgetAdjustmentRepository;
    private final FundArrivalRepository fundArrivalRepository;
    private final FundReimbursementRepository fundReimbursementRepository;
    private final FundReimbursementItemRepository fundReimbursementItemRepository;
    private final FundReimbursementAttachmentRepository fundReimbursementAttachmentRepository;
    private final FundWarningRepository fundWarningRepository;
    private final AchAchievementRepository achievementRepository;
    private final AchAchievementProjectRepository achievementProjectRepository;
    private final EthApplicationFileRepository ethApplicationFileRepository;
    private final EthApplicationRepository ethApplicationRepository;
    private final EthPrecheckRecordRepository ethPrecheckRecordRepository;
    private final EthReviewTaskRepository ethReviewTaskRepository;
    private final EthDecisionRepository ethDecisionRepository;
    private final EthCertificateRepository ethCertificateRepository;
    private final EthArchiveRepository ethArchiveRepository;
    private final SysDictTypeRepository sysDictTypeRepository;
    private final SysDictDataRepository sysDictDataRepository;
    private final SysDeptRepository sysDeptRepository;
    private final SysUserRepository sysUserRepository;
    private final SystemLogService systemLogService;
    private final RoleDataScopeService roleDataScopeService;
    private final ObjectMapper objectMapper;
    @Value(value="${project.storage-path:uploads/project}")
    private String storagePath;

    public Map<String, Object> listProjects(Map<String, String> queryParams) {
        int page = this.parseInt(queryParams.get("page"), 1);
        int pageSize = this.parsePageSize(queryParams, 12);
        String keyword = this.trimToNull(queryParams.get("keyword"));
        String status = this.trimToNull(queryParams.get("status"));
        String department = this.trimToNull(queryParams.get("department"));
        String type = this.trimToNull(queryParams.get("type"));
        Stream<ProjProject> stream = this.projectRepository.findAll(Sort.by((Sort.Direction)Sort.Direction.DESC, (String[])new String[]{"id"})).stream().filter(this::canReadProject);
        if (StringUtils.hasText((String)keyword)) {
            stream = stream.filter(project -> this.containsIgnoreCase(project.getName(), keyword) || this.containsIgnoreCase(project.getCode(), keyword));
        }
        stream = StringUtils.hasText((String)status) ? stream.filter(project -> status.equals(this.resolveProjectStatus((ProjProject)project))) : stream;
        if (StringUtils.hasText((String)department)) {
            stream = stream.filter(project -> department.equals(project.getDepartment()));
        }
        if (StringUtils.hasText((String)type)) {
            stream = stream.filter(project -> type.equals(project.getType()));
        }
        List<ProjProject> filtered = stream.toList();
        List<Map<String, Object>> rows = this.slice(filtered, page, pageSize).stream().map(this::toProjectListItem).toList();
        LinkedHashMap<String, Object> result = new LinkedHashMap<String, Object>();
        result.put("list", rows);
        result.put("total", filtered.size());
        result.put("page", page);
        result.put("pageSize", pageSize);
        return result;
    }

    public Map<String, Object> getProjectDetail(Long id) {
        ProjProject project = this.getProjectOrThrow(id);
        Map<String, Object> map = this.toProjectDetailMap(project);
        map.put("reviewHistory", this.getProjectReviewHistory(project.getId()));
        map.put("reports", this.getProjectReports(project.getId()));
        map.put("changes", this.getProjectChangeList(project.getId()));
        map.put("documents", this.getProjectDocuments(project.getId()));
        map.put("timeline", this.getProjectTimeline(project.getId()));
        return map;
    }

    public Map<String, Object> getProjectGateStatus(Long id) {
        ProjProject project = this.getProjectOrThrow(id);
        String projectStatus = this.resolveProjectStatus(project);
        boolean needsEthics = this.isProjectNeedsEthics(project);
        String ethicsGateStatus = this.resolveEthicsGateStatus(project);
        boolean reviewGatePassed = this.isProjectReviewApproved(project);
        boolean fundGatePassed = this.isProjectFundGatePassed(project);
        boolean ethicsGatePassed = !needsEthics || "passed".equals(ethicsGateStatus);
        boolean ethicsGateBlocked = needsEthics && "blocked".equals(ethicsGateStatus);
        boolean canSubmitFund = reviewGatePassed && ethicsGatePassed;
        boolean canStartProject = reviewGatePassed && ethicsGatePassed && fundGatePassed;
        LinkedHashMap<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("projectId", project.getId());
        map.put("projectCode", project.getCode());
        map.put("projectName", project.getName());
        map.put("projectStatus", projectStatus);
        map.put("reviewGatePassed", reviewGatePassed);
        map.put("needsEthics", needsEthics);
        map.put("ethicsGateStatus", ethicsGateStatus);
        map.put("ethicsGateReason", project.getEthicsGateReason());
        map.put("ethicsPassedAt", project.getEthicsPassedAt());
        map.put("ethicsGatePassed", ethicsGatePassed);
        map.put("ethicsGateBlocked", ethicsGateBlocked);
        map.put("fundGatePassed", fundGatePassed);
        map.put("canSubmitFund", canSubmitFund);
        map.put("canStartProject", canStartProject);
        return map;
    }

    @Transactional(rollbackFor={Exception.class})
    public Map<String, Object> createProject(Map<String, Object> payload, String ip) {
        this.assertProjectSubmitPermission("project");
        ProjProject project = new ProjProject();
        this.fillProjectFromPayload(project, payload, true);
        this.applyEthicsGateByRequirement(project);
        project.setStatus("applying");
        project.setApplyDate(LocalDate.now());
        if (!StringUtils.hasText((String)project.getCode())) {
            project.setCode(this.generateTempCode());
        }
        String username = this.currentUsername();
        project.setCreatedBy(username);
        project.setUpdatedBy(username);
        ProjProject saved = this.projectRepository.save(project);
        if (this.isProjectNeedsEthics(saved)) {
            this.ensureEthicsApplicationForProject(saved, "create", payload);
        }
        this.systemLogService.recordOper("project", "create", "新增项目", Integer.valueOf(1), String.valueOf(payload), "{\"id\":" + saved.getId() + "}", ip);
        return this.toProjectDetailMap(saved);
    }

    @Transactional(rollbackFor={Exception.class})
    public Map<String, Object> saveProjectDraft(Map<String, Object> payload, String ip) {
        ProjProject project;
        this.assertProjectSubmitPermission("project draft");
        Long id = this.asLong(payload.get("id"));
        if (id != null) {
            project = this.projectRepository.findById(id).orElseGet(ProjProject::new);
            if (project.getId() != null) {
                this.assertProjectManagePermission(project);
            }
        } else {
            project = new ProjProject();
        }
        this.fillProjectFromPayload(project, payload, id == null);
        this.applyEthicsGateByRequirement(project);
        project.setStatus("draft");
        if (!StringUtils.hasText((String)project.getCode())) {
            project.setCode(this.generateTempCode());
        }
        if (project.getApplyDate() == null) {
            project.setApplyDate(LocalDate.now());
        }
        String username = this.currentUsername();
        if (!StringUtils.hasText((String)project.getCreatedBy())) {
            project.setCreatedBy(username);
        }
        project.setUpdatedBy(username);
        ProjProject saved = this.projectRepository.save(project);
        this.systemLogService.recordOper("project", "draft", "保存项目草稿", Integer.valueOf(1), String.valueOf(payload), "{\"id\":" + saved.getId() + "}", ip);
        return this.toProjectDetailMap(saved);
    }

    @Transactional(rollbackFor={Exception.class})
    public void deleteProjectDraft(Long id, String ip) {
        ProjProject project = this.getProjectOrThrow(id);
        this.assertProjectManagePermission(project);
        if (!"draft".equals(project.getStatus())) {
            throw new BizException(400, "只能删除草稿状态的项目");
        }
        this.projectRepository.delete(project);
        this.systemLogService.recordOper("project", "draft", "删除项目草稿", Integer.valueOf(1), "{\"id\":" + id + "}", "{}", ip);
    }

    @Transactional(rollbackFor={Exception.class})
    public Map<String, Object> updateProject(Long id, Map<String, Object> payload, String ip) {
        boolean shouldEnsureEthics;
        ProjProject project = this.getProjectOrThrow(id);
        this.assertProjectManagePermission(project);
        boolean needsEthicsBefore = this.isProjectNeedsEthics(project);
        boolean ethicsTrigger = this.isEthicsTriggerPayload(payload);
        this.fillProjectFromPayload(project, payload, false);
        this.applyEthicsGateByRequirement(project);
        String status = this.trimToNull(this.asString(payload.get("status")));
        if (StringUtils.hasText((String)status)) {
            project.setStatus(status);
        }
        if (!this.isProjectNeedsEthics(project) && ("ethics_pending".equals(project.getStatus()) || "suspended".equals(project.getStatus()))) {
            project.setStatus(this.isProjectFundGatePassed(project) ? "processing" : "pending");
        }
        project.setUpdatedBy(this.currentUsername());
        ProjProject saved = this.projectRepository.save(project);
        boolean needsEthicsNow = this.isProjectNeedsEthics(saved);
        boolean bl = shouldEnsureEthics = needsEthicsNow && (ethicsTrigger || !needsEthicsBefore);
        if (shouldEnsureEthics && !"draft".equals(saved.getStatus()) && !"terminated".equals(saved.getStatus())) {
            this.ensureEthicsApplicationForProject(saved, "change", payload);
        }
        this.systemLogService.recordOper("project", "update", "修改项目", Integer.valueOf(1), String.valueOf(payload), "{\"id\":" + saved.getId() + "}", ip);
        return this.toProjectDetailMap(saved);
    }

    @Transactional(rollbackFor={Exception.class})
    public void deleteProject(Long id, String ip) {
        ProjProject project = this.getProjectOrThrow(id);
        this.assertProjectManagePermission(project);
        if (!"terminated".equals(project.getStatus())) {
            throw new BizException(400, "Only terminated projects can be deleted");
        }
        this.cleanupRelatedModuleData(id);
        this.projectReviewRepository.deleteByProjectId(id);
        this.projectChangeRepository.deleteByProjectId(id);
        this.projectMidtermRepository.deleteByProjectId(id);
        this.projectFinishRepository.deleteByProjectId(id);
        this.projectReportRepository.deleteByProjectId(id);
        List<ProjProjectDocument> documents = this.projectDocumentRepository.findByProjectIdOrderByIdDesc(id);
        for (ProjProjectDocument doc : documents) {
            this.removeFileSilently(doc.getStoragePath());
        }
        this.projectDocumentRepository.deleteByProjectId(id);
        this.projectRepository.delete(project);
        this.systemLogService.recordOper("project", "delete", "删除项目", Integer.valueOf(1), "{\"id\":" + id + "}", "{}", ip);
    }

    @Transactional(rollbackFor={Exception.class})
    public void submitProject(Long id, String ip) {
        ProjProject project = this.getProjectOrThrow(id);
        this.assertProjectSubmitPermission("project");
        this.assertProjectManagePermission(project);
        project.setStatus("applying");
        this.applyEthicsGateByRequirement(project);
        if (project.getApplyDate() == null) {
            project.setApplyDate(LocalDate.now());
        }
        project.setUpdatedBy(this.currentUsername());
        ProjProject saved = this.projectRepository.save(project);
        if (this.isProjectNeedsEthics(saved)) {
            this.ensureEthicsApplicationForProject(saved, "create", Map.of("source", "project-submit"));
        }
        this.systemLogService.recordOper("project", "submit", "提交项目", Integer.valueOf(1), "{\"id\":" + id + "}", "{}", ip);
    }

    @Transactional(rollbackFor={Exception.class})
    public void reviewProject(Long id, Map<String, Object> payload, String ip) {
        this.assertProjectReviewPermission("project");
        ProjProject project = this.getProjectOrThrow(id);
        this.assertProjectReviewStagePermission(project);
        String reviewStage = this.defaultIfBlank(this.trimToNull(project.getStatus()), "draft");
        String result = this.trimToNull(this.asString(payload.get("result")));
        if (!StringUtils.hasText((String)result)) {
            throw new BizException(400, "Review result is required");
        }
        ProjProjectReview review = new ProjProjectReview();
        review.setProjectId(project.getId());
        review.setReviewStage(reviewStage);
        review.setReviewer(this.currentDisplayName());
        review.setReviewerRole(this.currentRole());
        review.setResult(result);
        review.setComment(this.asString(payload.get("comment")));
        review.setProjectCode(this.asString(payload.get("projectCode")));
        review.setApprovedBudget(this.asDecimal(payload.get("approvedBudget")));
        review.setReviseRequirement(this.asString(payload.get("reviseRequirement")));
        this.projectReviewRepository.save(review);
        if ("approved".equals(result)) {
            if ("applying".equals(reviewStage)) {
                project.setStatus("pending");
            } else if ("pending".equals(reviewStage)) {
                project.setStatus(this.resolvePostProjectReviewApprovedStatus(project));
                project.setApprovalDate(LocalDate.now());
                String approvedCode = this.trimToNull(this.asString(payload.get("projectCode")));
                if (StringUtils.hasText((String)approvedCode)) {
                    project.setCode(approvedCode);
                } else if (!StringUtils.hasText((String)project.getCode()) || project.getCode().startsWith("TMP")) {
                    project.setCode(this.generateFormalCode(project.getId()));
                }
                BigDecimal approvedBudget = this.asDecimal(payload.get("approvedBudget"));
                if (approvedBudget != null) {
                    project.setApprovedBudget(approvedBudget);
                    project.setBudget(approvedBudget);
                }
            } else {
                project.setStatus(this.resolvePostProjectReviewApprovedStatus(project));
            }
        } else if ("rejected".equals(result)) {
            project.setStatus("rejected");
        } else if ("revise".equals(result)) {
            project.setStatus("revise");
        }
        project.setUpdatedBy(this.currentUsername());
        ProjProject saved = this.projectRepository.save(project);
        if ("approved".equals(result) && "pending".equals(reviewStage) && this.isProjectNeedsEthics(saved) && !this.isProjectEthicsGatePassed(saved) && !this.hasExistingEthicsApplication(saved.getId())) {
            this.ensureEthicsApplicationForProject(saved, "create", payload);
        }
        this.systemLogService.recordOper("project", "review", "审核项目", Integer.valueOf(1), String.valueOf(payload), "{\"id\":" + id + "}", ip);
    }

    public List<Map<String, Object>> getProjectReviewHistory(Long projectId) {
        return this.projectReviewRepository.findByProjectIdOrderByCreatedAtAsc(projectId).stream().map(this::toReviewHistoryMap).toList();
    }

    public Map<String, Object> listProjectReview(Map<String, String> queryParams) {
        this.assertProjectReviewPermission("project");
        int page = this.parseInt(queryParams.get("page"), 1);
        int pageSize = this.parsePageSize(queryParams, 10);
        String projectName = this.trimToNull(queryParams.get("projectName"));
        String leader = this.trimToNull(queryParams.get("leader"));
        String status = this.trimToNull(queryParams.get("status"));
        String role = this.currentRole();
        Stream<ProjProject> stream = this.projectRepository.findAll(Sort.by((Sort.Direction)Sort.Direction.DESC, (String[])new String[]{"id"})).stream().filter(this::canReadProject);
        if ("department_head".equals(role)) {
            stream = stream.filter(project -> "applying".equals(this.resolveProjectStatus((ProjProject)project)));
        } else if ("research_manager".equals(role)) {
            stream = stream.filter(project -> "pending".equals(this.resolveProjectStatus((ProjProject)project)));
        }
        if (StringUtils.hasText((String)projectName)) {
            stream = stream.filter(project -> this.containsIgnoreCase(project.getName(), projectName));
        }
        if (StringUtils.hasText((String)leader)) {
            stream = stream.filter(project -> this.containsIgnoreCase(project.getLeader(), leader));
        }
        stream = StringUtils.hasText((String)status) ? stream.filter(project -> status.equals(this.resolveProjectStatus((ProjProject)project))) : stream.filter(this::isProjectInReviewQueue);
        List<ProjProject> filtered = stream.toList();
        List<Map<String, Object>> rows = this.slice(filtered, page, pageSize).stream().map(this::toProjectReviewRow).toList();
        LinkedHashMap<String, Object> result = new LinkedHashMap<String, Object>();
        result.put("list", rows);
        result.put("total", filtered.size());
        return result;
    }

    public Map<String, Object> listPendingReview(Map<String, String> queryParams) {
        return this.listProjectReview(queryParams);
    }

    @Transactional(rollbackFor={Exception.class})
    public void batchReviewProjects(Map<String, Object> payload, String ip) {
        List<Long> ids = this.asLongList(payload.get("ids"));
        if (ids.isEmpty()) {
            throw new BizException(400, "Project ids are required");
        }
        for (Long id : ids) {
            this.reviewProject(id, payload, ip);
        }
    }

    @Transactional(rollbackFor={Exception.class})
    public Map<String, Object> createProjectChange(Map<String, Object> payload, String ip) {
        this.assertProjectSubmitPermission("project change");
        Long projectId = this.asLong(payload.get("projectId"));
        if (projectId == null) {
            throw new BizException(400, "projectId is required");
        }
        ProjProject project = this.getProjectOrThrow(projectId);
        this.assertProjectSubmitAllowed(project, "project change");
        ProjProjectChange change = new ProjProjectChange();
        change.setProjectId(projectId);
        change.setChangeType(this.requiredText(payload.get("changeType"), "changeType is required"));
        change.setApplicant(this.currentDisplayName());
        change.setReason(this.asString(payload.get("reason")));
        change.setImpact(this.asString(payload.get("impact")));
        change.setDetailJson(this.writeJson(payload));
        change.setStatus("pending");
        ProjProjectChange saved = this.projectChangeRepository.save(change);
        if ("processing".equals(project.getStatus())) {
            project.setStatus("processing");
            project.setUpdatedBy(this.currentUsername());
            this.projectRepository.save(project);
        }
        this.systemLogService.recordOper("project", "change-create", "新增项目变更", Integer.valueOf(1), String.valueOf(payload), "{\"id\":" + saved.getId() + "}", ip);
        return this.toChangeMap(saved, project);
    }

    public List<Map<String, Object>> getProjectChangeList(Long projectId) {
        ProjProject project = this.getProjectOrThrow(projectId);
        return this.projectChangeRepository.findByProjectIdOrderByIdDesc(projectId).stream().map(change -> this.toChangeMap((ProjProjectChange)change, project)).toList();
    }

    public Map<String, Object> getProjectChangeDetail(Long id) {
        ProjProjectChange change = this.projectChangeRepository.findById(id).orElseThrow(() -> new BizException(404, "Project change not found"));
        ProjProject project = this.getProjectOrThrow(change.getProjectId());
        return this.toChangeMap(change, project);
    }

    @Transactional(rollbackFor={Exception.class})
    public void reviewProjectChange(Long id, Map<String, Object> payload, String ip) {
        this.assertProjectReviewPermission("project change");
        ProjProjectChange change = this.projectChangeRepository.findById(id).orElseThrow(() -> new BizException(404, "Project change not found"));
        ProjProject project = this.getProjectOrThrow(change.getProjectId());
        String result = this.trimToNull(this.asString(payload.get("result")));
        if (!StringUtils.hasText((String)result)) {
            result = this.trimToNull(this.asString(payload.get("status")));
        }
        if (!StringUtils.hasText((String)result)) {
            throw new BizException(400, "Review result is required");
        }
        if (!PROJECT_CHANGE_REVIEW_RESULTS.contains(result)) {
            throw new BizException(400, "Invalid review result");
        }
        if (!("pending".equals(change.getStatus()) || "reviewing".equals(change.getStatus()) || "revise".equals(change.getStatus()))) {
            throw new BizException(400, "Current change record is not in reviewable status");
        }
        change.setStatus(result);
        change.setReviewComment(this.asString(payload.get("comment")));
        change.setReviewer(this.currentDisplayName());
        change.setReviewTime(LocalDateTime.now());
        this.projectChangeRepository.save(change);
        if ("approved".equals(result)) {
            this.applyApprovedChangeToProject(change, project);
            project.setUpdatedBy(this.currentUsername());
            this.projectRepository.save(project);
        }
        this.systemLogService.recordOper("project", "change-review", "审核项目变更", Integer.valueOf(1), String.valueOf(payload), "{\"id\":" + id + "}", ip);
    }

    public Map<String, Object> listProjectChangeApprovals(Map<String, String> queryParams) {
        this.assertProjectReviewPermission("project change");
        int page = this.parseInt(queryParams.get("page"), 1);
        int pageSize = this.parsePageSize(queryParams, 10);
        String projectName = this.trimToNull(queryParams.get("projectName"));
        String changeType = this.trimToNull(queryParams.get("changeType"));
        String status = this.trimToNull(queryParams.get("status"));
        Map<Long, ProjProject> projectMap = this.projectRepository.findAll().stream().filter(this::canReadProject).collect(Collectors.toMap(ProjProject::getId, project -> project));
        Stream<ProjProjectChange> stream = this.projectChangeRepository.findAll(Sort.by((Sort.Direction)Sort.Direction.DESC, (String[])new String[]{"id"})).stream();
        if (StringUtils.hasText((String)changeType)) {
            stream = stream.filter(change -> changeType.equals(change.getChangeType()));
        }
        if (StringUtils.hasText((String)status)) {
            stream = stream.filter(change -> status.equals(change.getStatus()));
        }
        if (StringUtils.hasText((String)projectName)) {
            stream = stream.filter(change -> {
                ProjProject project = (ProjProject)projectMap.get(change.getProjectId());
                return project != null && this.containsIgnoreCase(project.getName(), projectName);
            });
        }
        List<ProjProjectChange> filtered = stream.toList();
        List<Map<String, Object>> rows = this.slice(filtered, page, pageSize).stream().map(change -> this.toChangeMap(change, projectMap.get(change.getProjectId()))).toList();
        LinkedHashMap<String, Object> result = new LinkedHashMap<String, Object>();
        result.put("list", rows);
        result.put("total", filtered.size());
        return result;
    }

    @Transactional(rollbackFor={Exception.class})
    public Map<String, Object> createMidtermCheck(Map<String, Object> payload, String ip) {
        this.assertProjectSubmitPermission("midterm check");
        Long projectId = this.asLong(payload.get("projectId"));
        if (projectId == null) {
            throw new BizException(400, "projectId is required");
        }
        ProjProject project = this.getProjectOrThrow(projectId);
        this.assertProjectSubmitAllowed(project, "midterm check");
        ProjProjectMidterm midterm = new ProjProjectMidterm();
        midterm.setProjectId(projectId);
        midterm.setCheckDate(this.asLocalDate(payload.get("checkDate")));
        if (midterm.getCheckDate() == null) {
            midterm.setCheckDate(LocalDate.now());
        }
        midterm.setProgress(Integer.valueOf(this.asInt(payload.get("progress"), project.getProgress() == null ? 0 : project.getProgress())));
        midterm.setProgressStatus(this.asString(payload.get("progressStatus")));
        midterm.setWorkSummary(this.asString(payload.get("workSummary")));
        midterm.setAchievements(this.asString(payload.get("achievements")));
        midterm.setProblems(this.asString(payload.get("problems")));
        midterm.setSolutions(this.asString(payload.get("solutions")));
        midterm.setReceivedFunds(this.asDecimal(payload.get("receivedFunds")));
        midterm.setSpentFunds(this.asDecimal(payload.get("spentFunds")));
        midterm.setFundDetailsJson(this.writeJson(payload.get("fundDetails")));
        midterm.setFundUsageNote(this.asString(payload.get("fundUsageNote")));
        midterm.setFuturePlan(this.asString(payload.get("futurePlan")));
        midterm.setExpectedCompletionDate(this.asLocalDate(payload.get("expectedCompletionDate")));
        midterm.setNeedExtension(this.asBoolean(payload.get("needExtension")));
        midterm.setExtensionReason(this.asString(payload.get("extensionReason")));
        midterm.setReportFileJson(this.writeJson(payload.get("reportFile")));
        midterm.setAttachmentsJson(this.writeJson(payload.get("attachments")));
        midterm.setRemark(this.asString(payload.get("remark")));
        midterm.setPayloadJson(this.writeJson(payload));
        midterm.setStatus("pending");
        midterm.setCreatedBy(this.currentDisplayName());
        ProjProjectMidterm saved = (ProjProjectMidterm)this.projectMidtermRepository.save(midterm);
        if (saved.getProgress() != null) {
            project.setProgress(saved.getProgress());
        }
        if (StringUtils.hasText((String)saved.getProgressStatus())) {
            project.setProgressStatus(saved.getProgressStatus());
        }
        this.syncMidtermFundData(project, saved);
        if (!"finishing".equals(project.getStatus()) && !"completed".equals(project.getStatus())) {
            project.setStatus("midterm");
        }
        project.setUpdatedBy(this.currentUsername());
        this.projectRepository.save(project);
        this.systemLogService.recordOper("project", "midterm-create", "新增中期检查", Integer.valueOf(1), String.valueOf(payload), "{\"id\":" + saved.getId() + "}", ip);
        return this.toMidtermMap(saved, project);
    }

    public List<Map<String, Object>> getMidtermCheckList(Long projectId) {
        ProjProject project = this.getProjectOrThrow(projectId);
        return this.projectMidtermRepository.findByProjectIdOrderByIdDesc(projectId).stream().map(midterm -> this.toMidtermMap((ProjProjectMidterm)midterm, project)).toList();
    }

    public Map<String, Object> getMidtermCheckDetail(Long id) {
        ProjProjectMidterm midterm = this.projectMidtermRepository.findById(id).orElseThrow(() -> new BizException(404, "Midterm record not found"));
        return this.toMidtermMap(midterm, this.getProjectOrThrow(midterm.getProjectId()));
    }

    @Transactional(rollbackFor={Exception.class})
    public void reviewMidtermCheck(Long id, Map<String, Object> payload, String ip) {
        this.assertProjectReviewPermission("midterm check");
        ProjProjectMidterm midterm = this.projectMidtermRepository.findById(id).orElseThrow(() -> new BizException(404, "Midterm record not found"));
        ProjProject project = this.getProjectOrThrow(midterm.getProjectId());
        String result = this.trimToNull(this.asString(payload.get("result")));
        if (!StringUtils.hasText((String)result)) {
            result = this.trimToNull(this.asString(payload.get("status")));
        }
        if (!StringUtils.hasText((String)result)) {
            throw new BizException(400, "Review result is required");
        }
        if (!MIDTERM_REVIEW_RESULTS.contains(result)) {
            throw new BizException(400, "Invalid review result");
        }
        if (!("pending".equals(midterm.getStatus()) || "reviewing".equals(midterm.getStatus()) || "revise".equals(midterm.getStatus()))) {
            throw new BizException(400, "Current midterm record is not in reviewable status");
        }
        midterm.setStatus(result);
        midterm.setProgressEval(this.asString(payload.get("progressEval")));
        midterm.setReviewComment(this.asString(payload.get("comment")));
        midterm.setReviewer(this.currentDisplayName());
        midterm.setReviewTime(LocalDateTime.now());
        this.projectMidtermRepository.save(midterm);
        if ("approved".equals(result)) {
            project.setStatus("processing");
        } else {
            project.setStatus("midterm");
        }
        if (StringUtils.hasText((String)midterm.getProgressEval())) {
            project.setProgressStatus(midterm.getProgressEval());
        }
        if (midterm.getProgress() != null) {
            project.setProgress(midterm.getProgress());
        }
        project.setUpdatedBy(this.currentUsername());
        this.projectRepository.save(project);
        this.systemLogService.recordOper("project", "midterm-review", "审核中期检查", Integer.valueOf(1), String.valueOf(payload), "{\"id\":" + id + "}", ip);
    }

    public Map<String, Object> listMidtermChecks(Map<String, String> queryParams) {
        this.assertProjectReviewPermission("midterm check");
        int page = this.parseInt(queryParams.get("page"), 1);
        int pageSize = this.parsePageSize(queryParams, 10);
        String projectName = this.trimToNull(queryParams.get("projectName"));
        String leader = this.trimToNull(queryParams.get("leader"));
        String status = this.trimToNull(queryParams.get("status"));
        Map<Long, ProjProject> projectMap = this.projectRepository.findAll().stream().filter(this::canReadProject).collect(Collectors.toMap(ProjProject::getId, item -> item));
        ArrayList<Map<String, Object>> rows = new ArrayList<Map<String, Object>>();
        for (ProjProjectMidterm latest : this.projectMidtermRepository.findAll(Sort.by((Sort.Direction)Sort.Direction.DESC, (String[])new String[]{"id"}))) {
            ProjProject project = projectMap.get(latest.getProjectId());
            if (project == null) continue;
            String rowStatus = this.defaultIfBlank(latest.getStatus(), "pending");
            if (this.notMatchProjectName(project, projectName) || this.notMatchLeader(project, leader) || this.notMatchStatus(status, rowStatus)) continue;
            LinkedHashMap<String, Object> row = new LinkedHashMap<String, Object>();
            row.put("id", latest.getId());
            row.put("recordId", latest.getId());
            row.put("projectId", project.getId());
            row.put("projectCode", project.getCode());
            row.put("projectName", project.getName());
            row.put("leader", project.getLeader());
            row.put("department", project.getDepartment());
            row.put("progress", latest.getProgress() != null ? latest.getProgress().intValue() : this.defaultInt(project.getProgress(), 0));
            row.put("checkDate", latest.getCheckDate());
            row.put("status", rowStatus);
            rows.add(row);
        }
        List<Map<String, Object>> pageRows = this.slice(rows, page, pageSize);
        LinkedHashMap<String, Object> result = new LinkedHashMap<String, Object>();
        result.put("list", pageRows);
        result.put("total", rows.size());
        return result;
    }

    @Transactional(rollbackFor={Exception.class})
    public Map<String, Object> createProjectFinish(Map<String, Object> payload, String ip) {
        this.assertProjectSubmitPermission("project finish");
        Long projectId = this.asLong(payload.get("projectId"));
        if (projectId == null) {
            throw new BizException(400, "projectId is required");
        }
        ProjProject project = this.getProjectOrThrow(projectId);
        this.assertProjectSubmitAllowed(project, "project finish");
        ProjProjectFinish finish = new ProjProjectFinish();
        finish.setProjectId(projectId);
        finish.setSubmitDate(LocalDate.now());
        finish.setActualEndDate(this.asLocalDate(payload.get("actualEndDate")));
        finish.setObjectiveCompletion(this.asString(payload.get("objectiveCompletion")));
        finish.setAchievements(this.extractAchievements(payload));
        finish.setBudget(this.asDecimal(payload.get("totalReceived")));
        finish.setSpent(this.asDecimal(payload.get("totalSpent")));
        finish.setPayloadJson(this.writeJson(payload));
        finish.setStatus("pending");
        finish.setCreatedBy(this.currentDisplayName());
        ProjProjectFinish saved = this.projectFinishRepository.save(finish);
        project.setStatus("finishing");
        if (saved.getSpent() != null) {
            project.setSpent(saved.getSpent());
        }
        if (saved.getBudget() != null) {
            project.setReceived(saved.getBudget());
        }
        project.setUpdatedBy(this.currentUsername());
        this.projectRepository.save(project);
        this.systemLogService.recordOper("project", "finish-create", "新增结题申请", Integer.valueOf(1), String.valueOf(payload), "{\"id\":" + saved.getId() + "}", ip);
        return this.toFinishMap(saved, project);
    }

    public Map<String, Object> getProjectFinishDetail(Long id) {
        ProjProjectFinish finish = this.projectFinishRepository.findById(id).or(() -> this.projectFinishRepository.findTopByProjectIdOrderByIdDesc(id)).orElseThrow(() -> new BizException(404, "Finish record not found"));
        return this.toFinishMap(finish, this.getProjectOrThrow(finish.getProjectId()));
    }

    @Transactional(rollbackFor={Exception.class})
    public void reviewProjectFinish(Long id, Map<String, Object> payload, String ip) {
        this.assertProjectReviewPermission("project finish");
        ProjProjectFinish finish = this.projectFinishRepository.findById(id).orElseThrow(() -> new BizException(404, "Finish record not found"));
        ProjProject project = this.getProjectOrThrow(finish.getProjectId());
        String status = this.trimToNull(this.asString(payload.get("status")));
        if (!StringUtils.hasText((String)status)) {
            status = this.trimToNull(this.asString(payload.get("result")));
        }
        if (!StringUtils.hasText((String)status)) {
            throw new BizException(400, "Review status is required");
        }
        if (!FINISH_REVIEW_RESULTS.contains(status)) {
            throw new BizException(400, "Invalid review status");
        }
        if (!("pending".equals(finish.getStatus()) || "reviewing".equals(finish.getStatus()) || "revise".equals(finish.getStatus()))) {
            throw new BizException(400, "Current finish record is not in reviewable status");
        }
        finish.setStatus(status);
        finish.setScore(Integer.valueOf(this.asInt(payload.get("score"), finish.getScore() == null ? 0 : finish.getScore())));
        finish.setReviewComment(this.asString(payload.get("comment")));
        finish.setAchievementEval(this.asString(payload.get("achievementEval")));
        finish.setReviewer(this.currentDisplayName());
        finish.setReviewTime(LocalDateTime.now());
        this.projectFinishRepository.save(finish);
        if ("approved".equals(status)) {
            project.setStatus("completed");
            project.setProgress(Integer.valueOf(100));
        } else {
            project.setStatus("processing");
        }
        if (finish.getSpent() != null) {
            project.setSpent(finish.getSpent());
        }
        project.setUpdatedBy(this.currentUsername());
        this.projectRepository.save(project);
        this.systemLogService.recordOper("project", "finish-review", "审核结题申请", Integer.valueOf(1), String.valueOf(payload), "{\"id\":" + id + "}", ip);
    }

    public Map<String, Object> listProjectFinish(Map<String, String> queryParams) {
        this.assertProjectReviewPermission("project finish");
        int page = this.parseInt(queryParams.get("page"), 1);
        int pageSize = this.parsePageSize(queryParams, 10);
        String projectName = this.trimToNull(queryParams.get("projectName"));
        String status = this.trimToNull(queryParams.get("status"));
        Map<Long, ProjProject> projectMap = this.projectRepository.findAll().stream().filter(this::canReadProject).collect(Collectors.toMap(ProjProject::getId, item -> item));
        ArrayList<Map<String, Object>> rows = new ArrayList<Map<String, Object>>();
        for (ProjProjectFinish latest : this.projectFinishRepository.findAll(Sort.by((Sort.Direction)Sort.Direction.DESC, (String[])new String[]{"id"}))) {
            ProjProject project = projectMap.get(latest.getProjectId());
            if (project == null) continue;
            String rowStatus = this.defaultIfBlank(latest.getStatus(), "pending");
            if (this.notMatchProjectName(project, projectName) || this.notMatchStatus(status, rowStatus)) continue;
            LinkedHashMap<String, Object> row = new LinkedHashMap<String, Object>();
            row.put("id", latest.getId());
            row.put("recordId", latest.getId());
            row.put("projectId", project.getId());
            row.put("projectCode", project.getCode());
            row.put("projectName", project.getName());
            row.put("leader", project.getLeader());
            row.put("department", project.getDepartment());
            row.put("submitDate", latest.getSubmitDate());
            row.put("status", rowStatus);
            row.put("objectiveCompletion", latest.getObjectiveCompletion());
            row.put("achievements", latest.getAchievements());
            row.put("budget", latest.getBudget() != null ? latest.getBudget() : project.getBudget());
            row.put("spent", latest.getSpent() != null ? latest.getSpent() : project.getSpent());
            row.put("reviewComment", latest.getReviewComment());
            rows.add(row);
        }
        List<Map<String, Object>> pageRows = this.slice(rows, page, pageSize);
        LinkedHashMap<String, Object> result = new LinkedHashMap<String, Object>();
        result.put("list", pageRows);
        result.put("total", rows.size());
        return result;
    }

    @Transactional(rollbackFor={Exception.class})
    public void terminateProject(Long projectId, Map<String, Object> payload, String ip) {
        ProjProject project = this.getProjectOrThrow(projectId);
        this.assertProjectManagePermission(project);
        project.setStatus("terminated");
        if (payload != null && payload.containsKey("reason")) {
            project.setRemark(this.asString(payload.get("reason")));
        }
        project.setUpdatedBy(this.currentUsername());
        this.projectRepository.save(project);
        this.systemLogService.recordOper("project", "terminate", "终止项目", Integer.valueOf(1), String.valueOf(payload), "{\"id\":" + projectId + "}", ip);
    }

    public List<Map<String, Object>> getProjectReports(Long projectId) {
        this.getProjectOrThrow(projectId);
        return this.projectReportRepository.findByProjectIdOrderByIdDesc(projectId).stream().map(this::toReportMap).toList();
    }

    @Transactional(rollbackFor={Exception.class})
    public Map<String, Object> createProjectReport(Map<String, Object> payload, String ip) {
        this.assertReportSubmitPermission();
        Long projectId = this.asLong(payload.get("projectId"));
        if (projectId == null) {
            throw new BizException(400, "projectId is required");
        }
        ProjProject project = this.getProjectOrThrow(projectId);
        this.assertReportSubmitAllowedProject(project);
        ProjProjectReport report = new ProjProjectReport();
        report.setProjectId(projectId);
        report.setTitle(this.requiredText(payload.get("title"), "title is required"));
        report.setReportDate(this.asLocalDate(payload.get("reportDate")));
        report.setSubmitter(this.currentDisplayName());
        report.setStatus(this.normalizeReportEditableStatus(payload.get("status"), "draft"));
        report.setContent(this.asString(payload.get("content")));
        report.setPayloadJson(this.writeJson(this.buildReportPayload(payload, null)));
        ProjProjectReport saved = this.projectReportRepository.save(report);
        this.systemLogService.recordOper("project", "report-create", "新增项目报告", Integer.valueOf(1), String.valueOf(payload), "{\"id\":" + saved.getId() + "}", ip);
        return this.toReportMap(saved);
    }

    public Map<String, Object> getProjectReportDetail(Long id) {
        ProjProjectReport report = this.projectReportRepository.findById(id).orElseThrow(() -> new BizException(404, "Project report not found"));
        return this.toReportMap(report);
    }

    @Transactional(rollbackFor={Exception.class})
    public Map<String, Object> updateProjectReport(Long id, Map<String, Object> payload, String ip) {
        this.assertReportSubmitPermission();
        ProjProjectReport report = this.projectReportRepository.findById(id).orElseThrow(() -> new BizException(404, "Project report not found"));
        this.assertReportEditable(report);
        this.assertReportSubmitAllowedProject(this.getProjectOrThrow(report.getProjectId()));
        if (payload.containsKey("title")) {
            report.setTitle(this.requiredText(payload.get("title"), "title is required"));
        }
        if (payload.containsKey("reportDate")) {
            report.setReportDate(this.asLocalDate(payload.get("reportDate")));
        }
        if (payload.containsKey("status")) {
            report.setStatus(this.normalizeReportEditableStatus(payload.get("status"), report.getStatus()));
        }
        if (payload.containsKey("content")) {
            report.setContent(this.asString(payload.get("content")));
        }
        report.setPayloadJson(this.writeJson(this.buildReportPayload(payload, report.getPayloadJson())));
        ProjProjectReport saved = this.projectReportRepository.save(report);
        this.systemLogService.recordOper("project", "report-update", "修改项目报告", Integer.valueOf(1), String.valueOf(payload), "{\"id\":" + saved.getId() + "}", ip);
        return this.toReportMap(saved);
    }

    @Transactional(rollbackFor={Exception.class})
    public void submitProjectReport(Long id, String ip) {
        this.assertReportSubmitPermission();
        ProjProjectReport report = this.projectReportRepository.findById(id).orElseThrow(() -> new BizException(404, "Project report not found"));
        this.assertReportEditable(report);
        this.assertReportSubmitAllowedProject(this.getProjectOrThrow(report.getProjectId()));
        report.setStatus("pending");
        Map<String, Object> detail = this.readAnyToMap(report.getPayloadJson());
        detail.put("submittedBy", this.currentDisplayName());
        detail.put("submittedRole", this.currentRole());
        detail.put("submittedAt", LocalDateTime.now().toString().replace('T', ' '));
        report.setPayloadJson(this.writeJson(detail));
        this.projectReportRepository.save(report);
        this.systemLogService.recordOper("project", "report-submit", "提交项目报告", Integer.valueOf(1), "{\"id\":" + id + "}", "{}", ip);
    }

    public Map<String, Object> listProjectReportReview(Map<String, String> queryParams) {
        this.assertReportReviewPermission();
        int page = this.parseInt(queryParams.get("page"), 1);
        int pageSize = this.parsePageSize(queryParams, 10);
        String projectName = this.trimToNull(queryParams.get("projectName"));
        String leader = this.trimToNull(queryParams.get("leader"));
        String status = this.trimToNull(queryParams.get("status"));
        String submitter = this.trimToNull(queryParams.get("submitter"));
        List<ProjProjectReport> reports = this.projectReportRepository.findAll(Sort.by((Sort.Direction)Sort.Direction.DESC, (String[])new String[]{"id"}));
        Map<Long, ProjProject> projectMap = this.projectRepository.findAllById(reports.stream().map(ProjProjectReport::getProjectId).distinct().toList()).stream().filter(this::canReadProject).collect(Collectors.toMap(ProjProject::getId, project -> project));
        ArrayList<Map<String, Object>> rows = new ArrayList<Map<String, Object>>();
        for (ProjProjectReport report : reports) {
            ProjProject project2 = projectMap.get(report.getProjectId());
            if (project2 == null) continue;
            String rowStatus = this.defaultIfBlank(report.getStatus(), "draft");
            if (!StringUtils.hasText((String)status) ? !"pending".equals(rowStatus) : !status.equals(rowStatus)) continue;
            if (this.notMatchProjectName(project2, projectName) || this.notMatchLeader(project2, leader) || StringUtils.hasText((String)submitter) && !this.containsIgnoreCase(report.getSubmitter(), submitter)) continue;
            Map<String, Object> detail = this.readAnyToMap(report.getPayloadJson());
            LinkedHashMap<String, Object> row = new LinkedHashMap<String, Object>();
            row.put("id", report.getId());
            row.put("projectId", project2.getId());
            row.put("projectCode", project2.getCode());
            row.put("projectName", project2.getName());
            row.put("leader", project2.getLeader());
            row.put("department", project2.getDepartment());
            row.put("title", report.getTitle());
            row.put("reportDate", report.getReportDate());
            row.put("submitter", report.getSubmitter());
            row.put("status", rowStatus);
            row.put("content", report.getContent());
            row.put("reviewComment", this.asString(detail.get("reviewComment")));
            row.put("reviewer", this.asString(detail.get("reviewer")));
            row.put("reviewerRole", this.asString(detail.get("reviewerRole")));
            row.put("reviewTime", this.asString(detail.get("reviewTime")));
            rows.add(row);
        }
        LinkedHashMap<String, Object> result = new LinkedHashMap<String, Object>();
        result.put("list", this.slice(rows, page, pageSize));
        result.put("total", rows.size());
        return result;
    }

    @Transactional(rollbackFor={Exception.class})
    public void reviewProjectReport(Long id, Map<String, Object> payload, String ip) {
        this.assertReportReviewPermission();
        ProjProjectReport report = this.projectReportRepository.findById(id).orElseThrow(() -> new BizException(404, "Project report not found"));
        if (!"pending".equals(this.defaultIfBlank(report.getStatus(), "draft"))) {
            throw new BizException(400, "Only pending report can be reviewed");
        }
        String result = this.trimToNull(this.asString(payload.get("result")));
        if (!StringUtils.hasText((String)result)) {
            result = this.trimToNull(this.asString(payload.get("status")));
        }
        if (!StringUtils.hasText((String)result) || !REPORT_REVIEW_RESULTS.contains(result)) {
            throw new BizException(400, "Review result must be approved/rejected/revise");
        }
        report.setStatus(result);
        Map<String, Object> detail = this.readAnyToMap(report.getPayloadJson());
        detail.put("reviewResult", result);
        detail.put("reviewComment", this.asString(payload.get("comment")));
        detail.put("reviewer", this.currentDisplayName());
        detail.put("reviewerRole", this.currentRole());
        detail.put("reviewTime", LocalDateTime.now().toString().replace('T', ' '));
        report.setPayloadJson(this.writeJson(detail));
        this.projectReportRepository.save(report);
        this.systemLogService.recordOper("project", "report-review", "审核项目报告", Integer.valueOf(1), String.valueOf(payload), "{\"id\":" + id + "}", ip);
    }

    public List<Map<String, Object>> getProjectDocuments(Long projectId) {
        this.getProjectOrThrow(projectId);
        return this.projectDocumentRepository.findByProjectIdOrderByIdDesc(projectId).stream().map(this::toDocumentMap).toList();
    }

    @Transactional(rollbackFor={Exception.class})
    public Map<String, Object> uploadProjectDocument(MultipartFile file, Long projectId, String type, String ip) {
        if (projectId == null) {
            throw new BizException(400, "projectId is required");
        }
        if (file == null || file.isEmpty()) {
            throw new BizException(400, "File is required");
        }
        this.getProjectOrThrow(projectId);
        Path root = this.resolveStorageRoot();
        Path projectDir = root.resolve(String.valueOf(projectId));
        try {
            Files.createDirectories(projectDir, new FileAttribute[0]);
            String originalName = StringUtils.hasText((String)file.getOriginalFilename()) ? file.getOriginalFilename() : "file.bin";
            String targetName = UUID.randomUUID().toString().replace("-", "") + "_" + originalName;
            Path targetPath = projectDir.resolve(targetName);
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
            ProjProjectDocument document = new ProjProjectDocument();
            document.setProjectId(projectId);
            document.setName(originalName);
            document.setType(StringUtils.hasText((String)type) ? type : this.resolveFileType(originalName));
            document.setFileSize(Long.valueOf(file.getSize()));
            document.setStoragePath(targetPath.toString());
            document.setUploader(this.currentDisplayName());
            document.setUploadDate(LocalDateTime.now());
            ProjProjectDocument saved = this.projectDocumentRepository.save(document);
            this.systemLogService.recordOper("project", "doc-upload", "上传项目文档", Integer.valueOf(1), "{\"projectId\":" + projectId + ",\"name\":\"" + originalName + "\"}", "{\"id\":" + saved.getId() + "}", ip);
            return this.toDocumentMap(saved);
        }
        catch (IOException ex) {
            throw new BizException(500, "Failed to store file");
        }
    }

    @Transactional(rollbackFor={Exception.class})
    public void deleteProjectDocument(Long id, String ip) {
        ProjProjectDocument document = this.projectDocumentRepository.findById(id).orElseThrow(() -> new BizException(404, "Document not found"));
        this.removeFileSilently(document.getStoragePath());
        this.projectDocumentRepository.delete(document);
        this.systemLogService.recordOper("project", "doc-delete", "删除项目文档", Integer.valueOf(1), "{\"id\":" + id + "}", "{}", ip);
    }

    public Resource downloadProjectDocument(Long id) {
        ProjProjectDocument document = this.projectDocumentRepository.findById(id).orElseThrow(() -> new BizException(404, "Document not found"));
        FileSystemResource resource = new FileSystemResource(document.getStoragePath());
        if (!resource.exists() || !resource.isReadable()) {
            throw new BizException(404, "File not found");
        }
        return resource;
    }

    public Map<String, Object> getProjectStatistics(Map<String, String> queryParams) {
        String keyword = this.trimToNull(queryParams.get("keyword"));
        String status = this.trimToNull(queryParams.get("status"));
        String department = this.trimToNull(queryParams.get("department"));
        String type = this.trimToNull(queryParams.get("type"));
        Stream<ProjProject> stream = this.projectRepository.findAll(Sort.by((Sort.Direction)Sort.Direction.DESC, (String[])new String[]{"id"})).stream().filter(this::canReadProject);
        if (StringUtils.hasText((String)keyword)) {
            stream = stream.filter(project -> this.containsIgnoreCase(project.getName(), keyword) || this.containsIgnoreCase(project.getCode(), keyword));
        }
        stream = StringUtils.hasText((String)status) ? stream.filter(project -> status.equals(this.resolveProjectStatus((ProjProject)project))) : stream;
        if (StringUtils.hasText((String)department)) {
            stream = stream.filter(project -> department.equals(project.getDepartment()));
        }
        if (StringUtils.hasText((String)type)) {
            stream = stream.filter(project -> type.equals(project.getType()));
        }
        List<ProjProject> projects = stream.toList();
        Map<String, Long> counter = projects.stream().collect(Collectors.groupingBy(this::resolveProjectStatus, Collectors.counting()));
        LinkedHashMap<String, Object> result = new LinkedHashMap<String, Object>();
        result.put("total", projects.size());
        result.put("draft", counter.getOrDefault("draft", 0L));
        result.put("applying", counter.getOrDefault("applying", 0L));
        result.put("pending", counter.getOrDefault("pending", 0L));
        result.put("ethics_pending", counter.getOrDefault("ethics_pending", 0L));
        result.put("processing", counter.getOrDefault("processing", 0L));
        result.put("midterm", counter.getOrDefault("midterm", 0L));
        result.put("finishing", counter.getOrDefault("finishing", 0L));
        result.put("suspended", counter.getOrDefault("suspended", 0L));
        result.put("completed", counter.getOrDefault("completed", 0L));
        result.put("terminated", counter.getOrDefault("terminated", 0L));
        result.put("archived", counter.getOrDefault("archived", 0L));
        return result;
    }

    public List<Map<String, Object>> exportProjectList(Map<String, String> queryParams) {
        String keyword = this.trimToNull(queryParams.get("keyword"));
        String status = this.trimToNull(queryParams.get("status"));
        String department = this.trimToNull(queryParams.get("department"));
        String type = this.trimToNull(queryParams.get("type"));
        Stream<ProjProject> stream = this.projectRepository.findAll(Sort.by(Sort.Direction.DESC, "id"))
                .stream()
                .filter(this::canReadProject);
        if (StringUtils.hasText(keyword)) {
            stream = stream.filter(project -> this.containsIgnoreCase(project.getName(), keyword)
                    || this.containsIgnoreCase(project.getCode(), keyword));
        }
        if (StringUtils.hasText(status)) {
            stream = stream.filter(project -> status.equals(this.resolveProjectStatus(project)));
        }
        if (StringUtils.hasText(department)) {
            stream = stream.filter(project -> department.equals(project.getDepartment()));
        }
        if (StringUtils.hasText(type)) {
            stream = stream.filter(project -> type.equals(project.getType()));
        }
        return stream.map(this::toProjectExportRow).toList();
    }

    private Map<String, Object> toProjectExportRow(ProjProject project) {
        String resolvedStatus = this.resolveProjectStatus(project);
        LinkedHashMap<String, Object> map = new LinkedHashMap<>();
        map.put("code", project.getCode());
        map.put("name", project.getName());
        map.put("type", project.getType());
        map.put("level", project.getLevel());
        map.put("source", project.getSource());
        map.put("department", project.getDepartment());
        map.put("leader", project.getLeader());
        map.put("phone", project.getPhone());
        map.put("email", project.getEmail());
        map.put("startDate", project.getStartDate());
        map.put("endDate", project.getEndDate());
        map.put("budget", this.defaultDecimal(project.getBudget()));
        map.put("status", resolvedStatus);
        map.put("progress", this.defaultInt(project.getProgress(), 0));
        return map;
    }

    public List<Map<String, Object>> getProjectTypes() {
        this.assertProjectReadPermission();
        return this.loadProjectDictOptions("project_type", this.defaultProjectTypeOptions());
    }

    public List<Map<String, Object>> getProjectLevels() {
        this.assertProjectReadPermission();
        return this.loadProjectDictOptions("project_level", this.defaultProjectLevelOptions());
    }

    public Map<String, Object> listProjectUsers(Map<String, String> queryParams) {
        this.assertProjectReadPermission();
        int page = this.parseInt(queryParams.get("page"), 1);
        int pageSize = this.parsePageSize(queryParams, 100);
        String keyword = this.trimToNull(queryParams.get("keyword"));
        String username = this.trimToNull(queryParams.get("username"));
        String name = this.trimToNull(queryParams.get("name"));
        String department = this.trimToNull(queryParams.get("department"));
        Integer status = this.parseNullableInt(queryParams.get("status"));
        List<SysDept> departmentDepts = this.sysDeptRepository.findByDeletedFalseOrderByParentIdAscSortAscIdAsc().stream().filter(this::isProjectSelectableDepartment).toList();
        Set departmentDeptIds = departmentDepts.stream().map(SysDept::getId).filter(Objects::nonNull).collect(Collectors.toSet());
        Set departmentDeptNames = departmentDepts.stream().map(SysDept::getName).filter(StringUtils::hasText).map(String::trim).collect(Collectors.toSet());
        List<SysUser> filtered = this.sysUserRepository.findAll(Sort.by((Sort.Order[])new Sort.Order[]{Sort.Order.asc((String)"name"), Sort.Order.asc((String)"id")})).stream().filter(user -> !Boolean.TRUE.equals(user.getDeleted())).filter(user -> "researcher".equals(this.trimToNull(user.getRole()))).filter(user -> this.isProjectSelectableUser((SysUser)user, departmentDeptIds, departmentDeptNames)).filter(user -> status == null || status.equals(user.getStatus())).filter(user -> !StringUtils.hasText((String)username) || this.containsIgnoreCase(user.getUsername(), username)).filter(user -> !StringUtils.hasText((String)name) || this.containsIgnoreCase(user.getName(), name)).filter(user -> !StringUtils.hasText((String)department) || this.containsIgnoreCase(user.getDepartment(), department)).filter(user -> !StringUtils.hasText((String)keyword) || this.containsIgnoreCase(user.getUsername(), keyword) || this.containsIgnoreCase(user.getName(), keyword) || this.containsIgnoreCase(user.getDepartment(), keyword)).toList();
        LinkedHashMap<String, Object> result = new LinkedHashMap<String, Object>();
        result.put("list", this.slice(filtered, page, pageSize).stream().map(this::toProjectUserMap).toList());
        result.put("total", filtered.size());
        result.put("page", page);
        result.put("pageSize", pageSize);
        return result;
    }

    public List<Map<String, Object>> getDepartmentList() {
        this.assertProjectReadPermission();
        return this.sysDeptRepository.findByDeletedFalseOrderByParentIdAscSortAscIdAsc().stream().filter(this::isProjectSelectableDepartment).map(dept -> {
            Map<String, Object> map = new LinkedHashMap<String, Object>();
            map.put("id", dept.getId());
            map.put("name", dept.getName());
            map.put("parentId", dept.getParentId());
            return map;
        }).toList();
    }

    public List<Map<String, Object>> getProjectMembers(Long projectId) {
        ProjProject project = this.getProjectOrThrow(projectId);
        return this.normalizeMembers(this.readListMap(project.getMembersJson()));
    }

    @Transactional(rollbackFor={Exception.class})
    public Map<String, Object> addProjectMember(Long projectId, Map<String, Object> payload, String ip) {
        ProjProject project = this.getProjectOrThrow(projectId);
        List<Map<String, Object>> members = this.normalizeMembers(this.readListMap(project.getMembersJson()));
        LinkedHashMap<String, Object> member = new LinkedHashMap<String, Object>();
        member.put("id", this.nextMemberId(members));
        member.put("name", this.requiredText(payload.get("name"), "Member name is required"));
        member.put("title", this.asString(payload.get("title")));
        member.put("role", this.asString(payload.get("role")));
        member.put("department", this.asString(payload.get("department")));
        member.put("status", this.defaultIfBlank(this.asString(payload.get("status")), "active"));
        member.put("joinDate", this.defaultIfBlank(this.asString(payload.get("joinDate")), LocalDate.now().toString()));
        members.add(member);
        project.setMembersJson(this.writeJson(members));
        project.setUpdatedBy(this.currentUsername());
        this.projectRepository.save(project);
        this.systemLogService.recordOper("project", "member-add", "添加项目成员", Integer.valueOf(1), "{\"projectId\":" + projectId + "}", this.writeJson(member), ip);
        return member;
    }

    @Transactional(rollbackFor={Exception.class})
    public void removeProjectMember(Long projectId, Long memberId, String ip) {
        ProjProject project = this.getProjectOrThrow(projectId);
        List<Map<String, Object>> members = this.normalizeMembers(this.readListMap(project.getMembersJson()));
        boolean removed = members.removeIf(member -> memberId.equals(this.asLong(member.get("id"))));
        if (!removed) {
            throw new BizException(404, "Member not found");
        }
        project.setMembersJson(this.writeJson(members));
        project.setUpdatedBy(this.currentUsername());
        this.projectRepository.save(project);
        this.systemLogService.recordOper("project", "member-remove", "移除项目成员", Integer.valueOf(1), "{\"projectId\":" + projectId + ",\"memberId\":" + memberId + "}", "{}", ip);
    }

    public List<Map<String, Object>> getProjectTimeline(Long projectId) {
        String status;
        ProjProject project = this.getProjectOrThrow(projectId);
        ArrayList<Map<String, Object>> timeline = new ArrayList<Map<String, Object>>();
        if (project.getApplyDate() != null) {
            timeline.add(this.buildTimelineItem("apply-" + projectId, project.getApplyDate().atStartOfDay(), "\u9879\u76ee\u7533\u62a5\u63d0\u4ea4", "\u9879\u76ee\u7533\u62a5\u5df2\u63d0\u4ea4\uff0c\u7b49\u5f85\u7acb\u9879\u5ba1\u6838", "primary"));
        }
        if (project.getApprovalDate() != null) {
            timeline.add(this.buildTimelineItem("approve-" + projectId, project.getApprovalDate().atStartOfDay(), "\u9879\u76ee\u7acb\u9879\u901a\u8fc7", "\u9879\u76ee\u5df2\u901a\u8fc7\u7acb\u9879\u5ba1\u6838\uff0c\u8fdb\u5165\u6267\u884c\u9636\u6bb5", "success"));
        }
        for (ProjProjectReview review : this.projectReviewRepository.findByProjectIdOrderByCreatedAtAsc(projectId)) {
            String result = this.defaultIfBlank(review.getResult(), "pending");
            timeline.add(this.buildTimelineItem("review-" + review.getId(), review.getCreatedAt(), "\u9879\u76ee\u7acb\u9879\u5ba1\u6838", "\u5ba1\u6838\u7ed3\u679c\uff1a" + this.resultText(result) + "\uff1b\u5ba1\u6838\u610f\u89c1\uff1a" + this.defaultIfBlank(review.getComment(), "\u65e0"), this.reviewType(result)));
        }
        for (ProjProjectChange change : this.projectChangeRepository.findByProjectIdOrderByIdDesc(projectId)) {
            status = this.defaultIfBlank(change.getStatus(), "pending");
            String action = change.getReviewTime() == null ? "\u53d8\u66f4\u7533\u8bf7\u63d0\u4ea4" : "\u53d8\u66f4\u7533\u8bf7\u5ba1\u6838";
            StringBuilder content = new StringBuilder().append("\u53d8\u66f4\u7c7b\u578b\uff1a").append(this.changeTypeText(change.getChangeType())).append("\uff1b\u72b6\u6001\uff1a").append(this.genericStatusText(status));
            if (StringUtils.hasText((String)change.getReviewComment())) {
                content.append("\uff1b\u5ba1\u6838\u610f\u89c1\uff1a").append(change.getReviewComment());
            }
            timeline.add(this.buildTimelineItem("change-" + change.getId(), change.getReviewTime() != null ? change.getReviewTime() : change.getCreatedAt(), action, content.toString(), this.timelineTypeByStatus(status)));
        }
        for (ProjProjectMidterm midterm : this.projectMidtermRepository.findByProjectIdOrderByIdDesc(projectId)) {
            status = this.defaultIfBlank(midterm.getStatus(), "pending");
            timeline.add(this.buildTimelineItem("midterm-" + midterm.getId(), midterm.getReviewTime() != null ? midterm.getReviewTime() : midterm.getCreatedAt(), midterm.getReviewTime() == null ? "\u4e2d\u671f\u68c0\u67e5\u63d0\u4ea4" : "\u4e2d\u671f\u68c0\u67e5\u5ba1\u6838", "\u4e2d\u671f\u68c0\u67e5\u72b6\u6001\uff1a" + this.genericStatusText(status), this.timelineTypeByStatus(status)));
        }
        for (ProjProjectFinish finish : this.projectFinishRepository.findByProjectIdOrderByIdDesc(projectId)) {
            status = this.defaultIfBlank(finish.getStatus(), "pending");
            timeline.add(this.buildTimelineItem("finish-" + finish.getId(), finish.getReviewTime() != null ? finish.getReviewTime() : finish.getCreatedAt(), finish.getReviewTime() == null ? "\u7ed3\u9898\u7533\u8bf7\u63d0\u4ea4" : "\u7ed3\u9898\u7533\u8bf7\u5ba1\u6838", "\u7ed3\u9898\u7533\u8bf7\u72b6\u6001\uff1a" + this.genericStatusText(status), this.timelineTypeByStatus(status)));
        }
        for (FundBudget budget : this.fundBudgetRepository.findByProjectIdOrderByIdDesc(projectId)) {
            status = this.defaultIfBlank(budget.getStatus(), "draft");
            if (budget.getCreatedAt() != null) {
                timeline.add(this.buildTimelineItem("fund-budget-create-" + budget.getId(), budget.getCreatedAt(), "\u7ecf\u8d39\u9884\u7b97\u7533\u8bf7", "\u7ecf\u8d39\u9884\u7b97\u5355\u5df2\u521b\u5efa\uff0c\u72b6\u6001\uff1a" + this.genericStatusText(status), "primary"));
            }
            if (budget.getSubmitTime() != null) {
                timeline.add(this.buildTimelineItem("fund-budget-submit-" + budget.getId(), budget.getSubmitTime(), "\u7ecf\u8d39\u9884\u7b97\u63d0\u4ea4", "\u7ecf\u8d39\u9884\u7b97\u5df2\u63d0\u4ea4\u5ba1\u6279", "warning"));
            }
            if (budget.getReviewTime() != null) {
                timeline.add(this.buildTimelineItem("fund-budget-review-" + budget.getId(), budget.getReviewTime(), "\u7ecf\u8d39\u9884\u7b97\u5ba1\u6838", "\u5ba1\u6838\u72b6\u6001\uff1a" + this.genericStatusText(status) + "\uff1b\u5ba1\u6838\u610f\u89c1\uff1a" + this.defaultIfBlank(budget.getReviewComment(), "\u65e0"), this.timelineTypeByStatus(status)));
            }
            if (budget.getUpdatedAt() != null && budget.getCreatedAt() != null && budget.getUpdatedAt().isAfter(budget.getCreatedAt()) && "draft".equals(status)) {
                timeline.add(this.buildTimelineItem("fund-budget-update-" + budget.getId(), budget.getUpdatedAt(), "\u7ecf\u8d39\u9884\u7b97\u4fee\u6539", "\u7ecf\u8d39\u9884\u7b97\u8349\u7a3f\u5df2\u4fee\u6539", "info"));
            }
            for (FundBudgetAdjustment adjustment : this.fundBudgetAdjustmentRepository.findByBudgetIdOrderByIdDesc(budget.getId())) {
                String adjustmentStatus = this.defaultIfBlank(adjustment.getStatus(), "pending");
                if (adjustment.getCreatedAt() != null) {
                    timeline.add(this.buildTimelineItem("fund-budget-adjust-submit-" + adjustment.getId(), adjustment.getCreatedAt(), "\u7ecf\u8d39\u9884\u7b97\u8c03\u6574\u7533\u8bf7", "\u8c03\u6574\u7c7b\u578b\uff1a" + this.budgetAdjustmentTypeText(adjustment.getAdjustType()) + "\uff1b\u8c03\u6574\u91d1\u989d\uff1a" + this.formatAmount(this.defaultDecimal(adjustment.getAmount())) + "\u4e07\u5143\uff1b\u72b6\u6001\uff1a" + this.genericStatusText(adjustmentStatus), "warning"));
                }
                if (adjustment.getReviewTime() == null) continue;
                timeline.add(this.buildTimelineItem("fund-budget-adjust-review-" + adjustment.getId(), adjustment.getReviewTime(), "\u7ecf\u8d39\u9884\u7b97\u8c03\u6574\u5ba1\u6838", "\u5ba1\u6838\u72b6\u6001\uff1a" + this.genericStatusText(adjustmentStatus) + "\uff1b\u5ba1\u6838\u610f\u89c1\uff1a" + this.defaultIfBlank(adjustment.getReviewComment(), "\u65e0"), this.timelineTypeByStatus(adjustmentStatus)));
            }
        }
        for (FundArrival arrival : this.fundArrivalRepository.findByProjectIdOrderByIdDesc(projectId)) {
            if (arrival.getCreatedAt() != null) {
                timeline.add(this.buildTimelineItem("fund-arrival-create-" + arrival.getId(), arrival.getCreatedAt(), "\u7ecf\u8d39\u5230\u6b3e\u767b\u8bb0", "\u5230\u6b3e\u8bb0\u5f55\u5df2\u767b\u8bb0\uff0c\u72b6\u6001\uff1a" + this.genericStatusText(arrival.getStatus()), "primary"));
            }
            if (arrival.getConfirmTime() == null) continue;
            timeline.add(this.buildTimelineItem("fund-arrival-confirm-" + arrival.getId(), arrival.getConfirmTime(), "\u7ecf\u8d39\u5230\u6b3e\u786e\u8ba4", "\u5230\u6b3e\u786e\u8ba4\u72b6\u6001\uff1a" + this.genericStatusText(arrival.getStatus()), this.timelineTypeByStatus(arrival.getStatus())));
        }
        for (FundReimbursement reimbursement : this.fundReimbursementRepository.findByProjectIdOrderByIdDesc(projectId)) {
            status = this.defaultIfBlank(reimbursement.getStatus(), "draft");
            if (reimbursement.getCreatedAt() != null) {
                timeline.add(this.buildTimelineItem("fund-reim-create-" + reimbursement.getId(), reimbursement.getCreatedAt(), "\u62a5\u9500\u7533\u8bf7\u521b\u5efa", "\u62a5\u9500\u7533\u8bf7\u5355\u5df2\u521b\u5efa\uff0c\u72b6\u6001\uff1a" + this.genericStatusText(status), "primary"));
            }
            if (reimbursement.getApplyTime() != null) {
                timeline.add(this.buildTimelineItem("fund-reim-submit-" + reimbursement.getId(), reimbursement.getApplyTime(), "\u62a5\u9500\u7533\u8bf7\u63d0\u4ea4", "\u62a5\u9500\u7533\u8bf7\u5df2\u63d0\u4ea4\u5ba1\u6279", "warning"));
            }
            if (reimbursement.getApproveTime() != null) {
                timeline.add(this.buildTimelineItem("fund-reim-approve-" + reimbursement.getId(), reimbursement.getApproveTime(), "\u62a5\u9500\u7533\u8bf7\u5ba1\u6838", "\u5ba1\u6838\u72b6\u6001\uff1a" + this.genericStatusText(status) + "\uff1b\u5ba1\u6838\u610f\u89c1\uff1a" + this.defaultIfBlank(reimbursement.getApproveRemark(), "\u65e0"), this.timelineTypeByStatus(status)));
            }
            if (reimbursement.getUpdatedAt() == null || reimbursement.getCreatedAt() == null || !reimbursement.getUpdatedAt().isAfter(reimbursement.getCreatedAt()) || !"draft".equals(status)) continue;
            timeline.add(this.buildTimelineItem("fund-reim-update-" + reimbursement.getId(), reimbursement.getUpdatedAt(), "\u62a5\u9500\u7533\u8bf7\u4fee\u6539", "\u62a5\u9500\u7533\u8bf7\u8349\u7a3f\u5df2\u4fee\u6539", "info"));
        }
        for (EthApplication application : this.ethApplicationRepository.findByProjectIdOrderByIdDesc(projectId)) {
            EthCertificate certificate;
            EthDecision decision;
            if (application.getApplyDate() != null) {
                timeline.add(this.buildTimelineItem("ethics-apply-" + application.getId(), this.atStartOfDay(application.getApplyDate()), "\u4f26\u7406\u7533\u8bf7\u63d0\u4ea4", "\u4f26\u7406\u7533\u8bf7\u5df2\u63d0\u4ea4\uff0c\u72b6\u6001\uff1a" + this.genericStatusText(application.getStatus()), "warning"));
            } else if (application.getCreatedAt() != null) {
                timeline.add(this.buildTimelineItem("ethics-create-" + application.getId(), application.getCreatedAt(), "\u4f26\u7406\u7533\u8bf7\u521b\u5efa", "\u4f26\u7406\u7533\u8bf7\u8349\u7a3f\u5df2\u521b\u5efa\uff0c\u72b6\u6001\uff1a" + this.genericStatusText(application.getStatus()), "primary"));
            }
            if (application.getPrecheckDate() != null) {
                timeline.add(this.buildTimelineItem("ethics-precheck-" + application.getId(), this.atStartOfDay(application.getPrecheckDate()), "\u4f26\u7406\u9884\u5ba1", "\u4f26\u7406\u9884\u5ba1\u5df2\u5b8c\u6210\uff0c\u5f53\u524d\u72b6\u6001\uff1a" + this.genericStatusText(application.getStatus()), "info"));
            }
            if (application.getReviewDate() != null) {
                timeline.add(this.buildTimelineItem("ethics-review-" + application.getId(), this.atStartOfDay(application.getReviewDate()), "\u4f26\u7406\u4f1a\u8bae\u5ba1\u67e5", "\u4f26\u7406\u5ba1\u67e5\u6d41\u7a0b\u5df2\u63a8\u8fdb\uff0c\u5f53\u524d\u72b6\u6001\uff1a" + this.genericStatusText(application.getStatus()), "warning"));
            }
            if (application.getRevisionDate() != null) {
                timeline.add(this.buildTimelineItem("ethics-revision-" + application.getId(), this.atStartOfDay(application.getRevisionDate()), "\u4f26\u7406\u7533\u8bf7\u4fee\u6539", "\u4f26\u7406\u5ba1\u67e5\u8981\u6c42\u4fee\u6539\u540e\u91cd\u63d0", "info"));
            }
            if (application.getApprovedDate() != null) {
                timeline.add(this.buildTimelineItem("ethics-approved-" + application.getId(), this.atStartOfDay(application.getApprovedDate()), "\u4f26\u7406\u5ba1\u67e5\u901a\u8fc7", "\u4f26\u7406\u5ba1\u67e5\u5df2\u901a\u8fc7", "success"));
            }
            if (application.getRejectedDate() != null) {
                timeline.add(this.buildTimelineItem("ethics-rejected-" + application.getId(), this.atStartOfDay(application.getRejectedDate()), "\u4f26\u7406\u5ba1\u67e5\u672a\u901a\u8fc7", "\u4f26\u7406\u5ba1\u67e5\u672a\u901a\u8fc7\uff0c\u8bf7\u6309\u610f\u89c1\u5904\u7406", "danger"));
            }
            if ((decision = (EthDecision)this.ethDecisionRepository.findByApplicationId(application.getId()).orElse(null)) != null && decision.getDecisionTime() != null) {
                timeline.add(this.buildTimelineItem("ethics-decision-" + decision.getId(), decision.getDecisionTime(), "\u4f26\u7406\u51b3\u8bae", "\u51b3\u8bae\u7ed3\u679c\uff1a" + this.genericStatusText(decision.getStatus()) + "\uff1b\u51b3\u8bae\u610f\u89c1\uff1a" + this.defaultIfBlank(decision.getComment(), "\u65e0"), this.timelineTypeByStatus(decision.getStatus())));
            }
            if ((certificate = (EthCertificate)this.ethCertificateRepository.findByApplicationId(application.getId()).orElse(null)) != null && certificate.getApprovalDate() != null) {
                timeline.add(this.buildTimelineItem("ethics-cert-approve-" + certificate.getId(), this.atStartOfDay(certificate.getApprovalDate()), "\u4f26\u7406\u6279\u4ef6\u53d1\u653e", "\u4f26\u7406\u6279\u4ef6\u5df2\u53d1\u653e\uff0c\u6279\u4ef6\u53f7\uff1a" + this.defaultIfBlank(certificate.getCertificateNo(), "-"), "success"));
            }
            if (certificate == null || certificate.getRevokeTime() == null) continue;
            timeline.add(this.buildTimelineItem("ethics-cert-revoke-" + certificate.getId(), certificate.getRevokeTime(), "\u4f26\u7406\u6279\u4ef6\u64a4\u9500", "\u4f26\u7406\u6279\u4ef6\u5df2\u64a4\u9500\uff0c\u539f\u56e0\uff1a" + this.defaultIfBlank(certificate.getRevokeDescription(), this.defaultIfBlank(certificate.getRevokeReason(), "\u65e0")), "danger"));
        }
        timeline.sort(Comparator.comparing(item -> this.asString(item.get("date"))));
        return timeline;
    }

    public Map<String, Object> getProjectArchiveList(Map<String, String> queryParams) {
        this.assertProjectReadPermission();
        int page = this.parseInt(queryParams.get("page"), 1);
        int pageSize = this.parsePageSize(queryParams, 10);
        String projectName = this.trimToNull(queryParams.get("projectName"));
        String leader = this.trimToNull(queryParams.get("leader"));
        String status = this.trimToNull(queryParams.get("status"));
        Integer archiveYear = this.parseNullableInt(queryParams.get("archiveYear"));
        ArrayList<Map<String, Object>> rows = new ArrayList<Map<String, Object>>();
        for (ProjProject project : this.projectRepository.findAll(Sort.by((Sort.Direction)Sort.Direction.DESC, (String[])new String[]{"id"}))) {
            String archiveStatus;
            if (!this.canReadProject(project) || (archiveStatus = this.normalizeArchiveStatus(project.getStatus())) == null || StringUtils.hasText((String)projectName) && !this.containsIgnoreCase(project.getName(), projectName) || StringUtils.hasText((String)leader) && !this.containsIgnoreCase(project.getLeader(), leader) || StringUtils.hasText((String)status) && !status.equals(archiveStatus) || archiveYear != null && project.getArchiveDate() != null && project.getArchiveDate().getYear() != archiveYear.intValue()) continue;
            LinkedHashMap<String, Object> row = new LinkedHashMap<String, Object>();
            row.put("id", project.getId());
            row.put("projectCode", project.getCode());
            row.put("projectName", project.getName());
            row.put("leader", project.getLeader());
            row.put("department", project.getDepartment());
            row.put("projectType", project.getType());
            row.put("startDate", project.getStartDate());
            row.put("endDate", project.getEndDate());
            row.put("archiveDate", project.getArchiveDate());
            row.put("status", archiveStatus);
            row.put("archiveType", "project");
            row.put("archiveObject", "\u9879\u76ee\u5168\u8fc7\u7a0b\u6863\u6848\u5305");
            row.put("archiveRule", this.resolveProjectArchiveRule(archiveStatus));
            row.put("archiveUniqueKey", this.defaultIfBlank(project.getCode(), String.valueOf(project.getId())) + ":project");
            rows.add(row);
        }
        LinkedHashMap<String, Object> result = new LinkedHashMap<String, Object>();
        result.put("list", this.slice(rows, page, pageSize));
        result.put("total", rows.size());
        return result;
    }

    public Map<String, Object> getProcessEngineNodes(Map<String, String> queryParams) {
        this.assertProjectReviewPermission("project process engine");
        String role = this.currentRole();
        boolean lifecycleReviewAllowed = PROJECT_LIFECYCLE_REVIEW_ROLES.contains(role);
        long reviewPending = this.totalOf(this.listProjectReview(Map.of("page", "1", "pageSize", "1")));
        long reportPending = lifecycleReviewAllowed ? this.totalOf(this.listProjectReportReview(Map.of("page", "1", "pageSize", "1"))) : 0L;
        long midtermPending = lifecycleReviewAllowed ? this.totalOf(this.listMidtermChecks(Map.of("page", "1", "pageSize", "1", "status", "pending"))) : 0L;
        long changePending = lifecycleReviewAllowed ? this.totalOf(this.listProjectChangeApprovals(Map.of("page", "1", "pageSize", "1", "status", "pending"))) : 0L;
        long finishPending = lifecycleReviewAllowed ? this.totalOf(this.listProjectFinish(Map.of("page", "1", "pageSize", "1", "status", "pending"))) : 0L;
        ArrayList<Map<String, Object>> nodes = new ArrayList<Map<String, Object>>();
        nodes.add(this.processNode("project_review", "\u9879\u76ee\u5ba1\u6838", "/project/review", "\u7acb\u9879\u7533\u8bf7\u5ba1\u6838", reviewPending, 1));
        if (lifecycleReviewAllowed) {
            nodes.add(this.processNode("report_review", "\u8fdb\u5c55\u62a5\u544a\u5ba1\u6838", "/project/report-review", "\u8fdb\u5c55\u62a5\u544a\u5ba1\u6838", reportPending, 2));
            nodes.add(this.processNode("midterm_check", "\u4e2d\u671f\u68c0\u67e5", "/project/midterm-list", "\u4e2d\u671f\u68c0\u67e5\u5ba1\u6838", midtermPending, 3));
            nodes.add(this.processNode("change_approval", "\u53d8\u66f4\u5ba1\u6279", "/project/change-approval", "\u9879\u76ee\u53d8\u66f4\u5ba1\u6279", changePending, 4));
            nodes.add(this.processNode("finish_acceptance", "\u7ed3\u9898\u9a8c\u6536", "/project/finish-acceptance", "\u7ed3\u9898\u9a8c\u6536\u5ba1\u6838", finishPending, 5));
        }
        LinkedHashMap<String, Object> result = new LinkedHashMap<String, Object>();
        result.put("nodes", nodes);
        result.put("totalPending", reviewPending + reportPending + midtermPending + changePending + finishPending);
        return result;
    }

    public Map<String, Object> listProcessEngineTasks(Map<String, String> queryParams) {
        this.assertProjectReviewPermission("project process engine");
        int page = this.parseInt(queryParams.get("page"), 1);
        int pageSize = this.parsePageSize(queryParams, 10);
        String nodeCode = this.trimToNull(queryParams.get("nodeCode"));
        String projectName = this.trimToNull(queryParams.get("projectName"));
        String leader = this.trimToNull(queryParams.get("leader"));
        String status = this.trimToNull(queryParams.get("status"));
        String keyword = this.trimToNull(queryParams.get("keyword"));
        boolean lifecycleReviewAllowed = PROJECT_LIFECYCLE_REVIEW_ROLES.contains(this.currentRole());
        List<Map<String, Object>> tasks = new ArrayList<Map<String, Object>>();
        if (!StringUtils.hasText((String)nodeCode) || "project_review".equals(nodeCode)) {
            tasks.addAll(this.loadProjectReviewEngineTasks(projectName, leader, status));
        }
        if (lifecycleReviewAllowed && (!StringUtils.hasText((String)nodeCode) || "report_review".equals(nodeCode))) {
            tasks.addAll(this.loadReportReviewEngineTasks(projectName, leader, status));
        }
        if (lifecycleReviewAllowed && (!StringUtils.hasText((String)nodeCode) || "midterm_check".equals(nodeCode))) {
            tasks.addAll(this.loadMidtermEngineTasks(projectName, leader, status));
        }
        if (lifecycleReviewAllowed && (!StringUtils.hasText((String)nodeCode) || "change_approval".equals(nodeCode))) {
            tasks.addAll(this.loadChangeEngineTasks(projectName, status));
        }
        if (lifecycleReviewAllowed && (!StringUtils.hasText((String)nodeCode) || "finish_acceptance".equals(nodeCode))) {
            tasks.addAll(this.loadFinishEngineTasks(projectName, status));
        }
        if (StringUtils.hasText((String)keyword)) {
            tasks = tasks.stream().filter(item -> this.containsIgnoreCase(this.asString(item.get("projectName")), keyword) || this.containsIgnoreCase(this.asString(item.get("projectCode")), keyword) || this.containsIgnoreCase(this.asString(item.get("title")), keyword)).toList();
        }
        ArrayList<Map<String, Object>> sorted = new ArrayList<Map<String, Object>>(tasks);
        sorted.sort((a, b) -> this.defaultIfBlank(this.asString(b.get("submittedAt")), "").compareTo(this.defaultIfBlank(this.asString(a.get("submittedAt")), "")));
        LinkedHashMap<String, Object> result = new LinkedHashMap<String, Object>();
        result.put("list", this.slice(sorted, page, pageSize));
        result.put("total", sorted.size());
        result.put("page", page);
        result.put("pageSize", pageSize);
        return result;
    }

    @Transactional(rollbackFor={Exception.class})
    public void archiveProject(Long id, String ip) {
        ProjProject project = this.getProjectOrThrow(id);
        if ("archived".equals(project.getStatus())) {
            throw new BizException(400, "Project already archived");
        }
        if (!"completed".equals(project.getStatus())) {
            throw new BizException(400, "Only completed projects can be archived");
        }
        project.setStatus("archived");
        project.setArchiveDate(LocalDate.now());
        project.setUpdatedBy(this.currentUsername());
        this.projectRepository.save(project);
        this.systemLogService.recordOper("project", "archive", "归档项目", Integer.valueOf(1), "{\"id\":" + id + "}", "{}", ip);
    }

    @Transactional(rollbackFor={Exception.class})
    public void batchArchiveProjects(List<Long> ids, String ip) {
        if (ids == null || ids.isEmpty()) {
            throw new BizException(400, "ids is required");
        }
        for (Long id : ids) {
            try {
                this.archiveProject(id, ip);
            }
            catch (BizException bizException) {}
        }
    }

    public byte[] downloadProjectArchive(Long id) {
        ProjProject project = this.getProjectOrThrow(id);
        StringBuilder sb = new StringBuilder();
        sb.append("YYKY Project Archive Report\n\n");
        sb.append("Project Code: ").append(this.defaultIfBlank(project.getCode(), "-")).append('\n');
        sb.append("Project Name: ").append(this.defaultIfBlank(project.getName(), "-")).append('\n');
        sb.append("Leader: ").append(this.defaultIfBlank(project.getLeader(), "-")).append('\n');
        sb.append("Department: ").append(this.defaultIfBlank(project.getDepartment(), "-")).append('\n');
        sb.append("Type: ").append(this.defaultIfBlank(project.getType(), "-")).append('\n');
        sb.append("Status: ").append(this.defaultIfBlank(project.getStatus(), "-")).append('\n');
        sb.append("Start Date: ").append(this.defaultIfBlank(project.getStartDate(), "-")).append('\n');
        sb.append("End Date: ").append(this.defaultIfBlank(project.getEndDate(), "-")).append('\n');
        sb.append("Archive Date: ").append(this.defaultIfBlank(project.getArchiveDate(), "-")).append('\n');
        sb.append("Archive Object: \u9879\u76ee\u5168\u8fc7\u7a0b\u6863\u6848\u5305").append('\n');
        sb.append("Archive Rule: ").append(this.resolveProjectArchiveRule(this.normalizeArchiveStatus(project.getStatus()))).append('\n');
        sb.append("Archive Unique Key: ").append(this.defaultIfBlank(project.getCode(), String.valueOf(project.getId()))).append(":project").append('\n');
        sb.append('\n');
        sb.append("Background:\n").append(this.defaultIfBlank(project.getBackground(), "-")).append('\n');
        sb.append('\n');
        sb.append("Objectives:\n").append(this.defaultIfBlank(project.getObjectives(), "-")).append('\n');
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    public Map<String, Object> getProgressMonitorList(Map<String, String> queryParams) {
        this.assertProjectReadPermission();
        int page = this.parseInt(queryParams.get("page"), 1);
        int pageSize = this.parsePageSize(queryParams, 10);
        String projectName = this.trimToNull(queryParams.get("projectName"));
        String progressStatus = this.trimToNull(queryParams.get("progressStatus"));
        String department = this.trimToNull(queryParams.get("department"));
        ArrayList<Map<String, Object>> rows = new ArrayList<Map<String, Object>>();
        for (ProjProject project : this.projectRepository.findAll(Sort.by((Sort.Direction)Sort.Direction.DESC, (String[])new String[]{"id"}))) {
            String projectStatus;
            if (!this.canReadProject(project) || PROGRESS_MONITOR_EXCLUDED_PROJECT_STATUS.contains(projectStatus = this.resolveProjectStatus(project)) || StringUtils.hasText((String)projectName) && !this.containsIgnoreCase(project.getName(), projectName) || StringUtils.hasText((String)department) && !this.containsIgnoreCase(project.getDepartment(), department)) continue;
            int progress = this.defaultInt(project.getProgress(), 0);
            int expected = this.calcExpectedProgress(project.getStartDate(), project.getEndDate());
            int deviation = progress - expected;
            String status = this.resolveProgressStatus(project, deviation);
            if (StringUtils.hasText((String)progressStatus) && !progressStatus.equals(status)) continue;
            LinkedHashMap<String, Object> row = new LinkedHashMap<String, Object>();
            row.put("id", project.getId());
            row.put("projectCode", project.getCode());
            row.put("projectName", project.getName());
            row.put("leader", project.getLeader());
            row.put("department", project.getDepartment());
            row.put("progress", progress);
            row.put("expectedProgress", expected);
            row.put("deviation", deviation);
            row.put("progressStatus", status);
            row.put("endDate", project.getEndDate());
            row.put("remainDays", this.calcRemainDays(project.getEndDate()));
            rows.add(row);
        }
        LinkedHashMap<String, Object> result = new LinkedHashMap<String, Object>();
        result.put("list", this.slice(rows, page, pageSize));
        result.put("total", rows.size());
        return result;
    }

    public Map<String, Object> getProgressStats() {
        ArrayList<Map<String, Object>> rows = new ArrayList<Map<String, Object>>();
        List<Map<String, Object>> progressRows = (List<Map<String, Object>>)this.getProgressMonitorList(Map.of("page", "1", "pageSize", "100000")).get("list");
        rows.addAll(progressRows);
        long ontrack = rows.stream().filter(row -> "ontrack".equals(row.get("progressStatus"))).count();
        long delayed = rows.stream().filter(row -> "delayed".equals(row.get("progressStatus"))).count();
        long warning = rows.stream().filter(row -> "warning".equals(row.get("progressStatus"))).count();
        LinkedHashMap<String, Object> result = new LinkedHashMap<String, Object>();
        result.put("total", rows.size());
        result.put("ontrack", ontrack);
        result.put("delayed", delayed);
        result.put("warning", warning);
        return result;
    }

    public Map<String, Object> sendRemindNotice(Long id, String ip) {
        ProjProject project = this.getProjectOrThrow(id);

        String role = this.currentRole();
        if (!Set.of("researcher", "department_head", "research_manager").contains(role)) {
            throw new BizException(403, "Current role has no permission to send remind notice");
        }

        if ("researcher".equals(role)) {
            return sendRemindNoticeForResearcher(project, ip);
        }

        // department_head and research_manager: basic remind for now, role-specific logic TBD
        saveRemindRecord(project.getId(), "general", null);
        systemLogService.recordOper("project", "remind", "发送项目催办提醒 - " + role, 1,
                "{\"id\":" + id + ",\"role\":\"" + role + "\"}", "{}", ip);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("success", true);
        result.put("message", "已发送催办提醒");
        return result;
    }

    private Map<String, Object> sendRemindNoticeForResearcher(ProjProject project, String ip) {
        if (!this.isProjectOwner(project)) {
            throw new BizException(403, "Only project owner can send remind notice");
        }

        String status = this.defaultIfBlank(project.getStatus(), "draft");
        LocalDate today = LocalDate.now();

        // Check pending finish applications first (most relevant for in-progress projects)
        List<ProjProjectFinish> pendingFinishes = projectFinishRepository.findByProjectIdOrderByIdDesc(project.getId())
                .stream()
                .filter(f -> "pending".equals(f.getStatus()))
                .toList();
        if (!pendingFinishes.isEmpty()) {
            return checkAndRemindForFinish(project, pendingFinishes.get(0), today, ip);
        }

        // Check pending change applications
        List<ProjProjectChange> pendingChanges = projectChangeRepository.findByProjectIdOrderByIdDesc(project.getId())
                .stream()
                .filter(c -> "pending".equals(c.getStatus()))
                .toList();
        if (!pendingChanges.isEmpty()) {
            return checkAndRemindForChange(project, pendingChanges.get(0), today, ip);
        }

        // Check project initial review
        if ("applying".equals(status)) {
            return checkAndRemindForProjectSubmit(project, today, ip);
        }

        // All reviews are complete
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("success", false);
        result.put("message", "该项目的所有审核已完成，无需催办");
        return result;
    }

    private Map<String, Object> checkAndRemindForProjectSubmit(ProjProject project, LocalDate today, String ip) {
        LocalDateTime submitTime = project.getUpdatedAt();
        long daysSinceSubmit = ChronoUnit.DAYS.between(submitTime.toLocalDate(), today);
        if (daysSinceSubmit < 3) {
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("success", false);
            result.put("message", "项目提交尚未超过3天，请在" + (3 - daysSinceSubmit) + "天后再进行催办");
            return result;
        }
        if (hasRemindedToday(project.getId(), "project_submit", null)) {
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("success", false);
            result.put("message", "今日已发送催办提醒，请明天再试");
            return result;
        }
        saveRemindRecord(project.getId(), "project_submit", null);
        systemLogService.recordOper("project", "remind", "发送项目申请审核催办提醒", 1,
                "{\"id\":" + project.getId() + "}", "{}", ip);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("success", true);
        result.put("message", "已向审核人员发送项目申请催办提醒");
        return result;
    }

    private Map<String, Object> checkAndRemindForChange(ProjProject project, ProjProjectChange change, LocalDate today, String ip) {
        long daysSinceSubmit = ChronoUnit.DAYS.between(change.getCreatedAt().toLocalDate(), today);
        if (daysSinceSubmit < 3) {
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("success", false);
            result.put("message", "变更申请提交尚未超过3天，请在" + (3 - daysSinceSubmit) + "天后再进行催办");
            return result;
        }
        if (hasRemindedToday(project.getId(), "project_change", change.getId())) {
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("success", false);
            result.put("message", "今日已发送催办提醒，请明天再试");
            return result;
        }
        saveRemindRecord(project.getId(), "project_change", change.getId());
        systemLogService.recordOper("project", "remind", "发送项目变更审核催办提醒", 1,
                "{\"id\":" + project.getId() + ",\"changeId\":" + change.getId() + "}", "{}", ip);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("success", true);
        result.put("message", "已发送变更申请催办提醒");
        return result;
    }

    private Map<String, Object> checkAndRemindForFinish(ProjProject project, ProjProjectFinish finish, LocalDate today, String ip) {
        long daysSinceSubmit = ChronoUnit.DAYS.between(finish.getCreatedAt().toLocalDate(), today);
        if (daysSinceSubmit < 3) {
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("success", false);
            result.put("message", "结题申请提交尚未超过3天，请在" + (3 - daysSinceSubmit) + "天后再进行催办");
            return result;
        }
        if (hasRemindedToday(project.getId(), "project_finish", finish.getId())) {
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("success", false);
            result.put("message", "今日已发送催办提醒，请明天再试");
            return result;
        }
        saveRemindRecord(project.getId(), "project_finish", finish.getId());
        systemLogService.recordOper("project", "remind", "发送项目结题审核催办提醒", 1,
                "{\"id\":" + project.getId() + ",\"finishId\":" + finish.getId() + "}", "{}", ip);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("success", true);
        result.put("message", "已发送结题申请催办提醒");
        return result;
    }

    private boolean hasRemindedToday(Long projectId, String remindType, Long targetId) {
        LocalDateTime startOfToday = LocalDate.now().atStartOfDay();
        List<ProjProjectRemind> records = projectRemindRepository
                .findByProjectIdAndRemindTypeAndCreatedAtAfterOrderByCreatedAtDesc(projectId, remindType, startOfToday);
        if (targetId != null) {
            return records.stream().anyMatch(r -> targetId.equals(r.getTargetId()));
        }
        return !records.isEmpty();
    }

    private void saveRemindRecord(Long projectId, String remindType, Long targetId) {
        ProjProjectRemind remind = new ProjProjectRemind();
        remind.setProjectId(projectId);
        remind.setRemindType(remindType);
        remind.setTargetId(targetId);
        remind.setRemindedBy(this.currentUsername());
        projectRemindRepository.save(remind);
    }

    private boolean isEthicsTriggerPayload(Map<String, Object> payload) {
        if (payload == null || payload.isEmpty()) {
            return false;
        }
        Boolean needsEthics = null;
        if (payload.containsKey("needsEthics")) {
            needsEthics = this.asBoolean(payload.get("needsEthics"));
        } else if (payload.containsKey("needEthics")) {
            needsEthics = this.asBoolean(payload.get("needEthics"));
        }
        return payload.containsKey("background") || payload.containsKey("objectives") || payload.containsKey("content") || payload.containsKey("innovation") || payload.containsKey("expectedResults") || payload.containsKey("applicationFile") || payload.containsKey("attachments") || Boolean.TRUE.equals(needsEthics);
    }

    private void cleanupRelatedModuleData(Long projectId) {
        this.cleanupFundModuleData(projectId);
        this.cleanupAchievementModuleData(projectId);
        this.cleanupEthicsModuleData(projectId);
    }

    private void cleanupFundModuleData(Long projectId) {
        List<FundReimbursement> reimbursements = this.fundReimbursementRepository.findByProjectIdOrderByIdDesc(projectId);
        for (FundReimbursement reimbursement : reimbursements) {
            Long reimbursementId = reimbursement.getId();
            List<FundReimbursementAttachment> attachments = this.fundReimbursementAttachmentRepository.findByReimbursementIdOrderByIdDesc(reimbursementId);
            for (FundReimbursementAttachment attachment : attachments) {
                this.removeFileSilently(attachment.getStoragePath());
            }
            this.fundReimbursementAttachmentRepository.deleteByReimbursementId(reimbursementId);
            this.fundReimbursementItemRepository.deleteByReimbursementId(reimbursementId);
            this.fundReimbursementRepository.delete(reimbursement);
        }
        List<FundArrival> arrivals = this.fundArrivalRepository.findByProjectIdOrderByIdDesc(projectId);
        if (!arrivals.isEmpty()) {
            this.fundArrivalRepository.deleteAll(arrivals);
        }
        List<FundBudget> budgets = this.fundBudgetRepository.findByProjectIdOrderByIdDesc(projectId);
        for (FundBudget budget : budgets) {
            Long budgetId = budget.getId();
            this.fundBudgetItemRepository.deleteByBudgetId(budgetId);
            List<FundBudgetAdjustment> adjustments = this.fundBudgetAdjustmentRepository.findByBudgetIdOrderByIdDesc(budgetId);
            if (!adjustments.isEmpty()) {
                this.fundBudgetAdjustmentRepository.deleteAll(adjustments);
            }
            this.fundBudgetRepository.delete(budget);
        }
        this.fundWarningRepository.deleteByProjectId(projectId);
    }

    private void cleanupAchievementModuleData(Long projectId) {
        List<AchAchievementProject> links = this.achievementProjectRepository.findByProjectIdOrderByIdAsc(projectId);
        if (links.isEmpty()) {
            return;
        }
        Set<Long> achievementIds = links.stream().map(AchAchievementProject::getAchievementId).filter(id -> id != null).collect(Collectors.toSet());
        this.achievementProjectRepository.deleteAll(links);
        for (Long achievementId : achievementIds) {
            AchAchievement achievement = this.achievementRepository.findById(achievementId).orElse(null);
            if (achievement == null || !projectId.equals(achievement.getProjectId())) continue;
            List<AchAchievementProject> remains = this.achievementProjectRepository.findByAchievementIdOrderByIdAsc(achievementId);
            if (remains.isEmpty()) {
                this.clearAchievementProjectBinding(achievement);
            } else {
                ProjProject next = this.projectRepository.findById(remains.get(0).getProjectId()).orElse(null);
                if (next == null) {
                    this.clearAchievementProjectBinding(achievement);
                } else {
                    this.applyProjectToAchievementSnapshot(achievement, next);
                }
            }
            achievement.setUpdatedBy(this.currentUsername());
            this.achievementRepository.save(achievement);
        }
    }

    private void applyProjectToAchievementSnapshot(AchAchievement achievement, ProjProject project) {
        achievement.setProjectId(project.getId());
        achievement.setProjectCode(project.getCode());
        achievement.setProjectName(project.getName());
        achievement.setDepartment(project.getDepartment());
    }

    private void clearAchievementProjectBinding(AchAchievement achievement) {
        achievement.setProjectId(null);
        achievement.setProjectCode(null);
        achievement.setProjectName(null);
        achievement.setDepartment(null);
    }

    private void cleanupEthicsModuleData(Long projectId) {
        List<EthApplication> applications = this.ethApplicationRepository.findByProjectIdOrderByIdDesc(projectId);
        for (EthApplication application : applications) {
            Long applicationId = application.getId();
            List<EthApplicationFile> files = this.ethApplicationFileRepository.findByApplicationIdOrderByIdDesc(applicationId);
            for (EthApplicationFile file : files) {
                this.removeFileSilently(file.getFileUrl());
            }
            this.ethApplicationFileRepository.deleteByApplicationId(applicationId);
            this.ethPrecheckRecordRepository.deleteByApplicationId(applicationId);
            this.ethReviewTaskRepository.deleteByApplicationId(applicationId);
            this.ethDecisionRepository.findByApplicationId(applicationId).ifPresent(decision -> {
                this.ethCertificateRepository.findByDecisionId(decision.getId()).ifPresent(arg_0 -> ((EthCertificateRepository)this.ethCertificateRepository).delete(arg_0));
                this.ethDecisionRepository.delete(decision);
            });
            this.ethCertificateRepository.findByApplicationId(applicationId).ifPresent(arg_0 -> ((EthCertificateRepository)this.ethCertificateRepository).delete(arg_0));
            this.ethArchiveRepository.findByApplicationId(applicationId).ifPresent(arg_0 -> ((EthArchiveRepository)this.ethArchiveRepository).delete(arg_0));
            this.ethApplicationRepository.delete(application);
        }
    }

    private void ensureEthicsApplicationForProject(ProjProject project, String triggerType, Map<String, Object> triggerPayload) {
        boolean creating;
        if (project == null || project.getId() == null) {
            return;
        }
        if (!this.isProjectNeedsEthics(project)) {
            return;
        }
        List<EthApplication> existing = this.ethApplicationRepository.findByProjectIdOrderByIdDesc(project.getId());
        EthApplication application = existing.stream().filter(item -> "draft".equals(item.getStatus()) || "revision".equals(item.getStatus()) || "pending".equals(item.getStatus())).findFirst().orElseGet(EthApplication::new);
        boolean bl = creating = application.getId() == null;
        if (creating) {
            application.setApplicationNo(this.generateEthicsApplicationNo(project.getId()));
            application.setCreatedBy(this.currentUsername());
            application.setApplyDate(LocalDate.now());
            application.setNeedDecision(Boolean.TRUE);
        } else if (application.getApplyDate() == null) {
            application.setApplyDate(LocalDate.now());
        }
        application.setProjectId(project.getId());
        application.setProjectNo(project.getCode());
        application.setProjectName(project.getName());
        application.setDepartment(project.getDepartment());
        application.setLeader(project.getLeader());
        application.setApplicant(this.defaultIfBlank(application.getApplicant(), this.currentDisplayName()));
        application.setReviewType("change".equals(triggerType) ? "change" : this.defaultIfBlank(application.getReviewType(), "initial"));
        application.setResearchType(this.defaultIfBlank(application.getResearchType(), "human"));
        String currentStatus = this.trimToNull(application.getStatus());
        if (creating || !StringUtils.hasText((String)currentStatus) || "draft".equalsIgnoreCase(currentStatus)) {
            application.setStatus("pending");
        }
        application.setAssignStatus("pending");
        application.setUpdatedBy(this.currentUsername());
        application.setRemark(this.buildEthicsTriggerRemark(application.getRemark(), triggerType, triggerPayload));
        if (!StringUtils.hasText((String)application.getFilesJson()) && StringUtils.hasText((String)project.getAttachmentsJson())) {
            application.setFilesJson(project.getAttachmentsJson());
        }
        this.ethApplicationRepository.save(application);
    }

    private boolean hasExistingEthicsApplication(Long projectId) {
        return projectId != null && !this.ethApplicationRepository.findByProjectIdOrderByIdDesc(projectId).isEmpty();
    }

    private ProjProject getProjectOrThrow(Long id) {
        ProjProject project = this.projectRepository.findById(id).orElseThrow(() -> new BizException(404, "Project not found"));
        this.assertProjectReadable(project);
        return project;
    }

    private void fillProjectFromPayload(ProjProject project, Map<String, Object> payload, boolean creating) {
        BigDecimal budget;
        if (payload.containsKey("name")) {
            project.setName(this.requiredText(payload.get("name"), "Project name is required"));
        }
        if (payload.containsKey("code")) {
            project.setCode(this.asString(payload.get("code")));
        }
        if (payload.containsKey("type")) {
            project.setType(this.asString(payload.get("type")));
        }
        if (payload.containsKey("level")) {
            project.setLevel(this.asString(payload.get("level")));
        }
        if (payload.containsKey("source")) {
            project.setSource(this.asString(payload.get("source")));
        }
        if (payload.containsKey("department") || payload.containsKey("departmentId") || payload.containsKey("deptId") || payload.containsKey("departmentCode")) {
            project.setDepartment(this.resolveProjectDepartment(payload));
        }
        if (payload.containsKey("leader")) {
            project.setLeader(this.asString(payload.get("leader")));
        }
        if (payload.containsKey("phone")) {
            project.setPhone(this.asString(payload.get("phone")));
        }
        if (payload.containsKey("email")) {
            project.setEmail(this.asString(payload.get("email")));
        }
        if (payload.containsKey("applyDate")) {
            project.setApplyDate(this.asLocalDate(payload.get("applyDate")));
        }
        if (payload.containsKey("approvalDate")) {
            project.setApprovalDate(this.asLocalDate(payload.get("approvalDate")));
        }
        LocalDate startDate = this.asLocalDate(payload.get("startDate"));
        LocalDate endDate = this.asLocalDate(payload.get("endDate"));
        if (startDate == null || endDate == null) {
            List<?> duration = this.asList(payload.get("duration"));
            if (startDate == null && duration.size() > 0) {
                startDate = this.asLocalDate(duration.get(0));
            }
            if (endDate == null && duration.size() > 1) {
                endDate = this.asLocalDate(duration.get(1));
            }
        }
        if (startDate != null) {
            project.setStartDate(startDate);
        }
        if (endDate != null) {
            project.setEndDate(endDate);
        }
        if ((budget = this.asDecimal(payload.get("totalBudget"))) == null) {
            budget = this.asDecimal(payload.get("budget"));
        }
        if (budget != null) {
            project.setBudget(budget);
        }
        if (payload.containsKey("approvedBudget")) {
            project.setApprovedBudget(this.asDecimal(payload.get("approvedBudget")));
        }
        if (payload.containsKey("received")) {
            project.setReceived(this.asDecimal(payload.get("received")));
        }
        if (payload.containsKey("spent")) {
            project.setSpent(this.asDecimal(payload.get("spent")));
        }
        if (payload.containsKey("progress")) {
            project.setProgress(Integer.valueOf(this.asInt(payload.get("progress"), 0)));
        }
        if (payload.containsKey("progressStatus")) {
            project.setProgressStatus(this.defaultIfBlank(this.asString(payload.get("progressStatus")), "ontrack"));
        }
        if (payload.containsKey("needsEthics") || payload.containsKey("needEthics")) {
            Object rawNeedsEthics = payload.containsKey("needsEthics") ? payload.get("needsEthics") : payload.get("needEthics");
            Boolean needsEthics = this.asBoolean(rawNeedsEthics);
            project.setNeedsEthics(Boolean.valueOf(Boolean.TRUE.equals(needsEthics)));
        }
        if (payload.containsKey("background")) {
            project.setBackground(this.asString(payload.get("background")));
        }
        if (payload.containsKey("objectives")) {
            project.setObjectives(this.asString(payload.get("objectives")));
        }
        if (payload.containsKey("content")) {
            project.setContent(this.asString(payload.get("content")));
        }
        if (payload.containsKey("innovation")) {
            project.setInnovation(this.asString(payload.get("innovation")));
        }
        if (payload.containsKey("expectedResults")) {
            project.setExpectedResults(this.asString(payload.get("expectedResults")));
        }
        if (payload.containsKey("members")) {
            project.setMembersJson(this.writeJson(this.normalizeMembers(this.readAnyToListMap(payload.get("members")))));
        }
        if (payload.containsKey("budgetDetails")) {
            project.setBudgetDetailsJson(this.writeJson(this.readAnyToListMap(payload.get("budgetDetails"))));
        }
        ArrayList<Map<String, Object>> attachments = new ArrayList<Map<String, Object>>();
        if (payload.containsKey("applicationFile")) {
            attachments.addAll(this.readAnyToListMap(payload.get("applicationFile")));
        }
        if (payload.containsKey("attachments")) {
            attachments.addAll(this.readAnyToListMap(payload.get("attachments")));
        }
        if (!attachments.isEmpty()) {
            project.setAttachmentsJson(this.writeJson(attachments));
        }
        if (payload.containsKey("remark")) {
            project.setRemark(this.asString(payload.get("remark")));
        }
        if (creating && !StringUtils.hasText((String)project.getStatus())) {
            project.setStatus("draft");
        }
        if (!StringUtils.hasText((String)project.getProgressStatus())) {
            project.setProgressStatus("ontrack");
        }
    }

    private Map<String, Object> toProjectListItem(ProjProject project) {
        String resolvedStatus = this.resolveProjectStatus(project);
        String gateStatus = this.resolveEthicsGateStatus(project);
        String statusLabel = this.getProjectListStatusLabel(project, resolvedStatus, gateStatus);
        LinkedHashMap<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("id", project.getId());
        map.put("code", project.getCode());
        map.put("name", project.getName());
        map.put("leader", project.getLeader());
        map.put("department", project.getDepartment());
        map.put("type", project.getType());
        map.put("status", this.normalizeListStatus(resolvedStatus));
        map.put("statusLabel", statusLabel);
        map.put("needsEthics", this.isProjectNeedsEthics(project));
        map.put("ethicsGateStatus", gateStatus);
        map.put("startDate", project.getStartDate());
        map.put("endDate", project.getEndDate());
        map.put("budget", this.defaultDecimal(project.getBudget()));
        map.put("progress", this.defaultInt(project.getProgress(), 0));
        return map;
    }

    private Map<String, Object> toProjectDetailMap(ProjProject project) {
        String resolvedStatus = this.resolveProjectStatus(project);
        String gateStatus = this.resolveEthicsGateStatus(project);
        boolean needsEthics = this.isProjectNeedsEthics(project);
        String statusLabel = this.getProjectListStatusLabel(project, resolvedStatus, gateStatus);
        LinkedHashMap<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("id", project.getId());
        map.put("code", project.getCode());
        map.put("name", project.getName());
        map.put("projectCode", project.getCode());
        map.put("projectName", project.getName());
        map.put("type", project.getType());
        map.put("projectType", project.getType());
        map.put("level", project.getLevel());
        map.put("source", project.getSource());
        map.put("department", project.getDepartment());
        map.put("leader", project.getLeader());
        map.put("phone", project.getPhone());
        map.put("email", project.getEmail());
        map.put("applyDate", project.getApplyDate());
        map.put("approvalDate", project.getApprovalDate());
        map.put("startDate", project.getStartDate());
        map.put("endDate", project.getEndDate());
        map.put("status", this.normalizeListStatus(resolvedStatus));
        map.put("statusLabel", statusLabel);
        map.put("needsEthics", needsEthics);
        map.put("ethicsGateStatus", gateStatus);
        map.put("ethicsGateReason", project.getEthicsGateReason());
        map.put("ethicsPassedAt", project.getEthicsPassedAt());
        map.put("ethicsGatePassed", !needsEthics || "passed".equals(gateStatus));
        map.put("budget", this.defaultDecimal(project.getBudget()));
        map.put("approvedBudget", this.defaultDecimal(project.getApprovedBudget()));
        map.put("received", this.defaultDecimal(project.getReceived()));
        map.put("spent", this.defaultDecimal(project.getSpent()));
        map.put("balance", this.defaultDecimal(project.getReceived()).subtract(this.defaultDecimal(project.getSpent())));
        map.put("progress", this.defaultInt(project.getProgress(), 0));
        map.put("progressStatus", this.defaultIfBlank(project.getProgressStatus(), "ontrack"));
        map.put("background", project.getBackground());
        map.put("objectives", project.getObjectives());
        map.put("content", project.getContent());
        map.put("innovation", project.getInnovation());
        map.put("expectedResults", project.getExpectedResults());
        map.put("members", this.normalizeMembers(this.readListMap(project.getMembersJson())));
        map.put("budgetDetails", this.readListMap(project.getBudgetDetailsJson()));
        map.put("attachments", this.readListMap(project.getAttachmentsJson()));
        map.put("archiveDate", project.getArchiveDate());
        Map<String, Object> ethics = this.buildProjectEthicsSummary(project.getId());
        map.put("ethics", ethics);
        map.put("ethicsStatus", ethics.get("status"));
        map.put("ethicsCertificateNo", ethics.get("certificateNo"));
        map.put("ethicsConditions", ethics.get("conditions"));
        return map;
    }

    private Map<String, Object> buildProjectEthicsSummary(Long projectId) {
        EthCertificate certificate;
        LinkedHashMap<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("projectId", projectId);
        map.put("status", "none");
        map.put("assignStatus", "none");
        map.put("conditions", null);
        map.put("certificateNo", null);
        if (projectId == null) {
            return map;
        }
        List<EthApplication> apps = this.ethApplicationRepository.findByProjectIdOrderByIdDesc(projectId);
        if (apps.isEmpty()) {
            return map;
        }
        EthApplication app = (EthApplication)apps.get(0);
        map.put("applicationId", app.getId());
        map.put("applicationNo", app.getApplicationNo());
        map.put("status", this.defaultIfBlank(app.getStatus(), "pending"));
        map.put("assignStatus", this.defaultIfBlank(app.getAssignStatus(), "pending"));
        map.put("reviewType", app.getReviewType());
        map.put("applyDate", app.getApplyDate());
        map.put("approvedDate", app.getApprovedDate());
        map.put("rejectedDate", app.getRejectedDate());
        EthDecision decision = this.ethDecisionRepository.findByApplicationId(app.getId()).orElse(null);
        if (decision != null) {
            map.put("decisionId", decision.getId());
            map.put("decisionStatus", decision.getStatus());
            map.put("decisionComment", decision.getComment());
            map.put("conditions", decision.getConditions());
            map.put("rejectReason", decision.getRejectReason());
            map.put("decisionTime", decision.getDecisionTime());
            map.put("validUntil", decision.getValidUntil());
        }
        if ((certificate = (EthCertificate)this.ethCertificateRepository.findByApplicationId(app.getId()).orElse(null)) != null) {
            map.put("certificateId", certificate.getId());
            map.put("certificateNo", certificate.getCertificateNo());
            map.put("certificateStatus", certificate.getStatus());
            map.put("certificateApprovalDate", certificate.getApprovalDate());
            map.put("certificateValidUntil", certificate.getValidUntil());
        }
        return map;
    }

    private Map<String, Object> toProjectReviewRow(ProjProject project) {
        String resolvedStatus = this.resolveProjectStatus(project);
        String gateStatus = this.resolveEthicsGateStatus(project);
        LinkedHashMap<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("id", project.getId());
        map.put("projectCode", project.getCode());
        map.put("projectName", project.getName());
        map.put("leader", project.getLeader());
        map.put("department", project.getDepartment());
        map.put("projectType", project.getType());
        map.put("applyDate", project.getApplyDate());
        map.put("status", resolvedStatus);
        map.put("needsEthics", this.isProjectNeedsEthics(project));
        map.put("ethicsGateStatus", gateStatus);
        return map;
    }

    private Map<String, Object> toReviewHistoryMap(ProjProjectReview review) {
        LinkedHashMap<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("id", review.getId());
        map.put("date", review.getCreatedAt());
        map.put("reviewer", review.getReviewer());
        map.put("role", review.getReviewerRole());
        map.put("result", this.resultText(review.getResult()));
        map.put("comment", review.getComment());
        map.put("type", this.reviewType(review.getResult()));
        map.put("projectCode", review.getProjectCode());
        map.put("approvedBudget", review.getApprovedBudget());
        map.put("reviseRequirement", review.getReviseRequirement());
        return map;
    }

    private Map<String, Object> toChangeMap(ProjProjectChange change, ProjProject project) {
        LinkedHashMap<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("id", change.getId());
        map.put("projectId", change.getProjectId());
        map.put("projectName", project == null ? null : project.getName());
        map.put("projectCode", project == null ? null : project.getCode());
        map.put("department", project == null ? null : project.getDepartment());
        map.put("leader", project == null ? null : project.getLeader());
        map.put("changeType", change.getChangeType());
        map.put("changeContent", this.summarizeChangeContent(change));
        map.put("applicant", change.getApplicant());
        map.put("applyDate", change.getApplyDate());
        map.put("reason", change.getReason());
        map.put("impact", change.getImpact());
        map.put("status", change.getStatus());
        map.put("reviewComment", change.getReviewComment());
        map.put("reviewer", change.getReviewer());
        map.put("reviewTime", change.getReviewTime());
        map.put("detail", this.readAnyToMap(change.getDetailJson()));
        return map;
    }

    private Map<String, Object> toMidtermMap(ProjProjectMidterm midterm, ProjProject project) {
        LinkedHashMap<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("id", midterm.getId());
        map.put("projectId", project.getId());
        map.put("projectCode", project.getCode());
        map.put("projectName", project.getName());
        map.put("leader", project.getLeader());
        map.put("department", project.getDepartment());
        map.put("checkDate", midterm.getCheckDate());
        map.put("progress", midterm.getProgress());
        map.put("progressStatus", this.defaultIfBlank(midterm.getProgressStatus(), project.getProgressStatus()));
        map.put("status", this.defaultIfBlank(midterm.getStatus(), "pending"));
        map.put("workSummary", midterm.getWorkSummary());
        map.put("achievements", midterm.getAchievements());
        map.put("problems", midterm.getProblems());
        map.put("solutions", midterm.getSolutions());
        map.put("receivedFunds", midterm.getReceivedFunds());
        map.put("spentFunds", midterm.getSpentFunds());
        map.put("fundDetails", this.readListMap(midterm.getFundDetailsJson()));
        map.put("fundUsageNote", midterm.getFundUsageNote());
        map.put("futurePlan", midterm.getFuturePlan());
        map.put("expectedCompletionDate", midterm.getExpectedCompletionDate());
        map.put("needExtension", midterm.getNeedExtension());
        map.put("extensionReason", midterm.getExtensionReason());
        map.put("reportFile", this.readListMap(midterm.getReportFileJson()));
        map.put("attachments", this.readListMap(midterm.getAttachmentsJson()));
        map.put("progressEval", midterm.getProgressEval());
        map.put("reviewComment", midterm.getReviewComment());
        return map;
    }

    private Map<String, Object> toFinishMap(ProjProjectFinish finish, ProjProject project) {
        LinkedHashMap<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("id", finish.getId());
        map.put("projectId", project.getId());
        map.put("projectCode", project.getCode());
        map.put("projectName", project.getName());
        map.put("leader", project.getLeader());
        map.put("department", project.getDepartment());
        map.put("submitDate", finish.getSubmitDate());
        map.put("actualEndDate", finish.getActualEndDate());
        map.put("status", finish.getStatus());
        map.put("objectiveCompletion", finish.getObjectiveCompletion());
        map.put("achievements", finish.getAchievements());
        map.put("budget", finish.getBudget());
        map.put("spent", finish.getSpent());
        map.put("score", finish.getScore());
        map.put("reviewComment", finish.getReviewComment());
        map.put("achievementEval", finish.getAchievementEval());
        map.put("detail", this.readAnyToMap(finish.getPayloadJson()));
        return map;
    }

    private Map<String, Object> toReportMap(ProjProjectReport report) {
        LinkedHashMap<String, Object> map = new LinkedHashMap<String, Object>();
        Map<String, Object> detail = this.readAnyToMap(report.getPayloadJson());
        map.put("id", report.getId());
        map.put("projectId", report.getProjectId());
        map.put("title", report.getTitle());
        map.put("reportDate", report.getReportDate());
        map.put("submitter", report.getSubmitter());
        map.put("status", report.getStatus());
        map.put("content", report.getContent());
        map.put("detail", detail);
        map.put("reviewComment", this.asString(detail.get("reviewComment")));
        map.put("reviewer", this.asString(detail.get("reviewer")));
        map.put("reviewerRole", this.asString(detail.get("reviewerRole")));
        map.put("reviewTime", this.asString(detail.get("reviewTime")));
        return map;
    }

    private Map<String, Object> toDocumentMap(ProjProjectDocument document) {
        LinkedHashMap<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("id", document.getId());
        map.put("projectId", document.getProjectId());
        map.put("name", document.getName());
        map.put("type", document.getType());
        map.put("size", this.formatFileSize(document.getFileSize()));
        map.put("fileSize", document.getFileSize());
        map.put("uploader", document.getUploader());
        map.put("uploadDate", document.getUploadDate());
        return map;
    }

    private void applyApprovedChangeToProject(ProjProjectChange change, ProjProject project) {
        BigDecimal newTotalBudget;
        LocalDate newEndDate;
        Map<String, Object> detail = this.readAnyToMap(change.getDetailJson());
        String changeType = this.defaultIfBlank(change.getChangeType(), "other");
        if ("extension".equals(changeType) && (newEndDate = this.asLocalDate(detail.get("newEndDate"))) != null) {
            project.setEndDate(newEndDate);
        }
        if ("budget".equals(changeType) && (newTotalBudget = this.asDecimal(detail.get("newTotalBudget"))) != null) {
            project.setBudget(newTotalBudget);
        }
        if ("content".equals(changeType)) {
            String newObjectives;
            String contentAdjustment = this.asString(detail.get("contentAdjustment"));
            if (StringUtils.hasText((String)contentAdjustment)) {
                project.setContent(contentAdjustment);
            }
            if (StringUtils.hasText((String)(newObjectives = this.asString(detail.get("newObjectives"))))) {
                project.setObjectives(newObjectives);
            }
        }
        project.setStatus("processing");
        if ("content".equals(changeType) || "extension".equals(changeType)) {
            this.ensureEthicsApplicationForProject(project, "change", detail);
        }
    }

    private String generateEthicsApplicationNo(Long projectId) {
        long seed;
        long l = seed = projectId == null ? 0L : projectId;
        String value;
        while (!this.ethApplicationRepository.findByApplicationNo(value = "ETH-AUTO-" + LocalDateTime.now().toString().replace(":", "").replace("-", "").replace(".", "").replace("T", "") + "-" + String.format("%04d", seed % 10000L)).isEmpty()) {
            ++seed;
        }
        return value;
    }

    private String buildEthicsTriggerRemark(String origin, String triggerType, Map<String, Object> payload) {
        String keys;
        StringBuilder sb = new StringBuilder();
        if (StringUtils.hasText((String)origin)) {
            sb.append(origin).append('\n');
        }
        sb.append("Auto-created from project ").append("change".equals(triggerType) ? "change" : "create").append(" at ").append(LocalDateTime.now().toString().replace('T', ' ')).append("; waiting for researcher submission to ethics secretary");
        if (payload != null && !payload.isEmpty() && StringUtils.hasText((String)(keys = payload.keySet().stream().limit(8L).collect(Collectors.joining(","))))) {
            sb.append(" (payload keys: ").append(keys).append(')');
        }
        return sb.toString();
    }

    private String currentUsername() {
        return CurrentUserUtils.currentUsername();
    }

    private String currentRole() {
        return CurrentUserUtils.currentRole();
    }

    private String currentDisplayName() {
        return CurrentUserUtils.currentDisplayName((SysUserRepository)this.sysUserRepository);
    }

    private void assertProjectReadPermission() {
        String role = this.currentRole();
        if (!PROJECT_DATA_READ_ROLES.contains(role)) {
            throw new BizException(403, "Current role has no permission to access project module");
        }
    }

    private void assertProjectReadable(ProjProject project) {
        this.assertProjectReadPermission();
        if (!this.canReadProject(project)) {
            throw new BizException(403, "No permission to access this project");
        }
    }

    private void assertProjectManagePermission(ProjProject project) {
        this.assertProjectReadPermission();
        if (!this.canManageProject(project)) {
            throw new BizException(403, "No permission to modify this project");
        }
    }

    private void assertProjectReviewStagePermission(ProjProject project) {
        String role = this.currentRole();
        if ("admin".equals(role)) {
            return;
        }
        String status = this.defaultIfBlank(project.getStatus(), "draft");
        if ("applying".equals(status) && !"department_head".equals(role)) {
            throw new BizException(403, "Current role has no permission to review project application");
        }
        if ("pending".equals(status) && !"research_manager".equals(role)) {
            throw new BizException(403, "Current role has no permission to review project approval");
        }
    }

    private boolean canReadProject(ProjProject project) {
        if (project == null) {
            return false;
        }
        String role = this.currentRole();
        if (ROLE_FINANCE_STAFF.equals(role)) {
            return true;
        }
        boolean owner = this.isProjectOwner(project);
        boolean baseAllowed = "admin".equals(role) || "research_manager".equals(role) ? true : ("department_head".equals(role) ? this.sameDepartment(project.getDepartment()) : ("researcher".equals(role) ? owner : false));
        return baseAllowed && this.roleDataScopeService.canAccessDepartment(project.getDepartment(), owner);
    }

    private boolean canManageProject(ProjProject project) {
        if (project == null) {
            return false;
        }
        String role = this.currentRole();
        boolean owner = this.isProjectOwner(project);
        boolean baseAllowed = "research_manager".equals(role) ? true : ("department_head".equals(role) ? this.sameDepartment(project.getDepartment()) : ("researcher".equals(role) ? owner : false));
        return baseAllowed && this.roleDataScopeService.canAccessDepartment(project.getDepartment(), owner);
    }

    private boolean isProjectOwner(ProjProject project) {
        String username = this.currentUsername();
        String displayName = this.currentDisplayName();
        if (StringUtils.hasText((String)project.getCreatedBy()) && project.getCreatedBy().equals(username)) {
            return true;
        }
        if (StringUtils.hasText((String)project.getLeader()) && (project.getLeader().equals(displayName) || project.getLeader().equals(username))) {
            return true;
        }
        List<Map<String, Object>> members = this.normalizeMembers(this.readListMap(project.getMembersJson()));
        for (Map<String, Object> member : members) {
            String name = this.trimToNull(this.asString(member.get("name")));
            String memberUsername = this.trimToNull(this.asString(member.get("username")));
            if (StringUtils.hasText((String)name) && (name.equals(displayName) || name.equals(username))) {
                return true;
            }
            if (!StringUtils.hasText((String)memberUsername) || !memberUsername.equals(username)) continue;
            return true;
        }
        return false;
    }

    private boolean sameDepartment(String department) {
        String currentDepartment = this.currentDepartment();
        return StringUtils.hasText((String)currentDepartment) && currentDepartment.equals(this.trimToNull(department));
    }

    private String currentDepartment() {
        return this.currentUser().map(SysUser::getDepartment).orElse(null);
    }

    private Optional<SysUser> currentUser() {
        String username = this.currentUsername();
        if (!StringUtils.hasText((String)username) || "system".equals(username)) {
            return Optional.empty();
        }
        return this.sysUserRepository.findByUsernameAndDeletedFalse(username);
    }

    private void assertProjectSubmitPermission(String action) {
        String role = this.currentRole();
        if (!PROJECT_SUBMIT_ROLES.contains(role)) {
            throw new BizException(403, "Current role has no permission to submit " + action);
        }
    }

    private void assertProjectReviewPermission(String action) {
        String role = this.currentRole();
        if ("admin".equals(role)) {
            return;
        }
        if ("project".equals(action) || "project process engine".equals(action)) {
            if (!PROJECT_REVIEW_ROLES.contains(role)) {
                throw new BizException(403, "Current role has no permission to review " + action);
            }
            return;
        }
        if (!PROJECT_LIFECYCLE_REVIEW_ROLES.contains(role)) {
            throw new BizException(403, "Current role has no permission to review " + action);
        }
    }

    private void assertProjectSubmitAllowed(ProjProject project, String action) {
        String status = this.defaultIfBlank(project.getStatus(), "draft");
        if ("applying".equals(status) || "pending".equals(status) || "completed".equals(status) || "terminated".equals(status) || "archived".equals(status) || "ethics_pending".equals(status) || "suspended".equals(status)) {
            throw new BizException(400, "Current project status does not allow " + action);
        }
    }

    private void assertReportSubmitPermission() {
        String role = this.currentRole();
        if (!REPORT_SUBMIT_ROLES.contains(role)) {
            throw new BizException(403, "Current role has no permission to submit project reports");
        }
    }

    private void assertReportReviewPermission() {
        String role = this.currentRole();
        if ("admin".equals(role)) {
            return;
        }
        if (!PROJECT_LIFECYCLE_REVIEW_ROLES.contains(role)) {
            throw new BizException(403, "Current role has no permission to review project reports");
        }
    }

    private void assertReportSubmitAllowedProject(ProjProject project) {
        String status = this.defaultIfBlank(project.getStatus(), "draft");
        if ("applying".equals(status) || "pending".equals(status) || "completed".equals(status) || "terminated".equals(status) || "archived".equals(status) || "ethics_pending".equals(status) || "suspended".equals(status)) {
            throw new BizException(400, "Current project status does not allow report submit");
        }
    }

    private void assertReportEditable(ProjProjectReport report) {
        String status = this.defaultIfBlank(report.getStatus(), "draft");
        if (!REPORT_EDITABLE_STATUS.contains(status)) {
            throw new BizException(400, "Only draft/revise report can be edited or submitted");
        }
    }

    private String normalizeReportEditableStatus(Object rawStatus, String fallback) {
        String status = this.trimToNull(this.asString(rawStatus));
        if (!StringUtils.hasText((String)status)) {
            return this.defaultIfBlank(fallback, "draft");
        }
        if (REPORT_EDITABLE_STATUS.contains(status)) {
            return status;
        }
        return this.defaultIfBlank(fallback, "draft");
    }

    private Map<String, Object> buildReportPayload(Map<String, Object> payload, String existingPayloadJson) {
        Map<String, Object> detail = this.readAnyToMap(existingPayloadJson);
        detail.putAll(this.readAnyToMap(payload));
        detail.put("lastModifiedBy", this.currentDisplayName());
        detail.put("lastModifiedRole", this.currentRole());
        detail.put("lastModifiedAt", LocalDateTime.now().toString().replace('T', ' '));
        return detail;
    }

    private Path resolveStorageRoot() {
        Path path = Paths.get(this.storagePath, new String[0]);
        if (!path.isAbsolute()) {
            path = Paths.get(System.getProperty("user.dir"), new String[0]).resolve(path).normalize();
        }
        return path;
    }

    private String generateTempCode() {
        return "TMP" + System.currentTimeMillis();
    }

    private String generateFormalCode(Long projectId) {
        int year = LocalDate.now().getYear();
        String suffix = String.format("%04d", projectId % 10000L);
        return "PRJ" + year + suffix;
    }

    private List<ProjProject> listReviewableProjects() {
        return this.projectRepository.findAll(Sort.by((Sort.Direction)Sort.Direction.DESC, (String[])new String[]{"id"})).stream().filter(project -> !NON_REVIEWABLE_PROJECT_STATUS.contains(project.getStatus())).toList();
    }

    private boolean notMatchProjectName(ProjProject project, String projectName) {
        return StringUtils.hasText((String)projectName) && !this.containsIgnoreCase(project.getName(), projectName);
    }

    private boolean notMatchLeader(ProjProject project, String leader) {
        return StringUtils.hasText((String)leader) && !this.containsIgnoreCase(project.getLeader(), leader);
    }

    private boolean notMatchStatus(String status, String rowStatus) {
        return StringUtils.hasText((String)status) && !status.equals(rowStatus);
    }

    private int parsePageSize(Map<String, String> queryParams, int defaultValue) {
        int value = this.parseInt(queryParams.get("pageSize"), -1);
        if (value <= 0) {
            value = this.parseInt(queryParams.get("size"), -1);
        }
        if (value <= 0) {
            value = defaultValue;
        }
        return value;
    }

    private int parseInt(String value, int defaultValue) {
        return ServiceValueParser.parseInt((String)value, (int)defaultValue);
    }

    private Integer parseNullableInt(String value) {
        return ServiceValueParser.parseNullableInt((String)value);
    }

    private String trimToNull(String value) {
        return ServiceValueParser.trimToNull((String)value);
    }

    private String asString(Object value) {
        return ServiceValueParser.asString((Object)value);
    }

    private Long asLong(Object value) {
        return ServiceValueParser.asLong((Object)value);
    }

    private int asInt(Object value, int defaultValue) {
        return ServiceValueParser.asInt((Object)value, (int)defaultValue);
    }

    private BigDecimal asDecimal(Object value) {
        return ServiceValueParser.asDecimal((Object)value);
    }

    private BigDecimal defaultDecimal(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private int defaultInt(Integer value, int defaultValue) {
        return value == null ? defaultValue : value;
    }

    private Boolean asBoolean(Object value) {
        return ServiceValueParser.asBoolean((Object)value);
    }

    private LocalDate asLocalDate(Object value) {
        return ServiceValueParser.asLocalDate((Object)value);
    }

    private List<?> asList(Object value) {
        if (value instanceof List) {
            List<?> list = (List<?>)value;
            return list;
        }
        return Collections.emptyList();
    }

    private List<Long> asLongList(Object value) {
        return ServiceValueParser.asLongList((Object)value);
    }

    private String requiredText(Object value, String message) {
        String text = this.asString(value);
        if (!StringUtils.hasText((String)text)) {
            throw new BizException(400, message);
        }
        return text.trim();
    }

    private boolean containsIgnoreCase(String source, String keyword) {
        return ServiceValueParser.containsIgnoreCase((String)source, (String)keyword);
    }

    private <T> List<T> slice(List<T> data, int page, int pageSize) {
        return ServiceValueParser.slice(data, (int)page, (int)pageSize);
    }

    private List<Map<String, Object>> readListMap(String json) {
        return ServiceValueParser.readListMap((String)json, (ObjectMapper)this.objectMapper, LIST_MAP_TYPE);
    }

    private List<Map<String, Object>> readAnyToListMap(Object value) {
        return ServiceValueParser.readAnyToListMap((Object)value, (ObjectMapper)this.objectMapper, LIST_MAP_TYPE);
    }

    private Map<String, Object> readAnyToMap(Object value) {
        String text;
        if (value == null) {
            return new LinkedHashMap<String, Object>();
        }
        if (value instanceof Map) {
            Map<String, Object> source = (Map<String, Object>)value;
            Map<String, Object> map = new LinkedHashMap<String, Object>();
            source.forEach((k, v) -> map.put(String.valueOf(k), v));
            return map;
        }
        if (value instanceof String && StringUtils.hasText((String)(text = (String)value))) {
            try {
                return this.objectMapper.readValue(text, new TypeReference<Map<String, Object>>() {
                });
            }
            catch (JsonProcessingException ex) {
                return new LinkedHashMap<String, Object>();
            }
        }
        return new LinkedHashMap<String, Object>();
    }

    private String writeJson(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return this.objectMapper.writeValueAsString(value);
        }
        catch (JsonProcessingException ex) {
            return null;
        }
    }

    private List<Map<String, Object>> normalizeMembers(List<Map<String, Object>> members) {
        ArrayList<Map<String, Object>> normalized = new ArrayList<Map<String, Object>>();
        int seq = 1;
        for (Map<String, Object> member : members) {
            LinkedHashMap<String, Object> item = new LinkedHashMap<String, Object>(member);
            Long id = this.asLong(item.get("id"));
            if (id == null) {
                id = Long.valueOf(seq);
            }
            item.put("id", id);
            if (!item.containsKey("status") || !StringUtils.hasText((String)this.asString(item.get("status")))) {
                item.put("status", "active");
            }
            if (!item.containsKey("joinDate") || !StringUtils.hasText((String)this.asString(item.get("joinDate")))) {
                item.put("joinDate", LocalDate.now().toString());
            }
            normalized.add(item);
            ++seq;
        }
        return normalized;
    }

    private long nextMemberId(List<Map<String, Object>> members) {
        long max = 0L;
        for (Map<String, Object> member : members) {
            Long id = this.asLong(member.get("id"));
            if (id == null || id <= max) continue;
            max = id;
        }
        return max + 1L;
    }

    private int calcExpectedProgress(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null || !endDate.isAfter(startDate)) {
            return 0;
        }
        LocalDate today = LocalDate.now();
        if (today.isBefore(startDate)) {
            return 0;
        }
        if (today.isAfter(endDate)) {
            return 100;
        }
        long totalDays = ChronoUnit.DAYS.between(startDate, endDate);
        long passedDays = ChronoUnit.DAYS.between(startDate, today);
        if (totalDays <= 0L) {
            return 0;
        }
        double ratio = (double)passedDays / (double)totalDays;
        return (int)Math.round(ratio * 100.0);
    }

    private long calcRemainDays(LocalDate endDate) {
        if (endDate == null) {
            return 0L;
        }
        return ChronoUnit.DAYS.between(LocalDate.now(), endDate);
    }

    private String resolveProgressStatus(ProjProject project, int deviation) {
        if (StringUtils.hasText((String)project.getProgressStatus())) {
            String status = project.getProgressStatus();
            if (List.of("ahead", "ontrack", "delayed", "warning").contains(status)) {
                return status;
            }
        }
        if (deviation >= 10) {
            return "ahead";
        }
        if (deviation >= -10) {
            return "ontrack";
        }
        if (deviation >= -20) {
            return "delayed";
        }
        return "warning";
    }

    private String normalizeArchiveStatus(String projectStatus) {
        if ("completed".equals(projectStatus)) {
            return "finished";
        }
        if ("archived".equals(projectStatus)) {
            return "archived";
        }
        if ("terminated".equals(projectStatus)) {
            return "terminated";
        }
        return null;
    }

    private String resolveProjectArchiveRule(String archiveStatus) {
        return switch (this.defaultIfBlank(archiveStatus, "")) {
            case "finished" -> "\u7ed3\u9898\u9a8c\u6536\u901a\u8fc7\u540e\u53ef\u53d1\u8d77\u5f52\u6863";
            case "archived" -> "\u5df2\u5f52\u6863\uff0c\u4e0d\u53ef\u91cd\u590d\u5f52\u6863";
            case "terminated" -> "\u7ec8\u6b62\u9879\u76ee\u6309\u7ec8\u6b62\u89c4\u5219\u5f52\u6863";
            default -> "\u9879\u76ee\u5f52\u6863\u89c4\u5219\u672a\u914d\u7f6e";
        };
    }

    private Map<String, Object> processNode(String code, String name, String path, String description, long pendingCount, int order) {
        LinkedHashMap<String, Object> node = new LinkedHashMap<String, Object>();
        node.put("code", code);
        node.put("name", name);
        node.put("path", path);
        node.put("description", description);
        node.put("pendingCount", pendingCount);
        node.put("order", order);
        node.put("enabled", true);
        return node;
    }

    private long totalOf(Map<String, Object> pageResult) {
        Long total = this.asLong(pageResult == null ? null : pageResult.get("total"));
        return total == null ? 0L : total;
    }

    private List<Map<String, Object>> loadProjectReviewEngineTasks(String projectName, String leader, String status) {
        LinkedHashMap<String, String> params = new LinkedHashMap<String, String>();
        params.put("page", "1");
        params.put("pageSize", "2000");
        if (StringUtils.hasText((String)projectName)) {
            params.put("projectName", projectName);
        }
        if (StringUtils.hasText((String)leader)) {
            params.put("leader", leader);
        }
        if (StringUtils.hasText((String)status)) {
            params.put("status", status);
        }
        List<Map<String, Object>> rows = this.readAnyToListMap(this.listProjectReview(params).get("list"));
        ArrayList<Map<String, Object>> tasks = new ArrayList<Map<String, Object>>();
        for (Map<String, Object> row : rows) {
            String rowStatus = this.asString(row.get("status"));
            LinkedHashMap<String, Object> task = new LinkedHashMap<String, Object>();
            task.put("nodeCode", "project_review");
            task.put("nodeName", "\u9879\u76ee\u5ba1\u6838");
            task.put("nodePath", "/project/review");
            task.put("recordId", this.asLong(row.get("id")));
            task.put("projectId", this.asLong(row.get("id")));
            task.put("projectCode", this.asString(row.get("projectCode")));
            task.put("projectName", this.asString(row.get("projectName")));
            task.put("leader", this.asString(row.get("leader")));
            task.put("department", this.asString(row.get("department")));
            task.put("status", rowStatus);
            task.put("submittedAt", this.asString(row.get("applyDate")));
            task.put("title", "\u9879\u76ee\u5ba1\u6838");
            task.put("actionPath", "/project/review/" + this.asString(row.get("id")));
            tasks.add(task);
        }
        return tasks;
    }

    private List<Map<String, Object>> loadReportReviewEngineTasks(String projectName, String leader, String status) {
        LinkedHashMap<String, String> params = new LinkedHashMap<String, String>();
        params.put("page", "1");
        params.put("pageSize", "2000");
        if (StringUtils.hasText((String)projectName)) {
            params.put("projectName", projectName);
        }
        if (StringUtils.hasText((String)leader)) {
            params.put("leader", leader);
        }
        if (StringUtils.hasText((String)status)) {
            params.put("status", status);
        }
        List<Map<String, Object>> rows = this.readAnyToListMap(this.listProjectReportReview(params).get("list"));
        ArrayList<Map<String, Object>> tasks = new ArrayList<Map<String, Object>>();
        for (Map<String, Object> row : rows) {
            LinkedHashMap<String, Object> task = new LinkedHashMap<String, Object>();
            task.put("nodeCode", "report_review");
            task.put("nodeName", "\u8fdb\u5c55\u62a5\u544a\u5ba1\u6838");
            task.put("nodePath", "/project/report-review");
            task.put("recordId", this.asLong(row.get("id")));
            task.put("projectId", this.asLong(row.get("projectId")));
            task.put("projectCode", this.asString(row.get("projectCode")));
            task.put("projectName", this.asString(row.get("projectName")));
            task.put("leader", this.asString(row.get("leader")));
            task.put("department", this.asString(row.get("department")));
            task.put("status", this.asString(row.get("status")));
            task.put("submittedAt", this.asString(row.get("reportDate")));
            task.put("title", this.defaultIfBlank(this.asString(row.get("title")), "\u8fdb\u5c55\u62a5\u544a\u5ba1\u6838"));
            task.put("actionPath", "/project/report-review");
            tasks.add(task);
        }
        return tasks;
    }

    private List<Map<String, Object>> loadMidtermEngineTasks(String projectName, String leader, String status) {
        LinkedHashMap<String, String> params = new LinkedHashMap<String, String>();
        params.put("page", "1");
        params.put("pageSize", "2000");
        if (StringUtils.hasText((String)projectName)) {
            params.put("projectName", projectName);
        }
        if (StringUtils.hasText((String)leader)) {
            params.put("leader", leader);
        }
        params.put("status", StringUtils.hasText((String)status) ? status : "pending");
        List<Map<String, Object>> rows = this.readAnyToListMap(this.listMidtermChecks(params).get("list"));
        ArrayList<Map<String, Object>> tasks = new ArrayList<Map<String, Object>>();
        for (Map<String, Object> row : rows) {
            LinkedHashMap<String, Object> task = new LinkedHashMap<String, Object>();
            task.put("nodeCode", "midterm_check");
            task.put("nodeName", "\u4e2d\u671f\u68c0\u67e5");
            task.put("nodePath", "/project/midterm-list");
            task.put("recordId", this.asLong(row.get("recordId")));
            task.put("projectId", this.asLong(row.get("projectId")));
            task.put("projectCode", this.asString(row.get("projectCode")));
            task.put("projectName", this.asString(row.get("projectName")));
            task.put("leader", this.asString(row.get("leader")));
            task.put("department", this.asString(row.get("department")));
            task.put("status", this.asString(row.get("status")));
            task.put("submittedAt", this.asString(row.get("checkDate")));
            task.put("title", "\u4e2d\u671f\u68c0\u67e5\u5ba1\u6838");
            task.put("actionPath", "/project/midterm-list");
            tasks.add(task);
        }
        return tasks;
    }

    private List<Map<String, Object>> loadChangeEngineTasks(String projectName, String status) {
        LinkedHashMap<String, String> params = new LinkedHashMap<String, String>();
        params.put("page", "1");
        params.put("pageSize", "2000");
        if (StringUtils.hasText((String)projectName)) {
            params.put("projectName", projectName);
        }
        params.put("status", StringUtils.hasText((String)status) ? status : "pending");
        List<Map<String, Object>> rows = this.readAnyToListMap(this.listProjectChangeApprovals(params).get("list"));
        ArrayList<Map<String, Object>> tasks = new ArrayList<Map<String, Object>>();
        for (Map<String, Object> row : rows) {
            LinkedHashMap<String, Object> task = new LinkedHashMap<String, Object>();
            task.put("nodeCode", "change_approval");
            task.put("nodeName", "\u53d8\u66f4\u5ba1\u6279");
            task.put("nodePath", "/project/change-approval");
            task.put("recordId", this.asLong(row.get("id")));
            task.put("projectId", this.asLong(row.get("projectId")));
            task.put("projectCode", this.asString(row.get("projectCode")));
            task.put("projectName", this.asString(row.get("projectName")));
            task.put("leader", this.asString(row.get("applicant")));
            task.put("department", this.asString(row.get("department")));
            task.put("status", this.asString(row.get("status")));
            task.put("submittedAt", this.asString(row.get("applyDate")));
            task.put("title", this.defaultIfBlank(this.asString(row.get("reason")), "\u9879\u76ee\u53d8\u66f4\u5ba1\u6279"));
            task.put("actionPath", "/project/change-approval");
            tasks.add(task);
        }
        return tasks;
    }

    private List<Map<String, Object>> loadFinishEngineTasks(String projectName, String status) {
        LinkedHashMap<String, String> params = new LinkedHashMap<String, String>();
        params.put("page", "1");
        params.put("pageSize", "2000");
        if (StringUtils.hasText((String)projectName)) {
            params.put("projectName", projectName);
        }
        params.put("status", StringUtils.hasText((String)status) ? status : "pending");
        List<Map<String, Object>> rows = this.readAnyToListMap(this.listProjectFinish(params).get("list"));
        ArrayList<Map<String, Object>> tasks = new ArrayList<Map<String, Object>>();
        for (Map<String, Object> row : rows) {
            LinkedHashMap<String, Object> task = new LinkedHashMap<String, Object>();
            task.put("nodeCode", "finish_acceptance");
            task.put("nodeName", "\u7ed3\u9898\u9a8c\u6536");
            task.put("nodePath", "/project/finish-acceptance");
            task.put("recordId", this.asLong(row.get("recordId")));
            task.put("projectId", this.asLong(row.get("projectId")));
            task.put("projectCode", this.asString(row.get("projectCode")));
            task.put("projectName", this.asString(row.get("projectName")));
            task.put("leader", this.asString(row.get("leader")));
            task.put("department", this.asString(row.get("department")));
            task.put("status", this.asString(row.get("status")));
            task.put("submittedAt", this.asString(row.get("submitDate")));
            task.put("title", "\u7ed3\u9898\u9a8c\u6536\u5ba1\u6838");
            task.put("actionPath", "/project/finish-acceptance");
            tasks.add(task);
        }
        return tasks;
    }

    private String normalizeListStatus(String status) {
        if ("completed".equals(status)) {
            return "completed";
        }
        return status;
    }

    private String getProjectStatusText(String status) {
        return switch (this.defaultIfBlank(status, "").toLowerCase(Locale.ROOT)) {
            case "draft" -> "草稿";
            case "applying" -> "待科室主任初审";
            case "pending" -> "待科研管理员审核";
            case "ethics_pending" -> "待伦理放行";
            case "processing" -> "进行中";
            case "midterm" -> "中期检查";
            case "finishing" -> "结题中";
            case "completed" -> "已完成";
            case "archived" -> "已归档";
            case "suspended" -> "已暂停";
            case "terminated" -> "已终止";
            case "rejected" -> "已驳回";
            case "revise" -> "待修改";
            default -> this.defaultIfBlank(status, "-");
        };
    }

    private String getProjectListStatusLabel(ProjProject project, String resolvedStatus, String gateStatus) {
        if (project == null) {
            return this.getProjectStatusText(resolvedStatus);
        }
        if (!this.isProjectReviewApproved(project)) {
            return this.getProjectStatusText(resolvedStatus);
        }
        if (!"pending".equals(resolvedStatus) && !"ethics_pending".equals(resolvedStatus)) {
            return this.getProjectStatusText(resolvedStatus);
        }
        boolean needsEthics = this.isProjectNeedsEthics(project);
        if ("blocked".equals(gateStatus)) {
            return this.getProjectStatusText(resolvedStatus);
        }
        boolean ethicsPassed = "passed".equals(gateStatus);
        boolean fundPassed = this.isProjectFundGatePassed(project);
        if (!needsEthics) {
            return fundPassed ? this.getProjectStatusText(resolvedStatus) : "待经费放行";
        }
        if (ethicsPassed && fundPassed) {
            return this.getProjectStatusText(resolvedStatus);
        }
        if (!ethicsPassed && !fundPassed) {
            return "待伦理、经费放行";
        }
        if (ethicsPassed && !fundPassed) {
            return "待经费放行";
        }
        if (!ethicsPassed && fundPassed) {
            return "待伦理放行";
        }
        return "待伦理、经费放行";
    }

    private boolean isProjectInReviewQueue(ProjProject project) {
        String status = this.resolveProjectStatus(project);
        if (!"applying".equals(status) && !"pending".equals(status)) {
            return false;
        }
        return !this.isProjectReviewApproved(project);
    }

    private void applyEthicsGateByRequirement(ProjProject project) {
        if (project == null) {
            return;
        }
        if (!this.isProjectNeedsEthics(project)) {
            project.setNeedsEthics(Boolean.FALSE);
            project.setEthicsGateStatus("none");
            project.setEthicsGateReason(null);
            project.setEthicsPassedAt(null);
            return;
        }
        project.setNeedsEthics(Boolean.TRUE);
        String gateStatus = this.resolveEthicsGateStatus(project);
        if ("none".equals(gateStatus)) {
            gateStatus = "pending";
        }
        project.setEthicsGateStatus(gateStatus);
        if ("passed".equals(gateStatus)) {
            project.setEthicsGateReason(null);
            return;
        }
        project.setEthicsPassedAt(null);
        if ("blocked".equals(gateStatus)) {
            if (!StringUtils.hasText((String)project.getEthicsGateReason())) {
                project.setEthicsGateReason("ETHICS_NOT_APPROVED");
            }
            return;
        }
        if (!StringUtils.hasText((String)project.getEthicsGateReason())) {
            project.setEthicsGateReason("ETHICS_NOT_SUBMITTED");
        }
    }

    private boolean isProjectNeedsEthics(ProjProject project) {
        return project != null && Boolean.TRUE.equals(project.getNeedsEthics());
    }

    private boolean isProjectEthicsGatePassed(ProjProject project) {
        return !this.isProjectNeedsEthics(project) || "passed".equals(this.resolveEthicsGateStatus(project));
    }

    private boolean isProjectFundGatePassed(ProjProject project) {
        if (project == null || project.getId() == null) {
            return false;
        }
        return this.fundBudgetRepository.findByProjectIdOrderByIdDesc(project.getId()).stream().anyMatch(budget -> "approved".equals(this.defaultIfBlank(budget.getStatus(), "").toLowerCase(Locale.ROOT)));
    }

    private boolean isProjectReviewApproved(ProjProject project) {
        if (project == null || project.getId() == null) {
            return false;
        }
        ProjProjectReview latestReview = this.projectReviewRepository.findFirstByProjectIdOrderByIdDesc(project.getId()).orElse(null);
        return latestReview != null && "pending".equals(this.defaultIfBlank(this.trimToNull(latestReview.getReviewStage()), "")) && "approved".equals(this.defaultIfBlank(latestReview.getResult(), "").toLowerCase(Locale.ROOT));
    }

    private String resolvePostProjectReviewApprovedStatus(ProjProject project) {
        if (this.isProjectNeedsEthics(project) && !this.isProjectEthicsGatePassed(project)) {
            return "ethics_pending";
        }
        if (!this.isProjectFundGatePassed(project)) {
            return "pending";
        }
        return "processing";
    }

    private String resolveEthicsGateStatus(ProjProject project) {
        if (!this.isProjectNeedsEthics(project)) {
            return "none";
        }
        String status = this.normalizeEthicsGateStatus(project == null ? null : project.getEthicsGateStatus());
        return "none".equals(status) ? "pending" : status;
    }

    private String normalizeEthicsGateStatus(String status) {
        String value = this.trimToNull(status);
        if (!StringUtils.hasText((String)value)) {
            return "none";
        }
        if ("approved".equals(value = value.toLowerCase(Locale.ROOT)) || "pass".equals(value) || "valid".equals(value)) {
            value = "passed";
        } else if ("reject".equals(value) || "rejected".equals(value) || "revoked".equals(value) || "expired".equals(value)) {
            value = "blocked";
        } else if ("waiting".equals(value) || "wait".equals(value)) {
            value = "pending";
        }
        return ETHICS_GATE_STATUS_SET.contains(value) ? value : "pending";
    }

    private String resolveProjectStatus(ProjProject project) {
        String status = this.defaultIfBlank(project == null ? null : project.getStatus(), "draft");
        if (project == null) {
            return status;
        }
        boolean needsEthics = this.isProjectNeedsEthics(project);
        String gateStatus = this.resolveEthicsGateStatus(project);
        if ("ethics_pending".equals(status)) {
            if (!needsEthics || "passed".equals(gateStatus)) {
                return this.isProjectFundGatePassed(project) ? "processing" : "pending";
            }
            if ("blocked".equals(gateStatus)) {
                return "suspended";
            }
            return "ethics_pending";
        }
        if ("suspended".equals(status)) {
            if (!needsEthics || "passed".equals(gateStatus)) {
                if (this.isProjectReviewApproved(project)) {
                    return this.isProjectFundGatePassed(project) ? "processing" : "pending";
                }
                return "suspended";
            }
            return "suspended";
        }
        if (!"applying".equals(status) && !"pending".equals(status)) {
            if (needsEthics && "blocked".equals(gateStatus) && ("processing".equals(status) || "midterm".equals(status) || "finishing".equals(status))) {
                return "suspended";
            }
            return status;
        }
        return this.resolveProjectStatusFromLatestReview(project, status, needsEthics, gateStatus);
    }

    private String resolveProjectStatusFromLatestReview(ProjProject project, String fallbackStatus, boolean needsEthics, String gateStatus) {
        String latestResult;
        Long projectId = project.getId();
        if (projectId == null) {
            return fallbackStatus;
        }
        ProjProjectReview latestReview = this.projectReviewRepository.findFirstByProjectIdOrderByIdDesc(projectId).orElse(null);
        if (latestReview == null) {
            return fallbackStatus;
        }
        String reviewStage = this.defaultIfBlank(this.trimToNull(latestReview.getReviewStage()), "");
        return switch (latestResult = this.defaultIfBlank(latestReview.getResult(), "")) {
            case "approved" -> {
                if ("applying".equals(reviewStage)) {
                    yield "pending";
                }
                if (needsEthics && !"passed".equals(gateStatus)) {
                    yield "ethics_pending";
                }
                if (!this.isProjectFundGatePassed(project)) {
                    yield "pending";
                }
                yield "processing";
            }
            case "rejected" -> "rejected";
            case "revise" -> "revise";
            default -> fallbackStatus;
        };
    }

    private String formatFileSize(Long size) {
        if (size == null || size < 0L) {
            return "0B";
        }
        if (size < 1024L) {
            return size + "B";
        }
        if (size < 0x100000L) {
            return BigDecimal.valueOf(size).divide(BigDecimal.valueOf(1024L), 2, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString() + "KB";
        }
        return BigDecimal.valueOf(size).divide(BigDecimal.valueOf(0x100000L), 2, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString() + "MB";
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

    private void removeFileSilently(String path) {
        if (!StringUtils.hasText((String)path)) {
            return;
        }
        try {
            Files.deleteIfExists(Paths.get(path, new String[0]));
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    private String resolveFileType(String filename) {
        if (!StringUtils.hasText((String)filename) || !filename.contains(".")) {
            return "other";
        }
        return filename.substring(filename.lastIndexOf(46) + 1).toLowerCase(Locale.ROOT);
    }

    private String defaultIfBlank(String value, String fallback) {
        return StringUtils.hasText((String)value) ? value : fallback;
    }

    private String resultText(String result) {
        return switch (result) {
            case "approved" -> "\u901a\u8fc7";
            case "rejected" -> "\u9a73\u56de";
            case "revise" -> "\u9700\u4fee\u6539";
            default -> result;
        };
    }

    private String reviewType(String result) {
        return switch (result) {
            case "approved" -> "success";
            case "rejected" -> "danger";
            case "revise" -> "warning";
            default -> "info";
        };
    }

    private String changeTypeText(String changeType) {
        return switch (this.defaultIfBlank(changeType, "other")) {
            case "personnel" -> "\u4eba\u5458\u53d8\u66f4";
            case "budget" -> "\u9884\u7b97\u8c03\u6574";
            case "content" -> "\u7814\u7a76\u5185\u5bb9\u8c03\u6574";
            case "extension" -> "\u9879\u76ee\u5ef6\u671f";
            default -> "\u5176\u4ed6\u53d8\u66f4";
        };
    }

    private String budgetAdjustmentTypeText(String adjustType) {
        return switch (this.defaultIfBlank(adjustType, "increase")) {
            case "increase" -> "\u9884\u7b97\u8c03\u589e";
            case "decrease" -> "\u9884\u7b97\u8c03\u51cf";
            case "transfer" -> "\u79d1\u76ee\u8c03\u5242";
            default -> this.defaultIfBlank(adjustType, "\u9884\u7b97\u8c03\u6574");
        };
    }

    private String genericStatusText(String status) {
        return switch (this.defaultIfBlank(status, "").toLowerCase(Locale.ROOT)) {
            case "draft" -> "\u8349\u7a3f";
            case "pending", "applying" -> "\u5f85\u5ba1\u6838";
            case "reviewing" -> "\u5ba1\u6838\u4e2d";
            case "approved", "completed" -> "\u5df2\u901a\u8fc7";
            case "rejected" -> "\u5df2\u9a73\u56de";
            case "revise", "revision", "resubmit" -> "\u9700\u4fee\u6539";
            case "prechecked" -> "\u5df2\u9884\u5ba1";
            case "waiting" -> "\u5f85\u4e0a\u4f1a";
            case "submitted" -> "\u5df2\u63d0\u4ea4";
            case "confirmed" -> "\u5df2\u786e\u8ba4";
            case "paid" -> "\u5df2\u652f\u4ed8";
            case "valid" -> "\u6709\u6548";
            case "revoked" -> "\u5df2\u64a4\u9500";
            case "processing" -> "\u8fdb\u884c\u4e2d";
            case "finishing" -> "\u7ed3\u9898\u4e2d";
            case "archived" -> "\u5df2\u5f52\u6863";
            case "suspended" -> "\u5df2\u6682\u505c";
            default -> this.defaultIfBlank(status, "-");
        };
    }

    private String timelineTypeByStatus(String status) {
        return switch (this.defaultIfBlank(status, "").toLowerCase(Locale.ROOT)) {
            case "approved", "completed", "confirmed", "paid", "valid" -> "success";
            case "rejected", "revoked", "suspended" -> "danger";
            case "pending", "applying", "reviewing", "prechecked", "waiting", "submitted" -> "warning";
            case "revise", "revision", "resubmit", "draft" -> "info";
            default -> "primary";
        };
    }

    private String formatAmount(BigDecimal amount) {
        BigDecimal safeAmount = this.defaultDecimal(amount);
        if (safeAmount.compareTo(BigDecimal.ZERO) == 0) {
            return "0";
        }
        return safeAmount.stripTrailingZeros().toPlainString();
    }

    private LocalDateTime atStartOfDay(LocalDate date) {
        return date == null ? null : date.atStartOfDay();
    }

    private String summarizeChangeContent(ProjProjectChange change) {
        Map<String, Object> detail = this.readAnyToMap(change.getDetailJson());
        if (detail.containsKey("contentAdjustment") && StringUtils.hasText((String)this.asString(detail.get("contentAdjustment")))) {
            return this.asString(detail.get("contentAdjustment"));
        }
        if (detail.containsKey("otherChangeDescription") && StringUtils.hasText((String)this.asString(detail.get("otherChangeDescription")))) {
            return this.asString(detail.get("otherChangeDescription"));
        }
        if (detail.containsKey("reason") && StringUtils.hasText((String)this.asString(detail.get("reason")))) {
            return this.asString(detail.get("reason"));
        }
        return this.defaultIfBlank(change.getReason(), "-");
    }

    private String extractAchievements(Map<String, Object> payload) {
        if (StringUtils.hasText((String)this.asString(payload.get("achievements")))) {
            return this.asString(payload.get("achievements"));
        }
        if (StringUtils.hasText((String)this.asString(payload.get("otherAchievements")))) {
            return this.asString(payload.get("otherAchievements"));
        }
        return this.asString(payload.get("objectiveCompletion"));
    }

    private void syncMidtermFundData(ProjProject project, ProjProjectMidterm midterm) {
        List<Map<String, Object>> fundDetails;
        if (project == null || project.getId() == null || midterm == null) {
            return;
        }
        if (midterm.getReceivedFunds() != null) {
            project.setReceived(this.defaultDecimal(midterm.getReceivedFunds()));
        }
        if (midterm.getSpentFunds() != null) {
            project.setSpent(this.defaultDecimal(midterm.getSpentFunds()));
        }
        if ((fundDetails = this.readListMap(midterm.getFundDetailsJson())).isEmpty()) {
            return;
        }
        FundBudget budget = this.fundBudgetRepository.findByProjectIdOrderByIdDesc(project.getId()).stream().findFirst().orElse(null);
        if (budget == null || budget.getId() == null) {
            return;
        }
        this.fundBudgetItemRepository.deleteByBudgetId(budget.getId());
        int sortOrder = 1;
        for (Map<String, Object> detail : fundDetails) {
            FundBudgetItem item = new FundBudgetItem();
            item.setBudgetId(budget.getId());
            item.setCategory(this.normalizeMidtermBudgetCategory(this.asString(detail.get("category"))));
            item.setBudgetAmount(this.defaultDecimal(this.asDecimal(detail.get("budgetAmount"))));
            item.setDescription(this.asString(detail.get("description")));
            item.setSortOrder(Integer.valueOf(sortOrder++));
            this.fundBudgetItemRepository.save(item);
        }
        if (midterm.getSpentFunds() != null) {
            budget.setUsedAmount(this.defaultDecimal(midterm.getSpentFunds()));
        }
        budget.setUpdatedBy(this.currentUsername());
        this.fundBudgetRepository.save(budget);
    }

    private String normalizeMidtermBudgetCategory(String category) {
        String value = this.trimToNull(category);
        if (!StringUtils.hasText((String)value)) {
            return "other";
        }
        return switch (value.toLowerCase(Locale.ROOT)) {
            case "equipment" -> "equipment";
            case "materials", "material" -> "material";
            case "testing", "test" -> "test";
            case "travel" -> "travel";
            case "conference" -> "conference";
            case "labor" -> "labor";
            case "other" -> "other";
            default -> value;
        };
    }

    private Map<String, Object> buildTimelineItem(String id, LocalDateTime date, String title, String content, String type) {
        LinkedHashMap<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("id", id);
        map.put("date", date == null ? null : date.toString().replace('T', ' '));
        map.put("title", title);
        map.put("content", content);
        map.put("type", type);
        return map;
    }

    private Map<String, Object> typeMap(String label, String value) {
        LinkedHashMap<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("label", label);
        map.put("value", value);
        return map;
    }

    private boolean isProjectSelectableDepartment(SysDept dept) {
        if (dept == null || Boolean.TRUE.equals(dept.getDeleted()) || !Integer.valueOf(1).equals(dept.getStatus())) {
            return false;
        }
        String departmentType = this.trimToNull(dept.getType());
        if (!"department".equalsIgnoreCase(departmentType)) {
            return false;
        }
        String departmentName = this.trimToNull(dept.getName());
        if (StringUtils.hasText((String)departmentName) && PROJECT_NON_APPLICANT_DEPARTMENT_NAMES.contains(departmentName)) {
            return false;
        }
        String departmentCode = this.trimToNull(dept.getCode());
        return !StringUtils.hasText((String)departmentCode) || !PROJECT_NON_APPLICANT_DEPARTMENT_CODES.contains(departmentCode.toUpperCase(Locale.ROOT));
    }

    private String resolveProjectDepartment(Map<String, Object> payload) {
        if (payload == null || payload.isEmpty()) {
            return null;
        }
        Object rawDepartment = payload.get("department");
        Object rawDepartmentId = payload.containsKey("departmentId") ? payload.get("departmentId") : payload.get("deptId");
        Object rawDepartmentCode = payload.get("departmentCode");
        return this.normalizeProjectDepartment(rawDepartment, rawDepartmentId, rawDepartmentCode);
    }

    private String normalizeProjectDepartment(Object rawDepartment, Object rawDepartmentId, Object rawDepartmentCode) {
        SysUser user;
        SysDept currentDept;
        String role;
        DepartmentCandidate candidate = this.extractDepartmentCandidate(rawDepartment, rawDepartmentId, rawDepartmentCode);
        if (!candidate.hasAnyValue()) {
            return null;
        }
        List<SysDept> selectableDepartments = this.sysDeptRepository.findByDeletedFalseOrderByParentIdAscSortAscIdAsc().stream().filter(this::isProjectSelectableDepartment).toList();
        if (candidate.id() != null) {
            for (SysDept dept : selectableDepartments) {
                if (!candidate.id().equals(dept.getId())) continue;
                return dept.getName();
            }
        }
        if (StringUtils.hasText((String)candidate.code())) {
            for (SysDept dept : selectableDepartments) {
                if (!candidate.code().equals(this.normalizeDepartmentCode(dept.getCode()))) continue;
                return dept.getName();
            }
        }
        if (StringUtils.hasText((String)candidate.name())) {
            for (SysDept dept : selectableDepartments) {
                if (!candidate.name().equals(this.normalizeDepartmentText(dept.getName())) && !candidate.name().equals(this.normalizeDepartmentCode(dept.getCode()))) continue;
                return dept.getName();
            }
        }
        if (("researcher".equals(role = this.currentRole()) || "department_head".equals(role)) && this.currentUser().isPresent() && (currentDept = this.resolveCurrentSelectableProjectDepartment(selectableDepartments, user = this.currentUser().get())) != null) {
            return currentDept.getName();
        }
        throw new BizException(400, "project department is not allowed");
    }

    private DepartmentCandidate extractDepartmentCandidate(Object rawDepartment, Object rawDepartmentId, Object rawDepartmentCode) {
        Long departmentId;
        Object departmentValue = rawDepartment;
        Object departmentIdValue = rawDepartmentId;
        Object departmentCodeValue = rawDepartmentCode;
        if (rawDepartment instanceof Map) {
            Object name;
            Map<String, Object> map = (Map<String, Object>)rawDepartment;
            if (departmentIdValue == null && map.containsKey("id")) {
                departmentIdValue = map.get("id");
            }
            if (departmentCodeValue == null && map.containsKey("code")) {
                departmentCodeValue = map.get("code");
            }
            if ((name = map.get("name")) != null) {
                departmentValue = name;
            }
        }
        if ((departmentId = this.asLong(departmentIdValue)) == null) {
            departmentId = this.asLong(departmentValue);
        }
        String departmentCode = this.normalizeDepartmentCode(this.asString(departmentCodeValue));
        String departmentName = this.normalizeDepartmentText(this.asString(departmentValue));
        if (!StringUtils.hasText((String)departmentCode) && StringUtils.hasText((String)departmentName) && departmentName.matches("[A-Za-z0-9_\\-]+")) {
            departmentCode = this.normalizeDepartmentCode(departmentName);
        }
        return new DepartmentCandidate(departmentId, departmentCode, departmentName);
    }

    private SysDept resolveCurrentSelectableProjectDepartment(List<SysDept> selectableDepartments, SysUser user) {
        String departmentName;
        if (user == null || selectableDepartments == null || selectableDepartments.isEmpty()) {
            return null;
        }
        Long deptId = user.getDeptId();
        if (deptId != null) {
            for (SysDept dept : selectableDepartments) {
                if (!deptId.equals(dept.getId())) continue;
                return dept;
            }
        }
        if (!StringUtils.hasText((String)(departmentName = this.normalizeDepartmentText(user.getDepartment())))) {
            return null;
        }
        for (SysDept dept : selectableDepartments) {
            if (!departmentName.equals(this.normalizeDepartmentText(dept.getName()))) continue;
            return dept;
        }
        return null;
    }

    private String normalizeDepartmentText(String value) {
        String normalized = this.trimToNull(this.repairMojibake(this.asString(value)));
        if (!StringUtils.hasText((String)normalized)) {
            return null;
        }
        normalized = normalized.replace('\u00a0', ' ').replace('\u3000', ' ');
        normalized = Normalizer.normalize(normalized, Normalizer.Form.NFKC);
        StringBuilder builder = new StringBuilder(normalized.length());
        for (int i = 0; i < normalized.length(); ++i) {
            char ch = normalized.charAt(i);
            int type = Character.getType(ch);
            if (type == 16 || type == 15) continue;
            builder.append(ch);
        }
        return this.trimToNull(builder.toString());
    }

    private String normalizeDepartmentCode(String value) {
        String normalized = this.normalizeDepartmentText(value);
        return StringUtils.hasText((String)normalized) ? normalized.toUpperCase(Locale.ROOT) : null;
    }

    private String repairMojibake(String value) {
        if (!StringUtils.hasText((String)value)) {
            return value;
        }
        String trimmed = value.trim();
        if (this.containsCjk(trimmed)) {
            return trimmed;
        }
        byte[] latin1Bytes = trimmed.getBytes(StandardCharsets.ISO_8859_1);
        String repaired = new String(latin1Bytes, StandardCharsets.UTF_8).trim();
        if (this.containsCjk(repaired)) {
            return repaired;
        }
        return trimmed;
    }

    private boolean containsCjk(String value) {
        if (!StringUtils.hasText((String)value)) {
            return false;
        }
        for (int i = 0; i < value.length(); ++i) {
            Character.UnicodeScript script = Character.UnicodeScript.of(value.charAt(i));
            if (script != Character.UnicodeScript.HAN) continue;
            return true;
        }
        return false;
    }

    private boolean isProjectSelectableUser(SysUser user, Set<Long> departmentDeptIds, Set<String> departmentDeptNames) {
        if (user == null) {
            return false;
        }
        Long deptId = user.getDeptId();
        if (deptId != null && deptId > 0L && departmentDeptIds.contains(deptId)) {
            return true;
        }
        String department = this.trimToNull(user.getDepartment());
        return StringUtils.hasText((String)department) && departmentDeptNames.contains(department);
    }

    private Map<String, Object> toProjectUserMap(SysUser user) {
        LinkedHashMap<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("id", user.getId());
        map.put("username", user.getUsername());
        map.put("name", user.getName());
        map.put("department", user.getDepartment());
        map.put("deptId", user.getDeptId());
        map.put("role", user.getRole());
        map.put("phone", user.getPhone());
        map.put("email", user.getEmail());
        map.put("status", user.getStatus());
        return map;
    }

    private List<Map<String, Object>> loadProjectDictOptions(String dictCode, List<Map<String, Object>> defaults) {
        List<SysDictData> dictData;
        Optional<SysDictType> dictType = this.sysDictTypeRepository.findByCodeAndDeletedFalseAndStatus(dictCode, Integer.valueOf(1));
        if (dictType.isPresent() && !(dictData = this.sysDictDataRepository.findByDictTypeIdAndDeletedFalseAndStatusOrderBySortAscIdAsc(((SysDictType)dictType.get()).getId(), Integer.valueOf(1))).isEmpty()) {
            return dictData.stream().filter(data -> StringUtils.hasText((String)data.getValue())).map(data -> this.typeMap(this.defaultIfBlank(data.getLabel(), data.getValue()), data.getValue())).toList();
        }
        return defaults;
    }

    private List<Map<String, Object>> defaultProjectTypeOptions() {
        return List.of(this.typeMap("\u91cd\u70b9\u9879\u76ee", "key"), this.typeMap("\u4e00\u822c\u9879\u76ee", "normal"));
    }

    private List<Map<String, Object>> defaultProjectLevelOptions() {
        return List.of(this.typeMap("\u56fd\u5bb6\u7ea7", "national"), this.typeMap("\u7701\u7ea7", "provincial"), this.typeMap("\u5e02\u7ea7", "municipal"), this.typeMap("\u9662\u7ea7", "hospital"));
    }

    @Override
    public byte[] exportProgressMonitor(Map<String, String> queryParams) {
        this.assertProjectReadPermission();
        String projectName = this.trimToNull(queryParams.get("projectName"));
        String progressStatus = this.trimToNull(queryParams.get("progressStatus"));
        String department = this.trimToNull(queryParams.get("department"));

        List<Map<String, Object>> rows = new ArrayList<>();
        for (ProjProject project : this.projectRepository.findAll(Sort.by(Sort.Direction.DESC, "id"))) {
            String projectStatus;
            if (!this.canReadProject(project)
                    || PROGRESS_MONITOR_EXCLUDED_PROJECT_STATUS.contains(projectStatus = this.resolveProjectStatus(project))
                    || (StringUtils.hasText(projectName) && !this.containsIgnoreCase(project.getName(), projectName))
                    || (StringUtils.hasText(department) && !this.containsIgnoreCase(project.getDepartment(), department))) {
                continue;
            }
            int progress = this.defaultInt(project.getProgress(), 0);
            int expected = this.calcExpectedProgress(project.getStartDate(), project.getEndDate());
            int deviation = progress - expected;
            String status = this.resolveProgressStatus(project, deviation);
            if (StringUtils.hasText(progressStatus) && !progressStatus.equals(status)) {
                continue;
            }
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("projectCode", project.getCode());
            row.put("projectName", project.getName());
            row.put("leader", project.getLeader());
            row.put("department", project.getDepartment());
            row.put("progress", progress);
            row.put("expectedProgress", expected);
            row.put("deviation", deviation);
            row.put("progressStatus", status);
            row.put("endDate", project.getEndDate());
            row.put("remainDays", this.calcRemainDays(project.getEndDate()));
            rows.add(row);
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

            CellStyle percentStyle = wb.createCellStyle();
            percentStyle.cloneStyleFrom(dataStyle);
            percentStyle.setAlignment(HorizontalAlignment.CENTER);

            CellStyle warningStyle = wb.createCellStyle();
            warningStyle.cloneStyleFrom(dataStyle);
            Font warningFont = wb.createFont();
            warningFont.setColor(IndexedColors.RED.getIndex());
            warningStyle.setFont(warningFont);

            Sheet sheet = wb.createSheet("\u9879\u76ee\u8fdb\u5ea6\u76d1\u63a7");

            String[] headers = {"\u5e8f\u53f7", "\u9879\u76ee\u7f16\u53f7", "\u9879\u76ee\u540d\u79f0", "\u8d1f\u8d23\u4eba", "\u79d1\u5ba4",
                    "\u5f53\u524d\u8fdb\u5ea6(%)", "\u8ba1\u5212\u8fdb\u5ea6(%)", "\u504f\u5dee(%)", "\u72b6\u6001", "\u622a\u6b62\u65e5\u671f", "\u5269\u4f59\u5929\u6570"};
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            java.util.Map<String, String> statusMap = Map.of(
                    "ahead", "\u8d85\u524d",
                    "ontrack", "\u6b63\u5e38",
                    "delayed", "\u6ede\u540e",
                    "warning", "\u9884\u8b66"
            );

            int rowIdx = 1;
            for (Map<String, Object> row : rows) {
                Row dataRow = sheet.createRow(rowIdx++);
                setExcelCell(dataRow, 0, rowIdx - 1, dataStyle);
                setExcelCell(dataRow, 1, asString(row.get("projectCode")), dataStyle);
                setExcelCell(dataRow, 2, asString(row.get("projectName")), dataStyle);
                setExcelCell(dataRow, 3, asString(row.get("leader")), dataStyle);
                setExcelCell(dataRow, 4, asString(row.get("department")), dataStyle);
                setExcelCell(dataRow, 5, asString(row.get("progress")) + "%", percentStyle);
                setExcelCell(dataRow, 6, asString(row.get("expectedProgress")) + "%", percentStyle);
                String deviationText = (row.get("deviation") instanceof Number n && n.intValue() >= 0 ? "+" : "") + asString(row.get("deviation")) + "%";
                CellStyle devStyle = row.get("deviation") instanceof Number n && n.intValue() < -20 ? warningStyle : dataStyle;
                setExcelCell(dataRow, 7, deviationText, devStyle);
                setExcelCell(dataRow, 8, statusMap.getOrDefault(asString(row.get("progressStatus")), asString(row.get("progressStatus"))), dataStyle);
                setExcelCell(dataRow, 9, asString(row.get("endDate")), dataStyle);
                setExcelCell(dataRow, 10, asString(row.get("remainDays")) + "\u5929", dataStyle);
            }

            sheet.setColumnWidth(0, 2000);
            sheet.setColumnWidth(1, 4200);
            sheet.setColumnWidth(2, 7500);
            sheet.setColumnWidth(3, 3200);
            sheet.setColumnWidth(4, 4200);
            sheet.setColumnWidth(5, 4200);
            sheet.setColumnWidth(6, 4200);
            sheet.setColumnWidth(7, 3200);
            sheet.setColumnWidth(8, 3200);
            sheet.setColumnWidth(9, 4200);
            sheet.setColumnWidth(10, 3200);

            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            wb.write(bos);
            return bos.toByteArray();
        } catch (IOException e) {
            throw new BizException(500, "\u751f\u6210\u8fdb\u5ea6\u76d1\u63a7Excel\u5931\u8d25: " + e.getMessage());
        }
    }

    @Override
    public byte[] exportProjectArchive(Map<String, String> queryParams) {
        this.assertProjectReadPermission();
        String projectName = this.trimToNull(queryParams.get("projectName"));
        String leader = this.trimToNull(queryParams.get("leader"));
        String status = this.trimToNull(queryParams.get("status"));
        Integer archiveYear = this.parseNullableInt(queryParams.get("archiveYear"));

        List<Map<String, Object>> rows = new ArrayList<>();
        for (ProjProject project : this.projectRepository.findAll(Sort.by(Sort.Direction.DESC, "id"))) {
            String archiveStatus;
            if (!this.canReadProject(project)
                    || (archiveStatus = this.normalizeArchiveStatus(project.getStatus())) == null
                    || (StringUtils.hasText(projectName) && !this.containsIgnoreCase(project.getName(), projectName))
                    || (StringUtils.hasText(leader) && !this.containsIgnoreCase(project.getLeader(), leader))
                    || (StringUtils.hasText(status) && !status.equals(archiveStatus))
                    || (archiveYear != null && project.getArchiveDate() != null && project.getArchiveDate().getYear() != archiveYear.intValue())) {
                continue;
            }
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("projectCode", project.getCode());
            row.put("projectName", project.getName());
            row.put("leader", project.getLeader());
            row.put("department", project.getDepartment());
            row.put("projectType", project.getType());
            row.put("startDate", project.getStartDate());
            row.put("endDate", project.getEndDate());
            row.put("archiveDate", project.getArchiveDate());
            row.put("status", archiveStatus);
            rows.add(row);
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

            CellStyle centerStyle = wb.createCellStyle();
            centerStyle.cloneStyleFrom(dataStyle);
            centerStyle.setAlignment(HorizontalAlignment.CENTER);

            Sheet sheet = wb.createSheet("\u9879\u76ee\u5f52\u6863\u5217\u8868");

            String[] headers = {"\u5e8f\u53f7", "\u9879\u76ee\u7f16\u53f7", "\u9879\u76ee\u540d\u79f0", "\u8d1f\u8d23\u4eba", "\u6240\u5c5e\u79d1\u5ba4",
                    "\u9879\u76ee\u7c7b\u578b", "\u5f00\u59cb\u65e5\u671f", "\u7ed3\u675f\u65e5\u671f", "\u5f52\u6863\u65e5\u671f", "\u9879\u76ee\u72b6\u6001"};
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            java.util.Map<String, String> typeMap = Map.of(
                    "national", "\u56fd\u5bb6\u7ea7",
                    "provincial", "\u7701\u7ea7",
                    "municipal", "\u5e02\u7ea7",
                    "hospital", "\u9662\u7ea7"
            );
            java.util.Map<String, String> statusMap = Map.of(
                    "finished", "\u5df2\u7ed3\u9898",
                    "archived", "\u5df2\u5f52\u6863",
                    "terminated", "\u5df2\u7ec8\u6b62"
            );

            int rowIdx = 1;
            for (Map<String, Object> row : rows) {
                Row dataRow = sheet.createRow(rowIdx++);
                setExcelCell(dataRow, 0, rowIdx - 1, dataStyle);
                setExcelCell(dataRow, 1, asString(row.get("projectCode")), dataStyle);
                setExcelCell(dataRow, 2, asString(row.get("projectName")), dataStyle);
                setExcelCell(dataRow, 3, asString(row.get("leader")), dataStyle);
                setExcelCell(dataRow, 4, asString(row.get("department")), dataStyle);
                setExcelCell(dataRow, 5, typeMap.getOrDefault(asString(row.get("projectType")), asString(row.get("projectType"))), centerStyle);
                setExcelCell(dataRow, 6, asString(row.get("startDate")), centerStyle);
                setExcelCell(dataRow, 7, asString(row.get("endDate")), centerStyle);
                setExcelCell(dataRow, 8, asString(row.get("archiveDate")), centerStyle);
                setExcelCell(dataRow, 9, statusMap.getOrDefault(asString(row.get("status")), asString(row.get("status"))), centerStyle);
            }

            sheet.setColumnWidth(0, 2000);
            sheet.setColumnWidth(1, 4500);
            sheet.setColumnWidth(2, 7500);
            sheet.setColumnWidth(3, 3500);
            sheet.setColumnWidth(4, 5000);
            sheet.setColumnWidth(5, 3500);
            sheet.setColumnWidth(6, 4200);
            sheet.setColumnWidth(7, 4200);
            sheet.setColumnWidth(8, 4200);
            sheet.setColumnWidth(9, 3500);

            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            wb.write(bos);
            return bos.toByteArray();
        } catch (IOException e) {
            throw new BizException(500, "\u751f\u6210\u5f52\u6863Excel\u5931\u8d25: " + e.getMessage());
        }
    }

    private void setExcelCell(Row row, int col, String value, CellStyle style) {
        Cell cell = row.createCell(col);
        cell.setCellValue(value == null ? "" : value);
        cell.setCellStyle(style);
    }

    private void setExcelCell(Row row, int col, int value, CellStyle style) {
        Cell cell = row.createCell(col);
        cell.setCellValue(value);
        cell.setCellStyle(style);
    }

    private String defaultIfBlank(LocalDate value, String fallback) {
        return value == null ? fallback : value.toString();
    }

    private record DepartmentCandidate(Long id, String code, String name) {
        boolean hasAnyValue() {
            return id != null || StringUtils.hasText(code) || StringUtils.hasText(name);
        }
    }

    @Generated
    public ProjectServiceImpl(ProjProjectRepository projectRepository, ProjProjectReviewRepository projectReviewRepository, ProjProjectChangeRepository projectChangeRepository, ProjProjectMidtermRepository projectMidtermRepository, ProjProjectFinishRepository projectFinishRepository, ProjProjectReportRepository projectReportRepository, ProjProjectDocumentRepository projectDocumentRepository, ProjProjectRemindRepository projectRemindRepository, FundBudgetRepository fundBudgetRepository, FundBudgetItemRepository fundBudgetItemRepository, FundBudgetAdjustmentRepository fundBudgetAdjustmentRepository, FundArrivalRepository fundArrivalRepository, FundReimbursementRepository fundReimbursementRepository, FundReimbursementItemRepository fundReimbursementItemRepository, FundReimbursementAttachmentRepository fundReimbursementAttachmentRepository, FundWarningRepository fundWarningRepository, AchAchievementRepository achievementRepository, AchAchievementProjectRepository achievementProjectRepository, EthApplicationFileRepository ethApplicationFileRepository, EthApplicationRepository ethApplicationRepository, EthPrecheckRecordRepository ethPrecheckRecordRepository, EthReviewTaskRepository ethReviewTaskRepository, EthDecisionRepository ethDecisionRepository, EthCertificateRepository ethCertificateRepository, EthArchiveRepository ethArchiveRepository, SysDictTypeRepository sysDictTypeRepository, SysDictDataRepository sysDictDataRepository, SysDeptRepository sysDeptRepository, SysUserRepository sysUserRepository, SystemLogService systemLogService, RoleDataScopeService roleDataScopeService, ObjectMapper objectMapper) {
        this.projectRepository = projectRepository;
        this.projectRemindRepository = projectRemindRepository;
        this.projectReviewRepository = projectReviewRepository;
        this.projectChangeRepository = projectChangeRepository;
        this.projectMidtermRepository = projectMidtermRepository;
        this.projectFinishRepository = projectFinishRepository;
        this.projectReportRepository = projectReportRepository;
        this.projectDocumentRepository = projectDocumentRepository;
        this.fundBudgetRepository = fundBudgetRepository;
        this.fundBudgetItemRepository = fundBudgetItemRepository;
        this.fundBudgetAdjustmentRepository = fundBudgetAdjustmentRepository;
        this.fundArrivalRepository = fundArrivalRepository;
        this.fundReimbursementRepository = fundReimbursementRepository;
        this.fundReimbursementItemRepository = fundReimbursementItemRepository;
        this.fundReimbursementAttachmentRepository = fundReimbursementAttachmentRepository;
        this.fundWarningRepository = fundWarningRepository;
        this.achievementRepository = achievementRepository;
        this.achievementProjectRepository = achievementProjectRepository;
        this.ethApplicationFileRepository = ethApplicationFileRepository;
        this.ethApplicationRepository = ethApplicationRepository;
        this.ethPrecheckRecordRepository = ethPrecheckRecordRepository;
        this.ethReviewTaskRepository = ethReviewTaskRepository;
        this.ethDecisionRepository = ethDecisionRepository;
        this.ethCertificateRepository = ethCertificateRepository;
        this.ethArchiveRepository = ethArchiveRepository;
        this.sysDictTypeRepository = sysDictTypeRepository;
        this.sysDictDataRepository = sysDictDataRepository;
        this.sysDeptRepository = sysDeptRepository;
        this.sysUserRepository = sysUserRepository;
        this.systemLogService = systemLogService;
        this.roleDataScopeService = roleDataScopeService;
        this.objectMapper = objectMapper;
    }
}
