package com.yiyuankeyan.controller;

import com.yiyuankeyan.security.RequireRole;
import com.yiyuankeyan.service.AchievementService;
import com.yiyuankeyan.utils.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/achievement")
public class AchievementController {

    private final AchievementService achievementService;

    @GetMapping("/list")
    @RequireRole({"admin", "research_manager", "researcher"})
    public ApiResponse<Map<String, Object>> list(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.success(achievementService.listAchievements(queryParams));
    }

    @GetMapping("/{id}")
    @RequireRole({"admin", "research_manager", "researcher"})
    public ApiResponse<Map<String, Object>> detail(@PathVariable Long id) {
        return ApiResponse.success(achievementService.getAchievementDetail(id));
    }

    @PostMapping("/create")
    @RequireRole({"researcher"})
    public ApiResponse<Map<String, Object>> create(@RequestBody Map<String, Object> payload, HttpServletRequest request) {
        return ApiResponse.success(achievementService.createAchievement(payload, request.getRemoteAddr()));
    }

    @PutMapping("/{id}")
    @RequireRole({"research_manager", "researcher"})
    public ApiResponse<Map<String, Object>> update(@PathVariable Long id,
                                                   @RequestBody Map<String, Object> payload,
                                                   HttpServletRequest request) {
        return ApiResponse.success(achievementService.updateAchievement(id, payload, request.getRemoteAddr()));
    }

    @DeleteMapping("/{id}")
    @RequireRole({"admin", "research_manager", "researcher"})
    public ApiResponse<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        achievementService.deleteAchievement(id, request.getRemoteAddr());
        return ApiResponse.success();
    }

    @PostMapping("/{id}/submit")
    @RequireRole({"researcher"})
    public ApiResponse<Void> submit(@PathVariable Long id, HttpServletRequest request) {
        achievementService.submitAchievement(id, request.getRemoteAddr());
        return ApiResponse.success();
    }

    @PostMapping("/batch-delete")
    @RequireRole({"admin", "research_manager", "researcher"})
    public ApiResponse<Void> batchDelete(@RequestBody Map<String, Object> payload, HttpServletRequest request) {
        achievementService.batchDeleteAchievements(parseIdList(payload.get("ids")), request.getRemoteAddr());
        return ApiResponse.success();
    }

    @GetMapping("/export")
    @RequireRole({"admin", "research_manager", "department_head", "researcher"})
    public ResponseEntity<byte[]> export(@RequestParam Map<String, String> queryParams) {
        byte[] data = achievementService.exportAchievementList(queryParams);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''achievement_list.xlsx")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(data);
    }

    @GetMapping("/paper/list")
    @RequireRole({"admin", "research_manager", "researcher"})
    public ApiResponse<Map<String, Object>> paperList(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.success(achievementService.listAchievementByType("paper", queryParams));
    }

    @PostMapping("/paper/create")
    @RequireRole({"researcher"})
    public ApiResponse<Map<String, Object>> createPaper(@RequestBody Map<String, Object> payload, HttpServletRequest request) {
        return ApiResponse.success(achievementService.createAchievementByType("paper", payload, request.getRemoteAddr()));
    }

    @PutMapping("/paper/{id}")
    @RequireRole({"research_manager", "researcher"})
    public ApiResponse<Map<String, Object>> updatePaper(@PathVariable Long id,
                                                        @RequestBody Map<String, Object> payload,
                                                        HttpServletRequest request) {
        return ApiResponse.success(achievementService.updateAchievementByType("paper", id, payload, request.getRemoteAddr()));
    }

    @GetMapping("/patent/list")
    @RequireRole({"admin", "research_manager", "researcher"})
    public ApiResponse<Map<String, Object>> patentList(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.success(achievementService.listAchievementByType("patent", queryParams));
    }

    @PostMapping("/patent/create")
    @RequireRole({"researcher"})
    public ApiResponse<Map<String, Object>> createPatent(@RequestBody Map<String, Object> payload, HttpServletRequest request) {
        return ApiResponse.success(achievementService.createAchievementByType("patent", payload, request.getRemoteAddr()));
    }

    @PutMapping("/patent/{id}")
    @RequireRole({"research_manager", "researcher"})
    public ApiResponse<Map<String, Object>> updatePatent(@PathVariable Long id,
                                                         @RequestBody Map<String, Object> payload,
                                                         HttpServletRequest request) {
        return ApiResponse.success(achievementService.updateAchievementByType("patent", id, payload, request.getRemoteAddr()));
    }

    @GetMapping("/book/list")
    @RequireRole({"admin", "research_manager", "researcher"})
    public ApiResponse<Map<String, Object>> bookList(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.success(achievementService.listAchievementByType("book", queryParams));
    }

    @PostMapping("/book/create")
    @RequireRole({"researcher"})
    public ApiResponse<Map<String, Object>> createBook(@RequestBody Map<String, Object> payload, HttpServletRequest request) {
        return ApiResponse.success(achievementService.createAchievementByType("book", payload, request.getRemoteAddr()));
    }

    @PutMapping("/book/{id}")
    @RequireRole({"research_manager", "researcher"})
    public ApiResponse<Map<String, Object>> updateBook(@PathVariable Long id,
                                                       @RequestBody Map<String, Object> payload,
                                                       HttpServletRequest request) {
        return ApiResponse.success(achievementService.updateAchievementByType("book", id, payload, request.getRemoteAddr()));
    }

    @GetMapping("/award/list")
    @RequireRole({"admin", "research_manager", "researcher"})
    public ApiResponse<Map<String, Object>> awardList(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.success(achievementService.listAchievementByType("award", queryParams));
    }

    @PostMapping("/award/create")
    @RequireRole({"researcher"})
    public ApiResponse<Map<String, Object>> createAward(@RequestBody Map<String, Object> payload, HttpServletRequest request) {
        return ApiResponse.success(achievementService.createAchievementByType("award", payload, request.getRemoteAddr()));
    }

    @PutMapping("/award/{id}")
    @RequireRole({"research_manager", "researcher"})
    public ApiResponse<Map<String, Object>> updateAward(@PathVariable Long id,
                                                        @RequestBody Map<String, Object> payload,
                                                        HttpServletRequest request) {
        return ApiResponse.success(achievementService.updateAchievementByType("award", id, payload, request.getRemoteAddr()));
    }

    @GetMapping("/transformation/list")
    @RequireRole({"admin", "research_manager", "researcher"})
    public ApiResponse<Map<String, Object>> transformationList(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.success(achievementService.listAchievementByType("transformation", queryParams));
    }

    @PostMapping("/transformation/create")
    @RequireRole({"researcher"})
    public ApiResponse<Map<String, Object>> createTransformation(@RequestBody Map<String, Object> payload,
                                                                 HttpServletRequest request) {
        return ApiResponse.success(achievementService.createAchievementByType("transformation", payload, request.getRemoteAddr()));
    }

    @PutMapping("/transformation/{id}")
    @RequireRole({"research_manager", "researcher"})
    public ApiResponse<Map<String, Object>> updateTransformation(@PathVariable Long id,
                                                                 @RequestBody Map<String, Object> payload,
                                                                 HttpServletRequest request) {
        return ApiResponse.success(achievementService.updateAchievementByType("transformation", id, payload, request.getRemoteAddr()));
    }

    @GetMapping("/pending/list")
    @RequireRole({"research_manager"})
    public ApiResponse<Map<String, Object>> pendingList(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.success(achievementService.listPendingAchievements(queryParams));
    }

    @PostMapping("/{id}/review")
    @RequireRole({"research_manager"})
    public ApiResponse<Void> review(@PathVariable Long id,
                                    @RequestBody Map<String, Object> payload,
                                    HttpServletRequest request) {
        achievementService.reviewAchievement(id, payload, request.getRemoteAddr());
        return ApiResponse.success();
    }

    @GetMapping("/{id}/review-history")
    @RequireRole({"admin", "research_manager", "researcher"})
    public ApiResponse<List<Map<String, Object>>> reviewHistory(@PathVariable Long id) {
        return ApiResponse.success(achievementService.getAchievementReviewHistory(id));
    }

    @PostMapping("/batch-review")
    @RequireRole({"research_manager"})
    public ApiResponse<Void> batchReview(@RequestBody Map<String, Object> payload, HttpServletRequest request) {
        achievementService.batchReviewAchievements(payload, request.getRemoteAddr());
        return ApiResponse.success();
    }

    @GetMapping("/archived/list")
    @RequireRole({"admin", "research_manager", "researcher"})
    public ApiResponse<Map<String, Object>> archivedList(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.success(achievementService.listArchivedAchievements(queryParams));
    }

    @PostMapping("/{id}/archive")
    @RequireRole({"research_manager"})
    public ApiResponse<Void> archive(@PathVariable Long id, HttpServletRequest request) {
        achievementService.archiveAchievement(id, request.getRemoteAddr());
        return ApiResponse.success();
    }

    @PostMapping("/batch-archive")
    @RequireRole({"research_manager"})
    public ApiResponse<Void> batchArchive(@RequestBody Map<String, Object> payload, HttpServletRequest request) {
        achievementService.batchArchiveAchievements(parseIdList(payload.get("ids")), request.getRemoteAddr());
        return ApiResponse.success();
    }

    @GetMapping("/archived/export")
    @RequireRole({"admin", "research_manager", "department_head", "researcher"})
    public ResponseEntity<byte[]> exportArchived(@RequestParam Map<String, String> queryParams) {
        byte[] data = achievementService.exportArchivedAchievementList(queryParams);
        String filename = "achievement_archive_" + java.time.LocalDate.now() + ".xlsx";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename*=UTF-8''" + java.net.URLEncoder.encode(filename, StandardCharsets.UTF_8))
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(data);
    }

    @GetMapping("/statistics/overview")
    @RequireRole({"admin", "research_manager", "researcher"})
    public ApiResponse<Map<String, Object>> statisticsOverview() {
        return ApiResponse.success(achievementService.getAchievementStatistics());
    }

    @GetMapping("/statistics/by-type")
    @RequireRole({"admin", "research_manager", "researcher"})
    public ApiResponse<List<Map<String, Object>>> statisticsByType() {
        return ApiResponse.success(achievementService.getAchievementStatisticsByType());
    }

    @GetMapping("/statistics/by-department")
    @RequireRole({"admin", "research_manager", "researcher"})
    public ApiResponse<List<Map<String, Object>>> statisticsByDepartment() {
        return ApiResponse.success(achievementService.getAchievementStatisticsByDepartment());
    }

    @GetMapping("/statistics/by-researcher")
    @RequireRole({"admin", "research_manager", "researcher"})
    public ApiResponse<List<Map<String, Object>>> statisticsByResearcher(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.success(achievementService.getAchievementStatisticsByResearcher(queryParams));
    }

    @GetMapping("/statistics/by-year")
    @RequireRole({"admin", "research_manager", "researcher"})
    public ApiResponse<List<Map<String, Object>>> statisticsByYear(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.success(achievementService.getAchievementStatisticsByYear(queryParams));
    }

    @GetMapping("/statistics/trend")
    @RequireRole({"admin", "research_manager", "researcher"})
    public ApiResponse<Map<String, Object>> trend(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.success(achievementService.getAchievementTrend(queryParams));
    }

    @PostMapping(value = "/{id}/attachment", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @RequireRole({"research_manager", "researcher"})
    public ApiResponse<Map<String, Object>> uploadAttachment(@PathVariable Long id,
                                                             @RequestPart("file") MultipartFile file,
                                                             HttpServletRequest request) {
        return ApiResponse.success(achievementService.uploadAchievementAttachment(id, file, request.getRemoteAddr()));
    }

    @DeleteMapping("/{id}/attachment/{attachmentId}")
    @RequireRole({"research_manager", "researcher"})
    public ApiResponse<Void> deleteAttachment(@PathVariable Long id,
                                              @PathVariable Long attachmentId,
                                              HttpServletRequest request) {
        achievementService.deleteAchievementAttachment(id, attachmentId, request.getRemoteAddr());
        return ApiResponse.success();
    }

    @GetMapping("/{id}/attachment/{attachmentId}/download")
    @RequireRole({"admin", "research_manager", "researcher"})
    public ResponseEntity<Resource> downloadAttachment(@PathVariable Long id, @PathVariable Long attachmentId) {
        Resource resource = achievementService.downloadAchievementAttachment(id, attachmentId);
        String filename = resource.getFilename() == null ? "attachment" : resource.getFilename();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''"
                        + java.net.URLEncoder.encode(filename, StandardCharsets.UTF_8))
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }

    @GetMapping("/{id}/projects")
    @RequireRole({"admin", "research_manager", "researcher"})
    public ApiResponse<List<Map<String, Object>>> projects(@PathVariable Long id) {
        return ApiResponse.success(achievementService.getAchievementProjects(id));
    }

    @PostMapping("/{id}/projects")
    @RequireRole({"research_manager", "researcher"})
    public ApiResponse<Map<String, Object>> linkProjects(@PathVariable Long id,
                                                         @RequestBody Map<String, Object> payload,
                                                         HttpServletRequest request) {
        List<Long> projectIds = parseIdList(payload.get("projectIds"));
        return ApiResponse.success(achievementService.linkAchievementProjects(id, projectIds, request.getRemoteAddr()));
    }

    @DeleteMapping("/{id}/projects/{projectId}")
    @RequireRole({"research_manager", "researcher"})
    public ApiResponse<Void> unlinkProject(@PathVariable Long id,
                                           @PathVariable Long projectId,
                                           HttpServletRequest request) {
        achievementService.unlinkAchievementProject(id, projectId, request.getRemoteAddr());
        return ApiResponse.success();
    }

    private List<Long> parseIdList(Object value) {
        if (!(value instanceof List<?> list)) {
            return List.of();
        }
        List<Long> ids = new ArrayList<>();
        for (Object item : list) {
            try {
                ids.add(Long.parseLong(String.valueOf(item)));
            } catch (NumberFormatException ignored) {
            }
        }
        return ids;
    }
}
