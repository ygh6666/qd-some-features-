package com.yiyuankeyan.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yiyuankeyan.domain.entity.*;
import com.yiyuankeyan.exception.BizException;
import com.yiyuankeyan.repository.*;
import com.yiyuankeyan.security.JwtUserPrincipal;
import com.yiyuankeyan.service.AchievementService;
import com.yiyuankeyan.service.SystemLogService;
import com.yiyuankeyan.service.support.RoleDataScopeService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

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
import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class AchievementServiceImpl implements AchievementService {

    private static final List<String> TYPE_ORDER = List.of("paper", "patent", "book", "award", "transformation");
    private static final Set<String> TYPE_SET = new LinkedHashSet<>(TYPE_ORDER);
    private static final Set<String> REVIEW_RESULT_SET = Set.of("approved", "rejected");
    private static final Set<String> FUND_APPROVED_STATUS = Set.of("approved", "paid");
    private static final TypeReference<List<Object>> LIST_OBJECT_TYPE = new TypeReference<>() {};
    private static final TypeReference<List<Map<String, Object>>> LIST_MAP_TYPE = new TypeReference<>() {};
    private static final Set<String> ACH_DATA_READ_ROLES = Set.of("admin", "research_manager", "department_head", "researcher");
    private static final Set<String> ACH_SUBMIT_ROLES = Set.of("researcher");
    private static final Set<String> ACH_REVIEW_ROLES = Set.of("research_manager");
    private static final Set<String> ACH_FINAL_REVIEW_ROLES = Set.of("research_manager");

    private final AchAchievementRepository achievementRepository;
    private final AchAchievementReviewRepository achievementReviewRepository;
    private final AchAchievementAttachmentRepository achievementAttachmentRepository;
    private final AchAchievementProjectRepository achievementProjectRepository;
    private final ProjProjectRepository projProjectRepository;
    private final FundReimbursementRepository fundReimbursementRepository;
    private final SysUserRepository sysUserRepository;
    private final SystemLogService systemLogService;
    private final RoleDataScopeService roleDataScopeService;
    private final ObjectMapper objectMapper;

    @Value("${achievement.storage-path:uploads/achievement}")
    private String achievementStoragePath;

    @Override
    public Map<String, Object> listAchievements(Map<String, String> queryParams) {
        return listAchievementsInternal(queryParams, null, null);
    }

    @Override
    public Map<String, Object> getAchievementDetail(Long id) {
        AchAchievement achievement = getAchievementOrThrow(id);
        Map<String, Object> map = toAchievementDetailMap(achievement);
        map.put("attachments", achievementAttachmentRepository.findByAchievementIdOrderByIdDesc(id).stream()
                .map(this::toAttachmentMap)
                .toList());
        map.put("reviewHistory", getAchievementReviewHistory(id));
        map.put("projects", getAchievementProjects(id));
        map.put("fundSummary", buildFundSummary(achievement));
        return map;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> createAchievement(Map<String, Object> payload, String ip) {
        assertAchievementSubmitPermission("achievement");
        AchAchievement achievement = new AchAchievement();
        fillAchievementFromPayload(achievement, payload, true);
        if (!ACH_REVIEW_ROLES.contains(currentRole())
                && !"draft".equals(achievement.getStatus())
                && !"pending".equals(achievement.getStatus())) {
            achievement.setStatus("draft");
        }

        if (!StringUtils.hasText(achievement.getCode())) {
            achievement.setCode(generateAchievementCode());
        }
        if (!StringUtils.hasText(achievement.getCreator())) {
            achievement.setCreator(currentDisplayName());
        }

        String username = currentUsername();
        achievement.setCreatedBy(username);
        achievement.setUpdatedBy(username);

        AchAchievement saved = achievementRepository.save(achievement);
        resetProjectLinks(saved, payload.get("projectIds"));
        syncAttachments(saved.getId(), payload.get("attachments"));

        systemLogService.recordOper("achievement", "create", "新增成果", 1,
                String.valueOf(payload), "{\"id\":" + saved.getId() + "}", ip);
        return getAchievementDetail(saved.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> updateAchievement(Long id, Map<String, Object> payload, String ip) {
        AchAchievement achievement = getAchievementOrThrow(id);
        assertAchievementManagePermission(achievement);
        String originalStatus = achievement.getStatus();
        fillAchievementFromPayload(achievement, payload, false);
        if (!ACH_REVIEW_ROLES.contains(currentRole())
                && !"draft".equals(achievement.getStatus())
                && !"pending".equals(achievement.getStatus())) {
            achievement.setStatus(defaultIfBlank(originalStatus, "draft"));
        }
        achievement.setUpdatedBy(currentUsername());

        AchAchievement saved = achievementRepository.save(achievement);
        if (payload.containsKey("projectId") || payload.containsKey("projectIds")) {
            resetProjectLinks(saved, payload.get("projectIds"));
        }
        if (payload.containsKey("attachments")) {
            syncAttachments(saved.getId(), payload.get("attachments"));
        }

        systemLogService.recordOper("achievement", "update", "修改成果", 1,
                String.valueOf(payload), "{\"id\":" + saved.getId() + "}", ip);
        return getAchievementDetail(saved.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteAchievement(Long id, String ip) {
        AchAchievement achievement = getAchievementOrThrow(id);
        assertAchievementManagePermission(achievement);

        List<AchAchievementAttachment> attachments = achievementAttachmentRepository.findByAchievementIdOrderByIdDesc(id);
        for (AchAchievementAttachment attachment : attachments) {
            removeFileSilently(attachment.getStoragePath());
        }

        achievementAttachmentRepository.deleteByAchievementId(id);
        achievementReviewRepository.deleteByAchievementId(id);
        achievementProjectRepository.deleteByAchievementId(id);
        achievementRepository.delete(achievement);

        systemLogService.recordOper("achievement", "delete", "删除成果", 1,
                "{\"id\":" + id + "}", "{}", ip);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitAchievement(Long id, String ip) {
        AchAchievement achievement = getAchievementOrThrow(id);
        assertAchievementManagePermission(achievement);
        if ("archived".equals(achievement.getStatus())) {
            throw new BizException(400, "archived achievement cannot be submitted");
        }
        achievement.setStatus("pending");
        achievement.setSubmitTime(LocalDateTime.now());
        achievement.setUpdatedBy(currentUsername());
        if (!StringUtils.hasText(achievement.getCode())) {
            achievement.setCode(generateAchievementCode());
        }
        achievementRepository.save(achievement);

        systemLogService.recordOper("achievement", "submit", "提交成果", 1,
                "{\"id\":" + id + "}", "{}", ip);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchDeleteAchievements(List<Long> ids, String ip) {
        if (ids == null || ids.isEmpty()) {
            throw new BizException(400, "ids is required");
        }
        for (Long id : ids) {
            deleteAchievement(id, ip);
        }
    }

    @Override
    public byte[] exportAchievementList(Map<String, String> queryParams) {
        assertAchievementReadPermission();
        List<AchAchievement> filtered = filterAchievements(queryParams, null, null);
        try (org.apache.poi.xssf.usermodel.XSSFWorkbook workbook = new org.apache.poi.xssf.usermodel.XSSFWorkbook()) {
            org.apache.poi.ss.usermodel.Sheet sheet = workbook.createSheet("成果列表");
            org.apache.poi.ss.usermodel.CellStyle headerStyle = createHeaderStyle(workbook);
            org.apache.poi.ss.usermodel.CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setBorderBottom(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            dataStyle.setBorderLeft(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            dataStyle.setBorderRight(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            dataStyle.setBorderTop(org.apache.poi.ss.usermodel.BorderStyle.THIN);

            String[] headers = {"序号", "成果编号", "成果名称", "成果类型", "状态", "第一作者/发明人",
                    "所属科室", "登记人", "发表/授权日期", "关联项目", "期刊名称", "期刊分区",
                    "影响因子", "DOI", "专利类型", "专利号", "专利权人", "著作类型", "出版社",
                    "ISBN", "奖项名称", "获奖等级", "获奖等次", "转化类型", "转化金额(万元)",
                    "关联基金支出(万元)", "创建时间", "更新时间"};
            org.apache.poi.ss.usermodel.Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                org.apache.poi.ss.usermodel.Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowIdx = 1;
            for (AchAchievement achievement : filtered) {
                org.apache.poi.ss.usermodel.Row row = sheet.createRow(rowIdx++);
                int col = 0;
                BigDecimal fundSpent = defaultDecimal(buildFundSummary(achievement).get("totalSpent"));

                setCellValue(row, col++, String.valueOf(achievement.getId()), dataStyle);
                setCellValue(row, col++, achievement.getCode(), dataStyle);
                setCellValue(row, col++, achievement.getTitle(), dataStyle);
                setCellValue(row, col++, typeLabel(achievement.getType()), dataStyle);
                setCellValue(row, col++, statusLabel(achievement.getStatus()), dataStyle);
                setCellValue(row, col++, resolveAuthor(achievement), dataStyle);
                setCellValue(row, col++, achievement.getDepartment(), dataStyle);
                setCellValue(row, col++, achievement.getCreator(), dataStyle);
                setCellValue(row, col++, formatDate(achievement.getPublishDate()), dataStyle);
                setCellValue(row, col++, achievement.getProjectName(), dataStyle);
                setCellValue(row, col++, achievement.getJournalName(), dataStyle);
                setCellValue(row, col++, achievement.getJournalZone(), dataStyle);
                setCellValue(row, col++, achievement.getImpactFactor() != null ? achievement.getImpactFactor().toString() : "", dataStyle);
                setCellValue(row, col++, achievement.getDoi(), dataStyle);
                setCellValue(row, col++, patentTypeLabel(achievement.getPatentType()), dataStyle);
                setCellValue(row, col++, achievement.getPatentNumber(), dataStyle);
                setCellValue(row, col++, achievement.getPatentHolder(), dataStyle);
                setCellValue(row, col++, bookTypeLabel(achievement.getBookType()), dataStyle);
                setCellValue(row, col++, achievement.getPublisher(), dataStyle);
                setCellValue(row, col++, achievement.getIsbn(), dataStyle);
                setCellValue(row, col++, achievement.getAwardName(), dataStyle);
                setCellValue(row, col++, achievement.getAwardLevel(), dataStyle);
                setCellValue(row, col++, achievement.getAwardGrade(), dataStyle);
                setCellValue(row, col++, transformationTypeLabel(achievement.getTransformationType()), dataStyle);
                setCellValue(row, col++, achievement.getTransformationAmount() != null ? achievement.getTransformationAmount().toString() : "", dataStyle);
                setCellValue(row, col++, fundSpent.toString(), dataStyle);
                setCellValue(row, col++, formatDateTime(achievement.getCreatedAt()), dataStyle);
                setCellValue(row, col++, formatDateTime(achievement.getUpdatedAt()), dataStyle);
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
            workbook.write(bos);
            return bos.toByteArray();
        } catch (IOException e) {
            throw new BizException(500, "导出Excel失败: " + e.getMessage());
        }
    }

    private org.apache.poi.ss.usermodel.CellStyle createHeaderStyle(org.apache.poi.xssf.usermodel.XSSFWorkbook workbook) {
        org.apache.poi.ss.usermodel.CellStyle style = workbook.createCellStyle();
        org.apache.poi.ss.usermodel.Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 11);
        style.setFont(font);
        style.setFillForegroundColor(org.apache.poi.ss.usermodel.IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(org.apache.poi.ss.usermodel.FillPatternType.SOLID_FOREGROUND);
        style.setBorderBottom(org.apache.poi.ss.usermodel.BorderStyle.THIN);
        style.setBorderLeft(org.apache.poi.ss.usermodel.BorderStyle.THIN);
        style.setBorderRight(org.apache.poi.ss.usermodel.BorderStyle.THIN);
        style.setBorderTop(org.apache.poi.ss.usermodel.BorderStyle.THIN);
        style.setAlignment(org.apache.poi.ss.usermodel.HorizontalAlignment.CENTER);
        return style;
    }

    private void setCellValue(org.apache.poi.ss.usermodel.Row row, int col, String value, org.apache.poi.ss.usermodel.CellStyle style) {
        org.apache.poi.ss.usermodel.Cell cell = row.createCell(col);
        cell.setCellValue(value != null ? value : "");
        cell.setCellStyle(style);
    }

    private String typeLabel(String type) {
        return switch (type) {
            case "paper" -> "论文";
            case "patent" -> "专利";
            case "book" -> "著作";
            case "award" -> "获奖";
            case "transformation" -> "成果转化";
            default -> defaultIfBlank(type, "");
        };
    }

    private String statusLabel(String status) {
        return switch (status) {
            case "draft" -> "草稿";
            case "pending" -> "待审核";
            case "reviewing" -> "审核中";
            case "approved" -> "已通过";
            case "rejected" -> "已驳回";
            case "archived" -> "已归档";
            default -> defaultIfBlank(status, "");
        };
    }

    private String patentTypeLabel(String patentType) {
        return switch (patentType) {
            case "invention" -> "发明专利";
            case "utility" -> "实用新型";
            case "design" -> "外观设计";
            default -> defaultIfBlank(patentType, "");
        };
    }

    private String bookTypeLabel(String bookType) {
        return switch (bookType) {
            case "monograph" -> "专著";
            case "textbook" -> "教材";
            case "translation" -> "译著";
            case "reference" -> "工具书";
            default -> defaultIfBlank(bookType, "");
        };
    }

    private String transformationTypeLabel(String transformationType) {
        return switch (transformationType) {
            case "technology_transfer" -> "技术转让";
            case "technology_license" -> "技术许可";
            case "technology_development" -> "合作开发";
            case "patent_transfer" -> "专利转让";
            default -> defaultIfBlank(transformationType, "");
        };
    }

    @Override
    public Map<String, Object> listAchievementByType(String type, Map<String, String> queryParams) {
        return listAchievementsInternal(queryParams, type, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> createAchievementByType(String type, Map<String, Object> payload, String ip) {
        Map<String, Object> merged = new LinkedHashMap<>(payload);
        merged.put("type", type);
        return createAchievement(merged, ip);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> updateAchievementByType(String type, Long id, Map<String, Object> payload, String ip) {
        Map<String, Object> merged = new LinkedHashMap<>(payload);
        merged.put("type", type);
        return updateAchievement(id, merged, ip);
    }

    @Override
    public Map<String, Object> listPendingAchievements(Map<String, String> queryParams) {
        return listAchievementsInternal(queryParams, null, "pending");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reviewAchievement(Long id, Map<String, Object> payload, String ip) {
        AchAchievement achievement = getAchievementOrThrow(id);
        assertAchievementReviewPermission(achievement);

        String result = trimToNull(asString(payload.get("status")));
        if (!StringUtils.hasText(result)) {
            result = trimToNull(asString(payload.get("result")));
        }
        if (!StringUtils.hasText(result) || !REVIEW_RESULT_SET.contains(result)) {
            throw new BizException(400, "review result is invalid");
        }

        String comment = defaultIfBlank(asString(payload.get("comment")), asString(payload.get("remark")));

        AchAchievementReview review = new AchAchievementReview();
        review.setAchievementId(id);
        review.setReviewStage(achievement.getStatus());
        review.setReviewer(currentDisplayName());
        review.setReviewerRole(currentRole());
        review.setResult(result);
        review.setComment(comment);
        achievementReviewRepository.save(review);

        String role = currentRole();
        String currentStatus = defaultIfBlank(achievement.getStatus(), "draft");
        if ("approved".equals(result) && "department_head".equals(role)) {
            if (!"pending".equals(currentStatus)) {
                throw new BizException(400, "Department head can only perform first review on pending achievement");
            }
            achievement.setStatus("reviewing");
        } else if ("approved".equals(result) && ACH_FINAL_REVIEW_ROLES.contains(role)) {
            if (!"pending".equals(currentStatus) && !"reviewing".equals(currentStatus)) {
                throw new BizException(400, "Final review can only approve pending/reviewing achievement");
            }
            achievement.setStatus("approved");
        } else {
            achievement.setStatus(result);
        }
        achievement.setReviewer(review.getReviewer());
        achievement.setReviewTime(LocalDateTime.now());
        achievement.setReviewComment(comment);
        if ("approved".equals(result) && ACH_FINAL_REVIEW_ROLES.contains(role)) {
            achievement.setApproveTime(LocalDateTime.now());
            syncProjectProgressForApprovedAchievement(achievement);
        }
        achievement.setUpdatedBy(currentUsername());
        achievementRepository.save(achievement);

        systemLogService.recordOper("achievement", "review", "审核成果", 1,
                String.valueOf(payload), "{\"id\":" + id + "}", ip);
    }

    @Override
    public List<Map<String, Object>> getAchievementReviewHistory(Long id) {
        getAchievementOrThrow(id);
        return achievementReviewRepository.findByAchievementIdOrderByCreatedAtAsc(id).stream()
                .map(this::toReviewMap)
                .toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchReviewAchievements(Map<String, Object> payload, String ip) {
        List<Long> ids = asLongList(payload.get("ids"));
        if (ids.isEmpty()) {
            throw new BizException(400, "ids is required");
        }
        for (Long id : ids) {
            reviewAchievement(id, payload, ip);
        }
    }

    @Override
    public Map<String, Object> listArchivedAchievements(Map<String, String> queryParams) {
        return listAchievementsInternal(queryParams, null, "archived");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void archiveAchievement(Long id, String ip) {
        AchAchievement achievement = getAchievementOrThrow(id);
        assertAchievementReviewPermission(achievement);
        if (!ACH_FINAL_REVIEW_ROLES.contains(currentRole())) {
            throw new BizException(403, "Only research manager can archive achievement");
        }
        if (!"approved".equals(achievement.getStatus()) && !"archived".equals(achievement.getStatus())) {
            throw new BizException(400, "only approved achievement can be archived");
        }
        if ("archived".equals(achievement.getStatus())) {
            return;
        }

        achievement.setStatus("archived");
        achievement.setArchiveTime(LocalDateTime.now());
        achievement.setArchivedBy(currentDisplayName());
        achievement.setUpdatedBy(currentUsername());
        achievementRepository.save(achievement);

        systemLogService.recordOper("achievement", "archive", "归档成果", 1,
                "{\"id\":" + id + "}", "{}", ip);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchArchiveAchievements(List<Long> ids, String ip) {
        if (ids == null || ids.isEmpty()) {
            throw new BizException(400, "ids is required");
        }
        for (Long id : ids) {
            archiveAchievement(id, ip);
        }
    }

    @Override
    public byte[] exportArchivedAchievementList(Map<String, String> queryParams) {
        assertAchievementReadPermission();
        List<AchAchievement> filtered = filterAchievements(queryParams, null, "archived");
        try (org.apache.poi.xssf.usermodel.XSSFWorkbook workbook = new org.apache.poi.xssf.usermodel.XSSFWorkbook()) {
            org.apache.poi.ss.usermodel.Sheet sheet = workbook.createSheet("\u6210\u679c\u5f52\u6863\u5217\u8868");
            org.apache.poi.ss.usermodel.CellStyle headerStyle = createHeaderStyle(workbook);
            org.apache.poi.ss.usermodel.CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setBorderBottom(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            dataStyle.setBorderLeft(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            dataStyle.setBorderRight(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            dataStyle.setBorderTop(org.apache.poi.ss.usermodel.BorderStyle.THIN);

            String[] headers = {"\u5e8f\u53f7", "\u6210\u679c\u7f16\u53f7", "\u6210\u679c\u540d\u79f0", "\u6210\u679c\u7c7b\u578b",
                    "\u72b6\u6001", "\u7b2c\u4e00\u4f5c\u8005/\u53d1\u660e\u4eba", "\u6240\u5c5e\u79d1\u5ba4",
                    "\u767b\u8bb0\u4eba", "\u53d1\u8868/\u6388\u6743\u65e5\u671f", "\u5173\u8054\u9879\u76ee",
                    "\u4f5c\u54c1\u6458\u8981", "\u5f52\u6863\u65f6\u95f4", "\u5f52\u6863\u4eba", "\u521b\u5efa\u65f6\u95f4"};
            org.apache.poi.ss.usermodel.Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                org.apache.poi.ss.usermodel.Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowIdx = 1;
            for (AchAchievement achievement : filtered) {
                org.apache.poi.ss.usermodel.Row row = sheet.createRow(rowIdx++);
                int col = 0;

                setCellValue(row, col++, String.valueOf(rowIdx - 1), dataStyle);
                setCellValue(row, col++, achievement.getCode(), dataStyle);
                setCellValue(row, col++, achievement.getTitle(), dataStyle);
                setCellValue(row, col++, typeLabel(achievement.getType()), dataStyle);
                setCellValue(row, col++, statusLabel(achievement.getStatus()), dataStyle);
                setCellValue(row, col++, resolveAuthor(achievement), dataStyle);
                setCellValue(row, col++, achievement.getDepartment(), dataStyle);
                setCellValue(row, col++, achievement.getCreator(), dataStyle);
                setCellValue(row, col++, formatDate(achievement.getPublishDate()), dataStyle);
                setCellValue(row, col++, achievement.getProjectName(), dataStyle);
                setCellValue(row, col++, achievement.getAbstractText(), dataStyle);
                setCellValue(row, col++, formatDateTime(achievement.getArchiveTime()), dataStyle);
                setCellValue(row, col++, achievement.getArchivedBy(), dataStyle);
                setCellValue(row, col++, formatDateTime(achievement.getCreatedAt()), dataStyle);
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
            workbook.write(bos);
            return bos.toByteArray();
        } catch (IOException e) {
            throw new BizException(500, "\u5bfc\u51fa\u5f52\u6863Excel\u5931\u8d25: " + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getAchievementStatistics() {
        assertAchievementReadPermission();
        List<AchAchievement> all = achievementRepository.findAllByOrderByIdDesc().stream()
                .filter(this::canReadAchievement)
                .toList();

        long papers = all.stream().filter(item -> "paper".equals(item.getType())).count();
        long patents = all.stream().filter(item -> "patent".equals(item.getType())).count();
        long books = all.stream().filter(item -> "book".equals(item.getType())).count();
        long awards = all.stream().filter(item -> "award".equals(item.getType())).count();
        long transformations = all.stream().filter(item -> "transformation".equals(item.getType())).count();

        long draft = all.stream().filter(item -> "draft".equals(item.getStatus())).count();
        long pending = countPending(all);
        long approved = all.stream().filter(item -> "approved".equals(item.getStatus())).count();
        long rejected = all.stream().filter(item -> "rejected".equals(item.getStatus())).count();
        long archived = countArchived(all);

        BigDecimal transformationAmount = sumTransformationAmount(all);

        BigDecimal fundLinkedAmount = BigDecimal.ZERO;
        for (AchAchievement achievement : all) {
            Map<String, Object> fundSummary = buildFundSummary(achievement);
            fundLinkedAmount = fundLinkedAmount.add(defaultDecimal(fundSummary.get("reimbursementAmount")));
        }

        Map<String, Object> map = new LinkedHashMap<>();
        map.put("total", all.size());
        map.put("papers", papers);
        map.put("patents", patents);
        map.put("books", books);
        map.put("awards", awards);
        map.put("transformations", transformations);
        map.put("draft", draft);
        map.put("pending", pending);
        map.put("approved", approved);
        map.put("rejected", rejected);
        map.put("archived", archived);
        map.put("transformationAmount", transformationAmount);
        map.put("fundLinkedAmount", fundLinkedAmount);
        map.put("approvalRate", calcRate(BigDecimal.valueOf(approved + archived), BigDecimal.valueOf(Math.max(all.size(), 1))));
        return map;
    }

    @Override
    public List<Map<String, Object>> getAchievementStatisticsByType() {
        assertAchievementReadPermission();
        List<AchAchievement> all = achievementRepository.findAllByOrderByIdDesc().stream()
                .filter(this::canReadAchievement)
                .toList();
        List<Map<String, Object>> result = new ArrayList<>();
        for (String type : TYPE_ORDER) {
            List<AchAchievement> rows = all.stream().filter(item -> type.equals(item.getType())).toList();
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("type", type);
            map.put("name", typeText(type));
            map.put("count", rows.size());
            map.put("approved", countApprovedOrArchived(rows));
            map.put("pending", countPending(rows));
            map.put("archived", countArchived(rows));
            result.add(map);
        }
        return result;
    }

    @Override
    public List<Map<String, Object>> getAchievementStatisticsByDepartment() {
        assertAchievementReadPermission();
        List<AchAchievement> all = achievementRepository.findAllByOrderByIdDesc().stream()
                .filter(this::canReadAchievement)
                .toList();
        Map<String, List<AchAchievement>> grouped = all.stream()
                .collect(Collectors.groupingBy(item -> defaultIfBlank(item.getDepartment(), "Unassigned"),
                        LinkedHashMap::new, Collectors.toList()));

        Map<String, BigDecimal> deptFundSpent = new LinkedHashMap<>();
        for (ProjProject project : projProjectRepository.findAll()) {
            if (!canReadProject(project)) {
                continue;
            }
            String dept = defaultIfBlank(project.getDepartment(), "Unassigned");
            BigDecimal spent = defaultDecimal(project.getSpent());
            deptFundSpent.put(dept, defaultDecimal(deptFundSpent.get(dept)).add(spent));
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<String, List<AchAchievement>> entry : grouped.entrySet()) {
            List<AchAchievement> rows = entry.getValue();
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("department", entry.getKey());
            map.put("count", rows.size());
            map.put("approved", countApprovedOrArchived(rows));
            map.put("pending", countPending(rows));
            map.put("archived", countArchived(rows));
            map.put("fundSpent", defaultDecimal(deptFundSpent.get(entry.getKey())));
            map.put("transformationAmount", sumTransformationAmount(rows));
            result.add(map);
        }

        result.sort((a, b) -> Long.compare(asLongValue(b.get("count")), asLongValue(a.get("count"))));
        return result;
    }

    @Override
    public List<Map<String, Object>> getAchievementStatisticsByResearcher(Map<String, String> queryParams) {
        assertAchievementReadPermission();
        String keyword = trimToNull(queryParams.get("keyword"));
        int top = parseInt(queryParams.get("top"), 20);

        List<AchAchievement> all = achievementRepository.findAllByOrderByIdDesc().stream()
                .filter(this::canReadAchievement)
                .toList();
        Map<String, List<AchAchievement>> grouped = all.stream()
                .collect(Collectors.groupingBy(this::resolveResearcherName, LinkedHashMap::new, Collectors.toList()));

        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<String, List<AchAchievement>> entry : grouped.entrySet()) {
            if (StringUtils.hasText(keyword) && !containsIgnoreCase(entry.getKey(), keyword)) {
                continue;
            }
            List<AchAchievement> rows = entry.getValue();
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("researcher", entry.getKey());
            map.put("count", rows.size());
            map.put("approved", countApprovedOrArchived(rows));
            map.put("pending", countPending(rows));
            map.put("archived", countArchived(rows));
            map.put("department", defaultIfBlank(rows.get(0).getDepartment(), "Unassigned"));
            map.put("transformationAmount", sumTransformationAmount(rows));
            result.add(map);
        }

        result.sort((a, b) -> Long.compare(asLongValue(b.get("count")), asLongValue(a.get("count"))));
        if (top > 0 && result.size() > top) {
            return new ArrayList<>(result.subList(0, top));
        }
        return result;
    }

    @Override
    public List<Map<String, Object>> getAchievementStatisticsByYear(Map<String, String> queryParams) {
        assertAchievementReadPermission();
        int currentYear = LocalDate.now().getYear();
        int startYear = parseInt(queryParams.get("startYear"), currentYear - 5);
        int endYear = parseInt(queryParams.get("endYear"), currentYear);
        if (startYear > endYear) {
            int temp = startYear;
            startYear = endYear;
            endYear = temp;
        }

        Map<Integer, Map<String, Object>> rows = new LinkedHashMap<>();
        for (int year = startYear; year <= endYear; year++) {
            rows.put(year, newYearStatRow(year));
        }

        for (AchAchievement achievement : achievementRepository.findAllByOrderByIdDesc()) {
            if (!canReadAchievement(achievement)) {
                continue;
            }
            Integer year = resolveAchievementYear(achievement);
            if (year == null || year < startYear || year > endYear) {
                continue;
            }
            Map<String, Object> row = rows.get(year);
            row.put("total", asIntValue(row.get("total")) + 1);
            row.put(achievement.getType(), asIntValue(row.get(achievement.getType())) + 1);
            if ("approved".equals(achievement.getStatus()) || "archived".equals(achievement.getStatus())) {
                row.put("approved", asIntValue(row.get("approved")) + 1);
            }
        }
        return new ArrayList<>(rows.values());
    }

    @Override
    public Map<String, Object> getAchievementTrend(Map<String, String> queryParams) {
        assertAchievementReadPermission();
        List<Map<String, Object>> yearRows = getAchievementStatisticsByYear(queryParams);
        List<String> years = new ArrayList<>();
        List<Integer> total = new ArrayList<>();
        List<Integer> paper = new ArrayList<>();
        List<Integer> patent = new ArrayList<>();
        List<Integer> book = new ArrayList<>();
        List<Integer> award = new ArrayList<>();
        List<Integer> transformation = new ArrayList<>();

        for (Map<String, Object> row : yearRows) {
            years.add(String.valueOf(row.get("year")));
            total.add(asIntValue(row.get("total")));
            paper.add(asIntValue(row.get("paper")));
            patent.add(asIntValue(row.get("patent")));
            book.add(asIntValue(row.get("book")));
            award.add(asIntValue(row.get("award")));
            transformation.add(asIntValue(row.get("transformation")));
        }

        Map<String, Object> map = new LinkedHashMap<>();
        map.put("years", years);
        map.put("total", total);
        map.put("paper", paper);
        map.put("patent", patent);
        map.put("book", book);
        map.put("award", award);
        map.put("transformation", transformation);
        return map;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> uploadAchievementAttachment(Long achievementId, MultipartFile file, String ip) {
        AchAchievement achievement = getAchievementOrThrow(achievementId);
        assertAchievementManagePermission(achievement);
        if (file == null || file.isEmpty()) {
            throw new BizException(400, "file is required");
        }

        String origin = defaultIfBlank(file.getOriginalFilename(), "attachment");
        Path root = resolveStorageRoot().resolve("attachment").resolve(YearMonth.now().toString().replace("-", ""));
        try {
            Files.createDirectories(root);
            String extension = "";
            int index = origin.lastIndexOf('.');
            if (index >= 0) {
                extension = origin.substring(index);
            }
            String filename = UUID.randomUUID().toString().replace("-", "") + extension;
            Path target = root.resolve(filename);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

            AchAchievementAttachment attachment = new AchAchievementAttachment();
            attachment.setAchievementId(achievementId);
            attachment.setFileName(origin);
            attachment.setFileSize(file.getSize());
            attachment.setStoragePath(target.toString());
            attachment.setUploader(currentDisplayName());
            AchAchievementAttachment saved = achievementAttachmentRepository.save(attachment);

            systemLogService.recordOper("achievement", "attachment-upload", "上传成果附件", 1,
                    "{\"achievementId\":" + achievementId + ",\"file\":\"" + origin + "\"}",
                    "{\"id\":" + saved.getId() + "}", ip);
            return toAttachmentMap(saved);
        } catch (IOException ex) {
            throw new BizException(500, "upload failed");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteAchievementAttachment(Long achievementId, Long attachmentId, String ip) {
        AchAchievement achievement = getAchievementOrThrow(achievementId);
        assertAchievementManagePermission(achievement);
        AchAchievementAttachment attachment = getAttachmentOrThrow(achievementId, attachmentId);
        removeFileSilently(attachment.getStoragePath());
        achievementAttachmentRepository.delete(attachment);
        systemLogService.recordOper("achievement", "attachment-delete", "删除成果附件", 1,
                "{\"achievementId\":" + achievementId + ",\"attachmentId\":" + attachmentId + "}", "{}", ip);
    }

    @Override
    public Resource downloadAchievementAttachment(Long achievementId, Long attachmentId) {
        AchAchievement achievement = getAchievementOrThrow(achievementId);
        assertAchievementReadable(achievement);
        AchAchievementAttachment attachment = getAttachmentOrThrow(achievementId, attachmentId);
        Path path = Paths.get(attachment.getStoragePath());
        if (!Files.exists(path)) {
            throw new BizException(404, "file not found");
        }
        return new FileSystemResource(path) {
            @Override
            public String getFilename() {
                return attachment.getFileName();
            }
        };
    }

    @Override
    public List<Map<String, Object>> getAchievementProjects(Long achievementId) {
        AchAchievement achievement = getAchievementOrThrow(achievementId);
        assertAchievementReadable(achievement);
        List<AchAchievementProject> links = achievementProjectRepository.findByAchievementIdOrderByIdAsc(achievementId);

        if (links.isEmpty() && achievement.getProjectId() != null) {
            ProjProject project = projProjectRepository.findById(achievement.getProjectId()).orElse(null);
            if (project != null) {
                return List.of(toProjectLinkMap(null, project, "primary", null));
            }
            return Collections.emptyList();
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (AchAchievementProject link : links) {
            ProjProject project = projProjectRepository.findById(link.getProjectId()).orElse(null);
            if (project == null || !canReadProject(project)) {
                continue;
            }
            result.add(toProjectLinkMap(link.getId(), project, link.getRelationType(), link.getCreatedAt()));
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> linkAchievementProjects(Long achievementId, List<Long> projectIds, String ip) {
        AchAchievement achievement = getAchievementOrThrow(achievementId);
        assertAchievementManagePermission(achievement);
        if (projectIds == null || projectIds.isEmpty()) {
            throw new BizException(400, "projectIds is required");
        }

        Set<Long> merged = new LinkedHashSet<>();
        if (achievement.getProjectId() != null) {
            merged.add(achievement.getProjectId());
        }
        merged.addAll(projectIds);

        List<Long> validIds = new ArrayList<>();
        for (Long id : merged) {
            if (id == null) {
                continue;
            }
            ProjProject project = projProjectRepository.findById(id).orElse(null);
            if (project != null && canReadProject(project)) {
                validIds.add(id);
            }
        }
        if (validIds.isEmpty()) {
            throw new BizException(400, "no valid projects to link");
        }

        if (achievement.getProjectId() == null) {
            ProjProject main = projProjectRepository.findById(validIds.get(0)).orElseThrow(() -> new BizException(404, "project not found"));
            applyProjectToAchievement(achievement, main);
            achievement.setUpdatedBy(currentUsername());
            achievementRepository.save(achievement);
        }

        resetProjectLinks(achievement, validIds);
        systemLogService.recordOper("achievement", "link-project", "关联项目", 1,
                "{\"achievementId\":" + achievementId + ",\"projectIds\":" + validIds + "}", "{}", ip);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("achievementId", achievementId);
        result.put("projectCount", getAchievementProjects(achievementId).size());
        result.put("projects", getAchievementProjects(achievementId));
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unlinkAchievementProject(Long achievementId, Long projectId, String ip) {
        AchAchievement achievement = getAchievementOrThrow(achievementId);
        assertAchievementManagePermission(achievement);
        achievementProjectRepository.deleteByAchievementIdAndProjectId(achievementId, projectId);

        List<AchAchievementProject> remain = achievementProjectRepository.findByAchievementIdOrderByIdAsc(achievementId);
        if (Objects.equals(achievement.getProjectId(), projectId)) {
            if (!remain.isEmpty()) {
                Long nextProjectId = remain.get(0).getProjectId();
                ProjProject project = projProjectRepository.findById(nextProjectId)
                        .orElseThrow(() -> new BizException(404, "project not found"));
                applyProjectToAchievement(achievement, project);
            } else {
                clearProjectFromAchievement(achievement);
            }
            achievement.setUpdatedBy(currentUsername());
            achievementRepository.save(achievement);
            resetProjectLinks(achievement, remain.stream().map(AchAchievementProject::getProjectId).toList());
        }

        systemLogService.recordOper("achievement", "unlink-project", "取消关联项目", 1,
                "{\"achievementId\":" + achievementId + ",\"projectId\":" + projectId + "}", "{}", ip);
    }

    private Map<String, Object> listAchievementsInternal(Map<String, String> queryParams, String forceType, String forceStatus) {
        assertAchievementReadPermission();
        int page = parseInt(queryParams.get("page"), 1);
        int pageSize = parseInt(queryParams.get("pageSize"), 10);

        List<AchAchievement> filtered = filterAchievements(queryParams, forceType, forceStatus);
        List<Map<String, Object>> rows = slice(filtered, page, Math.max(pageSize, 1)).stream()
                .map(this::toAchievementListMap)
                .toList();

        Map<String, Object> map = new LinkedHashMap<>();
        map.put("list", rows);
        map.put("total", filtered.size());
        map.put("page", page);
        map.put("pageSize", pageSize);
        return map;
    }

    private List<AchAchievement> filterAchievements(Map<String, String> queryParams, String forceType, String forceStatus) {
        String type = StringUtils.hasText(forceType) ? forceType : trimToNull(queryParams.get("type"));
        String status = StringUtils.hasText(forceStatus) ? forceStatus : trimToNull(queryParams.get("status"));
        String keyword = trimToNull(queryParams.get("keyword"));
        String department = trimToNull(queryParams.get("department"));
        String researcher = trimToNull(queryParams.get("researcher"));
        LocalDate startDate = asLocalDate(queryParams.get("startDate"));
        LocalDate endDate = asLocalDate(queryParams.get("endDate"));

        Stream<AchAchievement> stream = achievementRepository.findAllByOrderByIdDesc().stream()
                .filter(this::canReadAchievement);
        if (StringUtils.hasText(type)) {
            stream = stream.filter(item -> type.equals(item.getType()));
        }
        if (StringUtils.hasText(status)) {
            stream = stream.filter(item -> status.equals(item.getStatus()));
        }
        if (StringUtils.hasText(keyword)) {
            stream = stream.filter(item -> matchKeyword(item, keyword));
        }
        if (StringUtils.hasText(department)) {
            stream = stream.filter(item -> department.equals(item.getDepartment()));
        }
        if (StringUtils.hasText(researcher)) {
            stream = stream.filter(item -> containsIgnoreCase(resolveResearcherName(item), researcher)
                    || containsIgnoreCase(resolveAuthor(item), researcher));
        }
        if (startDate != null) {
            stream = stream.filter(item -> {
                LocalDate date = resolveAchievementDate(item);
                return date != null && !date.isBefore(startDate);
            });
        }
        if (endDate != null) {
            stream = stream.filter(item -> {
                LocalDate date = resolveAchievementDate(item);
                return date != null && !date.isAfter(endDate);
            });
        }
        return stream.toList();
    }

    private boolean matchKeyword(AchAchievement achievement, String keyword) {
        return containsIgnoreCase(achievement.getCode(), keyword)
                || containsIgnoreCase(achievement.getTitle(), keyword)
                || containsIgnoreCase(achievement.getProjectName(), keyword)
                || containsIgnoreCase(achievement.getCreator(), keyword)
                || containsIgnoreCase(achievement.getAuthor(), keyword)
                || containsIgnoreCase(achievement.getInventor(), keyword)
                || containsIgnoreCase(achievement.getPatentNumber(), keyword)
                || containsIgnoreCase(achievement.getAwardName(), keyword)
                || containsIgnoreCase(achievement.getTransformationResult(), keyword);
    }

    private Map<String, Object> toAchievementListMap(AchAchievement achievement) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", achievement.getId());
        map.put("code", achievement.getCode());
        map.put("registerNo", achievement.getCode());
        map.put("type", achievement.getType());
        map.put("title", achievement.getTitle());
        map.put("status", achievement.getStatus());
        map.put("author", resolveAuthor(achievement));
        map.put("department", achievement.getDepartment());
        map.put("publishDate", formatDate(resolveAchievementDate(achievement)));
        map.put("projectId", achievement.getProjectId());
        map.put("projectCode", achievement.getProjectCode());
        map.put("projectName", achievement.getProjectName());
        map.put("creator", achievement.getCreator());
        map.put("createTime", formatDateTime(achievement.getCreatedAt()));
        map.put("canReview", canReviewAchievement(achievement) && !isAchievementOwner(achievement)
                && ("pending".equals(achievement.getStatus()) || "reviewing".equals(achievement.getStatus())));
        map.put("transformationAmount", defaultDecimal(achievement.getTransformationAmount()));

        Map<String, Object> fundSummary = buildFundSummary(achievement);
        map.put("relatedFundAmount", defaultDecimal(fundSummary.get("reimbursementAmount")));
        map.put("relatedFundSpent", defaultDecimal(fundSummary.get("totalSpent")));
        return map;
    }

    private Map<String, Object> toAchievementDetailMap(AchAchievement achievement) {
        Map<String, Object> map = toAchievementListMap(achievement);
        map.put("correspondingAuthor", achievement.getCorrespondingAuthor());
        map.put("coAuthors", achievement.getCoAuthors());
        map.put("journalName", achievement.getJournalName());
        map.put("journalZone", achievement.getJournalZone());
        map.put("impactFactor", achievement.getImpactFactor());
        map.put("doi", achievement.getDoi());

        map.put("patentType", achievement.getPatentType());
        map.put("patentNumber", achievement.getPatentNumber());
        map.put("inventor", achievement.getInventor());
        map.put("patentHolder", achievement.getPatentHolder());
        map.put("applicationDate", formatDate(achievement.getApplicationDate()));
        map.put("authorizationDate", formatDate(achievement.getAuthorizationDate()));
        map.put("patentStatus", achievement.getPatentStatus());

        map.put("bookType", achievement.getBookType());
        map.put("publisher", achievement.getPublisher());
        map.put("isbn", achievement.getIsbn());
        map.put("wordCount", achievement.getWordCount());

        map.put("awardName", achievement.getAwardName());
        map.put("awardLevel", achievement.getAwardLevel());
        map.put("awardGrade", achievement.getAwardGrade());
        map.put("awardee", achievement.getAwardee());
        map.put("awardOrganization", achievement.getAwardOrganization());
        map.put("awardDate", formatDate(achievement.getAwardDate()));
        map.put("certificateNumber", achievement.getCertificateNumber());

        map.put("transformationType", achievement.getTransformationType());
        map.put("transformationResult", achievement.getTransformationResult());
        map.put("partnerOrganization", achievement.getPartnerOrganization());
        map.put("principal", achievement.getPrincipal());
        map.put("contractDate", formatDate(achievement.getContractDate()));
        map.put("transformationStatus", achievement.getTransformationStatus());

        map.put("abstract", achievement.getAbstractText());
        map.put("remark", achievement.getRemark());
        map.put("submitTime", formatDateTime(achievement.getSubmitTime()));
        map.put("reviewer", achievement.getReviewer());
        map.put("reviewTime", formatDateTime(achievement.getReviewTime()));
        map.put("approveTime", formatDateTime(achievement.getApproveTime()));
        map.put("archiveTime", formatDateTime(achievement.getArchiveTime()));
        map.put("archivedBy", achievement.getArchivedBy());
        map.put("createdBy", achievement.getCreatedBy());
        map.put("updatedBy", achievement.getUpdatedBy());
        map.put("updatedAt", formatDateTime(achievement.getUpdatedAt()));
        return map;
    }

    private Map<String, Object> toReviewMap(AchAchievementReview review) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", review.getId());
        map.put("achievementId", review.getAchievementId());
        map.put("reviewStage", review.getReviewStage());
        map.put("reviewer", review.getReviewer());
        map.put("reviewerRole", review.getReviewerRole());
        map.put("result", review.getResult());
        map.put("comment", review.getComment());
        map.put("reviewTime", formatDateTime(review.getCreatedAt()));
        return map;
    }

    private Map<String, Object> toAttachmentMap(AchAchievementAttachment attachment) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", attachment.getId());
        map.put("achievementId", attachment.getAchievementId());
        map.put("name", attachment.getFileName());
        map.put("fileName", attachment.getFileName());
        map.put("size", attachment.getFileSize());
        map.put("fileSize", attachment.getFileSize());
        map.put("storagePath", attachment.getStoragePath());
        map.put("uploader", attachment.getUploader());
        map.put("uploadTime", formatDateTime(attachment.getCreatedAt()));
        map.put("createdAt", formatDateTime(attachment.getCreatedAt()));
        map.put("url", "/achievement/" + defaultLong(attachment.getAchievementId())
                + "/attachment/" + attachment.getId() + "/download");
        return map;
    }

    private Map<String, Object> toProjectLinkMap(Long relationId,
                                                 ProjProject project,
                                                 String relationType,
                                                 LocalDateTime linkedAt) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", relationId);
        map.put("projectId", project.getId());
        map.put("name", project.getName());
        map.put("projectName", project.getName());
        map.put("projectCode", project.getCode());
        map.put("department", project.getDepartment());
        map.put("leader", project.getLeader());
        map.put("status", project.getStatus());
        map.put("budget", defaultDecimal(project.getBudget()));
        map.put("approvedBudget", defaultDecimal(project.getApprovedBudget()));
        map.put("received", defaultDecimal(project.getReceived()));
        map.put("spent", defaultDecimal(project.getSpent()));
        map.put("relationType", defaultIfBlank(relationType, "related"));
        map.put("linkedAt", formatDateTime(linkedAt));
        return map;
    }

    private Map<String, Object> buildFundSummary(AchAchievement achievement) {
        Set<Long> projectIds = resolveLinkedProjectIds(achievement);
        if (projectIds.isEmpty()) {
            Map<String, Object> empty = new LinkedHashMap<>();
            empty.put("projectCount", 0);
            empty.put("totalBudget", BigDecimal.ZERO);
            empty.put("approvedBudget", BigDecimal.ZERO);
            empty.put("totalReceived", BigDecimal.ZERO);
            empty.put("totalSpent", BigDecimal.ZERO);
            empty.put("reimbursementAmount", BigDecimal.ZERO);
            empty.put("reimbursementCount", 0);
            empty.put("usageRate", BigDecimal.ZERO);
            return empty;
        }

        BigDecimal totalBudget = BigDecimal.ZERO;
        BigDecimal approvedBudget = BigDecimal.ZERO;
        BigDecimal totalReceived = BigDecimal.ZERO;
        BigDecimal totalSpent = BigDecimal.ZERO;
        for (Long projectId : projectIds) {
            ProjProject project = projProjectRepository.findById(projectId).orElse(null);
            if (project == null) {
                continue;
            }
            totalBudget = totalBudget.add(defaultDecimal(project.getBudget()));
            approvedBudget = approvedBudget.add(defaultDecimal(project.getApprovedBudget()));
            totalReceived = totalReceived.add(defaultDecimal(project.getReceived()));
            totalSpent = totalSpent.add(defaultDecimal(project.getSpent()));
        }

        BigDecimal reimbursementAmount = BigDecimal.ZERO;
        int reimbursementCount = 0;
        for (FundReimbursement reimbursement : fundReimbursementRepository.findAllByOrderByIdDesc()) {
            if (!projectIds.contains(reimbursement.getProjectId())) {
                continue;
            }
            if (!FUND_APPROVED_STATUS.contains(defaultIfBlank(reimbursement.getStatus(), ""))) {
                continue;
            }
            reimbursementAmount = reimbursementAmount.add(defaultDecimal(reimbursement.getAmount()));
            reimbursementCount++;
        }

        BigDecimal denominator = approvedBudget.compareTo(BigDecimal.ZERO) > 0 ? approvedBudget : totalBudget;

        Map<String, Object> map = new LinkedHashMap<>();
        map.put("projectCount", projectIds.size());
        map.put("totalBudget", totalBudget);
        map.put("approvedBudget", approvedBudget);
        map.put("totalReceived", totalReceived);
        map.put("totalSpent", totalSpent);
        map.put("reimbursementAmount", reimbursementAmount);
        map.put("reimbursementCount", reimbursementCount);
        map.put("usageRate", calcRate(totalSpent, denominator));
        return map;
    }

    private Set<Long> resolveLinkedProjectIds(AchAchievement achievement) {
        Set<Long> ids = new LinkedHashSet<>();
        if (achievement.getProjectId() != null) {
            ids.add(achievement.getProjectId());
        }
        for (AchAchievementProject link : achievementProjectRepository.findByAchievementIdOrderByIdAsc(achievement.getId())) {
            if (link.getProjectId() != null) {
                ids.add(link.getProjectId());
            }
        }
        return ids;
    }

    private void fillAchievementFromPayload(AchAchievement achievement, Map<String, Object> payload, boolean creating) {
        applyString(payload, "code", creating, achievement::setCode);

        String type = creating ? trimToNull(asString(payload.get("type")))
                : payload.containsKey("type") ? trimToNull(asString(payload.get("type"))) : null;
        if (creating && !StringUtils.hasText(type)) {
            throw new BizException(400, "type is required");
        }
        if (StringUtils.hasText(type)) {
            if (!TYPE_SET.contains(type)) {
                throw new BizException(400, "invalid type");
            }
            achievement.setType(type);
        }
        if (!StringUtils.hasText(achievement.getType())) {
            achievement.setType("paper");
        }

        applyString(payload, "title", creating, achievement::setTitle);
        if (!StringUtils.hasText(achievement.getTitle())) {
            throw new BizException(400, "title is required");
        }

        if (payload.containsKey("projectId") || creating) {
            Long projectId = asLong(payload.get("projectId"));
            if (projectId != null) {
                ProjProject project = getProjectOrThrow(projectId);
                applyProjectToAchievement(achievement, project);
            } else if (payload.containsKey("projectId") || creating) {
                clearProjectFromAchievement(achievement);
            }
        }

        applyString(payload, "department", creating, achievement::setDepartment);
        if (!StringUtils.hasText(achievement.getDepartment()) && achievement.getProjectId() != null) {
            projProjectRepository.findById(achievement.getProjectId())
                    .ifPresent(project -> achievement.setDepartment(project.getDepartment()));
        }

        if (creating && !StringUtils.hasText(achievement.getCreator())) {
            achievement.setCreator(currentDisplayName());
        }

        applyString(payload, "author", creating, achievement::setAuthor);
        applyString(payload, "correspondingAuthor", creating, achievement::setCorrespondingAuthor);
        applyString(payload, "coAuthors", creating, achievement::setCoAuthors);
        applyString(payload, "journalName", creating, achievement::setJournalName);
        applyString(payload, "journalZone", creating, achievement::setJournalZone);
        applyDecimal(payload, "impactFactor", creating, achievement::setImpactFactor);
        applyDate(payload, "publishDate", creating, achievement::setPublishDate);
        applyString(payload, "doi", creating, achievement::setDoi);

        applyString(payload, "patentType", creating, achievement::setPatentType);
        applyString(payload, "patentNumber", creating, achievement::setPatentNumber);
        applyString(payload, "inventor", creating, achievement::setInventor);
        applyString(payload, "patentHolder", creating, achievement::setPatentHolder);
        applyDate(payload, "applicationDate", creating, achievement::setApplicationDate);
        applyDate(payload, "authorizationDate", creating, achievement::setAuthorizationDate);
        applyString(payload, "patentStatus", creating, achievement::setPatentStatus);

        applyString(payload, "bookType", creating, achievement::setBookType);
        applyString(payload, "publisher", creating, achievement::setPublisher);
        applyString(payload, "isbn", creating, achievement::setIsbn);
        applyDecimal(payload, "wordCount", creating, achievement::setWordCount);

        applyString(payload, "awardName", creating, achievement::setAwardName);
        applyString(payload, "awardLevel", creating, achievement::setAwardLevel);
        applyString(payload, "awardGrade", creating, achievement::setAwardGrade);
        applyString(payload, "awardee", creating, achievement::setAwardee);
        applyString(payload, "awardOrganization", creating, achievement::setAwardOrganization);
        applyDate(payload, "awardDate", creating, achievement::setAwardDate);
        applyString(payload, "certificateNumber", creating, achievement::setCertificateNumber);

        applyString(payload, "transformationType", creating, achievement::setTransformationType);
        applyString(payload, "transformationResult", creating, achievement::setTransformationResult);
        applyString(payload, "partnerOrganization", creating, achievement::setPartnerOrganization);
        applyString(payload, "principal", creating, achievement::setPrincipal);
        applyDecimal(payload, "transformationAmount", creating, achievement::setTransformationAmount);
        applyDate(payload, "contractDate", creating, achievement::setContractDate);
        applyString(payload, "transformationStatus", creating, achievement::setTransformationStatus);

        applyString(payload, "abstract", creating, achievement::setAbstractText);
        applyString(payload, "remark", creating, achievement::setRemark);

        if (payload.containsKey("status")) {
            achievement.setStatus(normalizeStatus(asString(payload.get("status"))));
        }
        if (!StringUtils.hasText(achievement.getStatus())) {
            achievement.setStatus("draft");
        }

        if ("pending".equals(achievement.getStatus()) && achievement.getSubmitTime() == null) {
            achievement.setSubmitTime(LocalDateTime.now());
        }
        if ("approved".equals(achievement.getStatus()) && achievement.getApproveTime() == null) {
            achievement.setApproveTime(LocalDateTime.now());
        }
        if ("archived".equals(achievement.getStatus()) && achievement.getArchiveTime() == null) {
            achievement.setArchiveTime(LocalDateTime.now());
            if (!StringUtils.hasText(achievement.getArchivedBy())) {
                achievement.setArchivedBy(currentDisplayName());
            }
        }
    }

    private void applyProjectToAchievement(AchAchievement achievement, ProjProject project) {
        achievement.setProjectId(project.getId());
        achievement.setProjectCode(project.getCode());
        achievement.setProjectName(project.getName());
        if (!StringUtils.hasText(achievement.getDepartment())) {
            achievement.setDepartment(project.getDepartment());
        }
    }

    private void clearProjectFromAchievement(AchAchievement achievement) {
        achievement.setProjectId(null);
        achievement.setProjectCode(null);
        achievement.setProjectName(null);
    }

    private void resetProjectLinks(AchAchievement achievement, Object rawProjectIds) {
        Set<Long> ids = new LinkedHashSet<>(asLongList(rawProjectIds));
        if (achievement.getProjectId() != null) {
            ids.add(achievement.getProjectId());
        }

        List<ProjProject> projects = new ArrayList<>();
        for (Long id : ids) {
            if (id == null) {
                continue;
            }
            projects.add(getProjectOrThrow(id));
        }

        if (achievement.getProjectId() == null && !projects.isEmpty()) {
            applyProjectToAchievement(achievement, projects.get(0));
            achievement.setUpdatedBy(currentUsername());
            achievementRepository.save(achievement);
        }

        achievementProjectRepository.deleteByAchievementId(achievement.getId());
        for (ProjProject project : projects) {
            AchAchievementProject relation = new AchAchievementProject();
            relation.setAchievementId(achievement.getId());
            relation.setProjectId(project.getId());
            relation.setProjectCode(project.getCode());
            relation.setProjectName(project.getName());
            relation.setDepartment(project.getDepartment());
            relation.setRelationType(Objects.equals(achievement.getProjectId(), project.getId()) ? "primary" : "related");
            relation.setCreatedBy(currentUsername());
            achievementProjectRepository.save(relation);
        }
    }

    private void syncAttachments(Long achievementId, Object rawAttachments) {
        if (rawAttachments == null) {
            return;
        }

        Set<Long> targetIds = parseAttachmentIds(rawAttachments);
        List<AchAchievementAttachment> current = achievementAttachmentRepository.findByAchievementIdOrderByIdDesc(achievementId);

        for (AchAchievementAttachment attachment : current) {
            if (!targetIds.contains(attachment.getId())) {
                attachment.setAchievementId(null);
                achievementAttachmentRepository.save(attachment);
            }
        }

        for (Long id : targetIds) {
            achievementAttachmentRepository.findById(id).ifPresent(attachment -> {
                attachment.setAchievementId(achievementId);
                achievementAttachmentRepository.save(attachment);
            });
        }
    }

    private Set<Long> parseAttachmentIds(Object rawAttachments) {
        Set<Long> ids = new LinkedHashSet<>();
        if (rawAttachments instanceof List<?> list) {
            for (Object item : list) {
                Long id = asLong(item);
                if (id == null && item instanceof Map<?, ?> map) {
                    id = asLong(map.get("id"));
                }
                if (id != null) {
                    ids.add(id);
                }
            }
            return ids;
        }

        if (rawAttachments instanceof String text && StringUtils.hasText(text)) {
            for (String part : text.split(",")) {
                Long id = asLong(part);
                if (id != null) {
                    ids.add(id);
                }
            }
        }
        return ids;
    }

    private void syncProjectProgressForApprovedAchievement(AchAchievement achievement) {
        if (achievement.getProjectId() == null) {
            return;
        }
        ProjProject project = projProjectRepository.findById(achievement.getProjectId()).orElse(null);
        if (project == null) {
            return;
        }

        int progress = project.getProgress() == null ? 0 : project.getProgress();
        if (progress < 100) {
            progress = Math.min(100, progress + 5);
            project.setProgress(progress);
            if (progress >= 100 && !"completed".equals(project.getStatus()) && !"archived".equals(project.getStatus())) {
                project.setProgressStatus("ahead");
            } else if (!StringUtils.hasText(project.getProgressStatus())) {
                project.setProgressStatus("ontrack");
            }
            project.setUpdatedBy(currentUsername());
            projProjectRepository.save(project);
        }
    }

    private Path resolveStorageRoot() {
        Path root = Paths.get(achievementStoragePath);
        if (!root.isAbsolute()) {
            root = Paths.get(System.getProperty("user.dir")).resolve(root).normalize();
        }
        return root;
    }

    private void removeFileSilently(String path) {
        if (!StringUtils.hasText(path)) {
            return;
        }
        try {
            Files.deleteIfExists(Paths.get(path));
        } catch (Exception ignored) {
            // Ignore file deletion exceptions.
        }
    }

    private String resolveAuthor(AchAchievement achievement) {
        if (StringUtils.hasText(achievement.getAuthor())) {
            return achievement.getAuthor();
        }
        if ("patent".equals(achievement.getType()) && StringUtils.hasText(achievement.getInventor())) {
            return achievement.getInventor();
        }
        if ("award".equals(achievement.getType()) && StringUtils.hasText(achievement.getAwardee())) {
            return achievement.getAwardee();
        }
        if ("transformation".equals(achievement.getType()) && StringUtils.hasText(achievement.getPrincipal())) {
            return achievement.getPrincipal();
        }
        return achievement.getCreator();
    }

    private String resolveResearcherName(AchAchievement achievement) {
        if (StringUtils.hasText(achievement.getCreator())) {
            return achievement.getCreator();
        }
        return defaultIfBlank(resolveAuthor(achievement), "Unknown");
    }

    private LocalDate resolveAchievementDate(AchAchievement achievement) {
        if (achievement.getPublishDate() != null) {
            return achievement.getPublishDate();
        }
        if (achievement.getAuthorizationDate() != null) {
            return achievement.getAuthorizationDate();
        }
        if (achievement.getAwardDate() != null) {
            return achievement.getAwardDate();
        }
        if (achievement.getContractDate() != null) {
            return achievement.getContractDate();
        }
        if (achievement.getApplicationDate() != null) {
            return achievement.getApplicationDate();
        }
        if (achievement.getCreatedAt() != null) {
            return achievement.getCreatedAt().toLocalDate();
        }
        return null;
    }

    private Integer resolveAchievementYear(AchAchievement achievement) {
        LocalDate date = resolveAchievementDate(achievement);
        return date == null ? null : date.getYear();
    }

    private Map<String, Object> newYearStatRow(Integer year) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("year", year);
        row.put("total", 0);
        row.put("paper", 0);
        row.put("patent", 0);
        row.put("book", 0);
        row.put("award", 0);
        row.put("transformation", 0);
        row.put("approved", 0);
        return row;
    }
    private String typeText(String type) {
        return switch (type) {
            case "paper" -> "论文";
            case "patent" -> "专利";
            case "book" -> "著作";
            case "award" -> "获奖";
            case "transformation" -> "成果转化";
            default -> defaultIfBlank(type, "未知");
        };
    }
    private String statusText(String status) {
        return switch (status) {
            case "draft" -> "Draft";
            case "pending" -> "Pending";
            case "reviewing" -> "Reviewing";
            case "approved" -> "Approved";
            case "rejected" -> "Rejected";
            case "archived" -> "Archived";
            default -> defaultIfBlank(status, "Unknown");
        };
    }

    private String normalizeStatus(String status) {
        String value = trimToNull(status);
        if (!StringUtils.hasText(value)) {
            return "draft";
        }
        return switch (value) {
            case "submitted" -> "pending";
            case "pass" -> "approved";
            case "deny" -> "rejected";
            default -> value;
        };
    }

    private String generateAchievementCode() {
        LocalDate today = LocalDate.now();
        while (true) {
            String code = "ACH" + today.toString().replace("-", "") + String.format("%04d", new Random().nextInt(10000));
            if (achievementRepository.findByCode(code).isEmpty()) {
                return code;
            }
        }
    }

    private AchAchievement getAchievementOrThrow(Long id) {
        AchAchievement achievement = achievementRepository.findById(id)
                .orElseThrow(() -> new BizException(404, "achievement not found"));
        assertAchievementReadable(achievement);
        return achievement;
    }

    private ProjProject getProjectOrThrow(Long id) {
        ProjProject project = projProjectRepository.findById(id)
                .orElseThrow(() -> new BizException(404, "project not found"));
        if (!canReadProject(project)) {
            throw new BizException(403, "no permission to access project");
        }
        return project;
    }

    private AchAchievementAttachment getAttachmentOrThrow(Long achievementId, Long attachmentId) {
        AchAchievementAttachment attachment = achievementAttachmentRepository.findById(attachmentId)
                .orElseThrow(() -> new BizException(404, "attachment not found"));
        if (!Objects.equals(attachment.getAchievementId(), achievementId)) {
            throw new BizException(404, "attachment not found");
        }
        return attachment;
    }

    private void assertAchievementReadPermission() {
        String role = currentRole();
        if (!ACH_DATA_READ_ROLES.contains(role)) {
            throw new BizException(403, "Current role has no permission to access achievement module");
        }
    }

    private void assertAchievementSubmitPermission(String action) {
        String role = currentRole();
        if (!ACH_SUBMIT_ROLES.contains(role)) {
            throw new BizException(403, "Current role has no permission to submit " + action);
        }
    }

    private void assertAchievementReadable(AchAchievement achievement) {
        assertAchievementReadPermission();
        if (!canReadAchievement(achievement)) {
            throw new BizException(403, "No permission to access this achievement");
        }
    }

    private void assertAchievementManagePermission(AchAchievement achievement) {
        assertAchievementReadable(achievement);
        if (!canManageAchievement(achievement)) {
            throw new BizException(403, "No permission to modify this achievement");
        }
    }

    private void assertAchievementReviewPermission(AchAchievement achievement) {
        String role = currentRole();
        if (!ACH_REVIEW_ROLES.contains(role)) {
            throw new BizException(403, "Current role has no permission to review achievement");
        }
        if (!canReviewAchievement(achievement)) {
            throw new BizException(403, "No permission to review this achievement");
        }
        if (isAchievementOwner(achievement)) {
            throw new BizException(403, "不能审核自己登记的成果，请由其他科研管理人员审核");
        }
    }

    private boolean canReadAchievement(AchAchievement achievement) {
        if (achievement == null) {
            return false;
        }
        String role = currentRole();
        boolean owner = isAchievementOwner(achievement);
        String department = resolveAchievementDepartment(achievement);
        boolean baseAllowed;
        if ("admin".equals(role) || "research_manager".equals(role) || "department_head".equals(role)) {
            baseAllowed = true;
        } else if ("researcher".equals(role)) {
            baseAllowed = owner;
        } else {
            baseAllowed = false;
        }
        return baseAllowed && roleDataScopeService.canAccessDepartment(department, owner);
    }

    private boolean canManageAchievement(AchAchievement achievement) {
        if (achievement == null) {
            return false;
        }
        String role = currentRole();
        boolean owner = isAchievementOwner(achievement);
        String department = resolveAchievementDepartment(achievement);
        boolean baseAllowed = false;
        if ("research_manager".equals(role)) {
            baseAllowed = true;
        } else if ("researcher".equals(role)) {
            baseAllowed = owner && !"archived".equals(defaultIfBlank(achievement.getStatus(), "draft"));
        }
        return baseAllowed && roleDataScopeService.canAccessDepartment(department, owner);
    }

    private boolean canReviewAchievement(AchAchievement achievement) {
        if (achievement == null) {
            return false;
        }
        String role = currentRole();
        boolean owner = isAchievementOwner(achievement);
        String department = resolveAchievementDepartment(achievement);
        boolean baseAllowed = "research_manager".equals(role);
        return baseAllowed && roleDataScopeService.canAccessDepartment(department, owner);
    }

    private boolean canReadProject(ProjProject project) {
        if (project == null) {
            return false;
        }
        String role = currentRole();
        boolean owner = isProjectOwner(project);
        boolean baseAllowed;
        if ("admin".equals(role) || "research_manager".equals(role)) {
            baseAllowed = true;
        } else if ("researcher".equals(role)) {
            baseAllowed = owner;
        } else {
            baseAllowed = false;
        }
        return baseAllowed && roleDataScopeService.canAccessDepartment(project.getDepartment(), owner);
    }

    private boolean isAchievementOwner(AchAchievement achievement) {
        String username = currentUsername();
        String displayName = currentDisplayName();
        if (StringUtils.hasText(achievement.getCreatedBy()) && achievement.getCreatedBy().equals(username)) {
            return true;
        }
        if (StringUtils.hasText(achievement.getCreator())
                && (achievement.getCreator().equals(displayName) || achievement.getCreator().equals(username))) {
            return true;
        }
        if (StringUtils.hasText(achievement.getAuthor())
                && (achievement.getAuthor().equals(displayName) || achievement.getAuthor().equals(username))) {
            return true;
        }
        if (StringUtils.hasText(achievement.getInventor())
                && (achievement.getInventor().equals(displayName) || achievement.getInventor().equals(username))) {
            return true;
        }
        if (StringUtils.hasText(achievement.getAwardee())
                && (achievement.getAwardee().equals(displayName) || achievement.getAwardee().equals(username))) {
            return true;
        }
        if (StringUtils.hasText(achievement.getPrincipal())
                && (achievement.getPrincipal().equals(displayName) || achievement.getPrincipal().equals(username))) {
            return true;
        }
        if (achievement.getProjectId() != null) {
            ProjProject project = projProjectRepository.findById(achievement.getProjectId()).orElse(null);
            if (isProjectOwner(project)) {
                return true;
            }
        }
        for (AchAchievementProject link : achievementProjectRepository.findByAchievementIdOrderByIdAsc(achievement.getId())) {
            if (link.getProjectId() == null) {
                continue;
            }
            ProjProject project = projProjectRepository.findById(link.getProjectId()).orElse(null);
            if (isProjectOwner(project)) {
                return true;
            }
        }
        return false;
    }

    private String resolveAchievementDepartment(AchAchievement achievement) {
        if (achievement == null) {
            return null;
        }
        if (StringUtils.hasText(achievement.getDepartment())) {
            return achievement.getDepartment();
        }
        if (achievement.getProjectId() != null) {
            ProjProject project = projProjectRepository.findById(achievement.getProjectId()).orElse(null);
            if (project != null && StringUtils.hasText(project.getDepartment())) {
                return project.getDepartment();
            }
        }
        for (AchAchievementProject link : achievementProjectRepository.findByAchievementIdOrderByIdAsc(achievement.getId())) {
            if (link.getProjectId() == null) {
                continue;
            }
            ProjProject project = projProjectRepository.findById(link.getProjectId()).orElse(null);
            if (project != null && StringUtils.hasText(project.getDepartment())) {
                return project.getDepartment();
            }
        }
        return null;
    }

    private boolean isProjectOwner(ProjProject project) {
        if (project == null) {
            return false;
        }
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

    private List<Map<String, Object>> readListMap(String json) {
        if (!StringUtils.hasText(json)) {
            return Collections.emptyList();
        }
        try {
            return objectMapper.readValue(json, LIST_MAP_TYPE);
        } catch (Exception ex) {
            return Collections.emptyList();
        }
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

    private String formatDate(LocalDate date) {
        return date == null ? null : date.toString();
    }

    private String formatDateTime(LocalDateTime dateTime) {
        return dateTime == null ? null : dateTime.toString().replace('T', ' ');
    }

    private void applyString(Map<String, Object> payload, String key, boolean creating, Consumer<String> setter) {
        if (!creating && !payload.containsKey(key)) {
            return;
        }
        setter.accept(trimToNull(asString(payload.get(key))));
    }

    private void applyDate(Map<String, Object> payload, String key, boolean creating, Consumer<LocalDate> setter) {
        if (!creating && !payload.containsKey(key)) {
            return;
        }
        setter.accept(asLocalDate(payload.get(key)));
    }

    private void applyDecimal(Map<String, Object> payload, String key, boolean creating, Consumer<BigDecimal> setter) {
        if (!creating && !payload.containsKey(key)) {
            return;
        }
        setter.accept(asDecimal(payload.get(key)));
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

    private String trimToNull(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        return value.trim();
    }

    private String asString(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    private Long asLong(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return Long.parseLong(String.valueOf(value).trim());
        } catch (Exception ex) {
            return null;
        }
    }

    private Integer asInt(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return Integer.parseInt(String.valueOf(value).trim());
        } catch (Exception ex) {
            return null;
        }
    }

    private BigDecimal asDecimal(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return new BigDecimal(String.valueOf(value).trim());
        } catch (Exception ex) {
            return null;
        }
    }

    private LocalDate asLocalDate(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof LocalDate date) {
            return date;
        }
        String text = String.valueOf(value).trim();
        if (!StringUtils.hasText(text)) {
            return null;
        }
        try {
            return LocalDate.parse(text);
        } catch (Exception ex) {
            try {
                return LocalDateTime.parse(text.replace(" ", "T")).toLocalDate();
            } catch (Exception ignored) {
                return null;
            }
        }
    }

    private BigDecimal calcRate(BigDecimal numerator, BigDecimal denominator) {
        BigDecimal top = defaultDecimal(numerator);
        BigDecimal bottom = defaultDecimal(denominator);
        if (bottom.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        return top.multiply(BigDecimal.valueOf(100)).divide(bottom, 2, RoundingMode.HALF_UP);
    }

    private long countApprovedOrArchived(List<AchAchievement> rows) {
        return rows.stream()
                .filter(item -> "approved".equals(item.getStatus()) || "archived".equals(item.getStatus()))
                .count();
    }

    private long countPending(List<AchAchievement> rows) {
        return rows.stream()
                .filter(item -> "pending".equals(item.getStatus()))
                .count();
    }

    private long countArchived(List<AchAchievement> rows) {
        return rows.stream()
                .filter(item -> "archived".equals(item.getStatus()))
                .count();
    }

    private BigDecimal sumTransformationAmount(List<AchAchievement> rows) {
        return rows.stream()
                .map(AchAchievement::getTransformationAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal defaultDecimal(Object value) {
        if (value instanceof BigDecimal decimal) {
            return decimal;
        }
        if (value instanceof Number number) {
            return BigDecimal.valueOf(number.doubleValue());
        }
        if (value instanceof String text && StringUtils.hasText(text)) {
            try {
                return new BigDecimal(text);
            } catch (Exception ignored) {
                return BigDecimal.ZERO;
            }
        }
        return BigDecimal.ZERO;
    }

    private Long defaultLong(Long value) {
        return value == null ? 0L : value;
    }

    private String defaultIfBlank(String value, String fallback) {
        return StringUtils.hasText(value) ? value : fallback;
    }

    private boolean containsIgnoreCase(String source, String keyword) {
        if (!StringUtils.hasText(source) || !StringUtils.hasText(keyword)) {
            return false;
        }
        return source.toLowerCase(Locale.ROOT).contains(keyword.toLowerCase(Locale.ROOT));
    }

    private int asIntValue(Object value) {
        Integer number = asInt(value);
        return number == null ? 0 : number;
    }

    private long asLongValue(Object value) {
        if (value instanceof Number number) {
            return number.longValue();
        }
        Long parsed = asLong(value);
        return parsed == null ? 0L : parsed;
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

    private List<Long> asLongList(Object value) {
        if (value instanceof List<?> list) {
            List<Long> ids = new ArrayList<>();
            for (Object item : list) {
                Long id = asLong(item);
                if (id != null) {
                    ids.add(id);
                }
            }
            return ids;
        }
        if (value instanceof String text && StringUtils.hasText(text)) {
            String trimmed = text.trim();
            if (trimmed.startsWith("[") && trimmed.endsWith("]")) {
                try {
                    List<Object> items = objectMapper.readValue(trimmed, LIST_OBJECT_TYPE);
                    List<Long> ids = new ArrayList<>();
                    for (Object item : items) {
                        Long id = asLong(item);
                        if (id != null) {
                            ids.add(id);
                        }
                    }
                    return ids;
                } catch (Exception ignored) {
                    // fallback to comma split
                }
            }
            List<Long> ids = new ArrayList<>();
            for (String part : trimmed.split(",")) {
                Long id = asLong(part);
                if (id != null) {
                    ids.add(id);
                }
            }
            return ids;
        }
        return Collections.emptyList();
    }

    private <T> List<T> slice(List<T> rows, int page, int pageSize) {
        if (rows == null || rows.isEmpty()) {
            return Collections.emptyList();
        }
        int safePage = Math.max(page, 1);
        int safeSize = Math.max(pageSize, 1);
        int from = (safePage - 1) * safeSize;
        if (from >= rows.size()) {
            return Collections.emptyList();
        }
        int to = Math.min(from + safeSize, rows.size());
        return rows.subList(from, to);
    }

    private String currentUsername() {
        JwtUserPrincipal principal = currentPrincipal();
        return principal == null ? "system" : principal.username();
    }

    private String currentDisplayName() {
        JwtUserPrincipal principal = currentPrincipal();
        if (principal == null) {
            return "system";
        }
        return sysUserRepository.findByIdAndDeletedFalse(principal.userId())
                .map(SysUser::getName)
                .orElse(principal.username());
    }

    private String currentRole() {
        JwtUserPrincipal principal = currentPrincipal();
        return principal == null ? "system" : principal.role();
    }

    private JwtUserPrincipal currentPrincipal() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getPrincipal() == null) {
            return null;
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof JwtUserPrincipal jwtUserPrincipal) {
            return jwtUserPrincipal;
        }
        return null;
    }
}

