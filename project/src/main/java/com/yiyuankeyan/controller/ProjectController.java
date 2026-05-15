package com.yiyuankeyan.controller;

import com.yiyuankeyan.security.RequireRole;
import com.yiyuankeyan.service.ProjectService;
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
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/project")
public class ProjectController {

    private final ProjectService projectService;

    @GetMapping("/list")
    @RequireRole({"admin", "research_manager", "department_head", "researcher"})
    public ApiResponse<Map<String, Object>> list(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.success(projectService.listProjects(queryParams));
    }

    @GetMapping("/{id}")
    @RequireRole({"admin", "research_manager", "department_head", "researcher"})
    public ApiResponse<Map<String, Object>> detail(@PathVariable Long id) {
        return ApiResponse.success(projectService.getProjectDetail(id));
    }

    @GetMapping("/{id}/gate-status")
    @RequireRole({"admin", "research_manager", "department_head", "researcher"})
    public ApiResponse<Map<String, Object>> gateStatus(@PathVariable Long id) {
        return ApiResponse.success(projectService.getProjectGateStatus(id));
    }

    @PostMapping("/create")
    @RequireRole({"department_head", "researcher"})
    public ApiResponse<Map<String, Object>> create(@RequestBody Map<String, Object> payload, HttpServletRequest request) {
        return ApiResponse.success(projectService.createProject(payload, request.getRemoteAddr()));
    }

    @PutMapping("/{id}")
    @RequireRole({"department_head", "researcher"})
    public ApiResponse<Map<String, Object>> update(@PathVariable Long id,
                                                    @RequestBody Map<String, Object> payload,
                                                    HttpServletRequest request) {
        return ApiResponse.success(projectService.updateProject(id, payload, request.getRemoteAddr()));
    }

    @DeleteMapping("/{id}")
    @RequireRole({"admin", "research_manager"})
    public ApiResponse<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        projectService.deleteProject(id, request.getRemoteAddr());
        return ApiResponse.success();
    }

    @PostMapping("/draft")
    @RequireRole({"department_head", "researcher"})
    public ApiResponse<Map<String, Object>> saveDraft(@RequestBody Map<String, Object> payload, HttpServletRequest request) {
        return ApiResponse.success(projectService.saveProjectDraft(payload, request.getRemoteAddr()));
    }

    @DeleteMapping("/draft/{id}")
    @RequireRole({"department_head", "researcher"})
    public ApiResponse<Void> deleteDraft(@PathVariable Long id, HttpServletRequest request) {
        projectService.deleteProjectDraft(id, request.getRemoteAddr());
        return ApiResponse.success();
    }

    @PostMapping("/{id}/submit")
    @RequireRole({"department_head", "researcher"})
    public ApiResponse<Void> submit(@PathVariable Long id, HttpServletRequest request) {
        projectService.submitProject(id, request.getRemoteAddr());
        return ApiResponse.success();
    }

    @PostMapping("/{id}/review")
    @RequireRole({"research_manager", "department_head"})
    public ApiResponse<Void> review(@PathVariable Long id,
                                    @RequestBody Map<String, Object> payload,
                                    HttpServletRequest request) {
        projectService.reviewProject(id, payload, request.getRemoteAddr());
        return ApiResponse.success();
    }

    @GetMapping("/{id}/review-history")
    @RequireRole({"admin", "research_manager", "department_head", "researcher"})
    public ApiResponse<List<Map<String, Object>>> reviewHistory(@PathVariable Long id) {
        return ApiResponse.success(projectService.getProjectReviewHistory(id));
    }

    @PostMapping("/change/create")
    @RequireRole({"department_head", "researcher"})
    public ApiResponse<Map<String, Object>> createChange(@RequestBody Map<String, Object> payload, HttpServletRequest request) {
        return ApiResponse.success(projectService.createProjectChange(payload, request.getRemoteAddr()));
    }

    @GetMapping("/{projectId}/changes")
    @RequireRole({"admin", "research_manager", "department_head", "researcher"})
    public ApiResponse<List<Map<String, Object>>> changeList(@PathVariable Long projectId) {
        return ApiResponse.success(projectService.getProjectChangeList(projectId));
    }

    @GetMapping("/change/{id}")
    @RequireRole({"admin", "research_manager", "department_head", "researcher"})
    public ApiResponse<Map<String, Object>> changeDetail(@PathVariable Long id) {
        return ApiResponse.success(projectService.getProjectChangeDetail(id));
    }

    @PostMapping("/change/{id}/review")
    @RequireRole({"research_manager", "department_head"})
    public ApiResponse<Void> reviewChange(@PathVariable Long id,
                                          @RequestBody Map<String, Object> payload,
                                          HttpServletRequest request) {
        projectService.reviewProjectChange(id, payload, request.getRemoteAddr());
        return ApiResponse.success();
    }

    @GetMapping("/change/list")
    @RequireRole({"research_manager", "department_head"})
    public ApiResponse<Map<String, Object>> changeApprovalList(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.success(projectService.listProjectChangeApprovals(queryParams));
    }

    @PostMapping("/midterm/create")
    @RequireRole({"department_head", "researcher"})
    public ApiResponse<Map<String, Object>> createMidterm(@RequestBody Map<String, Object> payload, HttpServletRequest request) {
        return ApiResponse.success(projectService.createMidtermCheck(payload, request.getRemoteAddr()));
    }

    @GetMapping("/{projectId}/midterm")
    @RequireRole({"admin", "research_manager", "department_head", "researcher"})
    public ApiResponse<List<Map<String, Object>>> midtermList(@PathVariable Long projectId) {
        return ApiResponse.success(projectService.getMidtermCheckList(projectId));
    }

    @GetMapping("/midterm/{id}")
    @RequireRole({"admin", "research_manager", "department_head", "researcher"})
    public ApiResponse<Map<String, Object>> midtermDetail(@PathVariable Long id) {
        return ApiResponse.success(projectService.getMidtermCheckDetail(id));
    }

    @PostMapping("/midterm/{id}/review")
    @RequireRole({"research_manager", "department_head"})
    public ApiResponse<Void> reviewMidterm(@PathVariable Long id,
                                           @RequestBody Map<String, Object> payload,
                                           HttpServletRequest request) {
        projectService.reviewMidtermCheck(id, payload, request.getRemoteAddr());
        return ApiResponse.success();
    }

    @GetMapping("/midterm/list")
    @RequireRole({"research_manager", "department_head"})
    public ApiResponse<Map<String, Object>> midtermAll(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.success(projectService.listMidtermChecks(queryParams));
    }

    @PostMapping("/finish/create")
    @RequireRole({"department_head", "researcher"})
    public ApiResponse<Map<String, Object>> createFinish(@RequestBody Map<String, Object> payload, HttpServletRequest request) {
        return ApiResponse.success(projectService.createProjectFinish(payload, request.getRemoteAddr()));
    }

    @GetMapping("/finish/{id}")
    @RequireRole({"admin", "research_manager", "department_head", "researcher"})
    public ApiResponse<Map<String, Object>> finishDetail(@PathVariable Long id) {
        return ApiResponse.success(projectService.getProjectFinishDetail(id));
    }

    @PostMapping("/finish/{id}/review")
    @RequireRole({"research_manager", "department_head"})
    public ApiResponse<Void> reviewFinish(@PathVariable Long id,
                                          @RequestBody Map<String, Object> payload,
                                          HttpServletRequest request) {
        projectService.reviewProjectFinish(id, payload, request.getRemoteAddr());
        return ApiResponse.success();
    }

    @GetMapping("/finish/list")
    @RequireRole({"research_manager", "department_head"})
    public ApiResponse<Map<String, Object>> finishList(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.success(projectService.listProjectFinish(queryParams));
    }

    @PostMapping("/{id}/terminate")
    @RequireRole({"admin", "research_manager"})
    public ApiResponse<Void> terminate(@PathVariable Long id,
                                       @RequestBody(required = false) Map<String, Object> payload,
                                       HttpServletRequest request) {
        projectService.terminateProject(id, payload, request.getRemoteAddr());
        return ApiResponse.success();
    }

    @GetMapping("/{projectId}/reports")
    @RequireRole({"admin", "research_manager", "department_head", "researcher"})
    public ApiResponse<List<Map<String, Object>>> reportList(@PathVariable Long projectId) {
        return ApiResponse.success(projectService.getProjectReports(projectId));
    }

    @PostMapping("/report/create")
    @RequireRole({"researcher"})
    public ApiResponse<Map<String, Object>> createReport(@RequestBody Map<String, Object> payload, HttpServletRequest request) {
        return ApiResponse.success(projectService.createProjectReport(payload, request.getRemoteAddr()));
    }

    @GetMapping("/report/{id}")
    @RequireRole({"admin", "research_manager", "department_head", "researcher"})
    public ApiResponse<Map<String, Object>> reportDetail(@PathVariable Long id) {
        return ApiResponse.success(projectService.getProjectReportDetail(id));
    }

    @PutMapping("/report/{id}")
    @RequireRole({"researcher"})
    public ApiResponse<Map<String, Object>> updateReport(@PathVariable Long id,
                                                          @RequestBody Map<String, Object> payload,
                                                          HttpServletRequest request) {
        return ApiResponse.success(projectService.updateProjectReport(id, payload, request.getRemoteAddr()));
    }

    @PostMapping("/report/{id}/submit")
    @RequireRole({"researcher"})
    public ApiResponse<Void> submitReport(@PathVariable Long id, HttpServletRequest request) {
        projectService.submitProjectReport(id, request.getRemoteAddr());
        return ApiResponse.success();
    }

    @GetMapping("/report/review/list")
    @RequireRole({"research_manager", "department_head"})
    public ApiResponse<Map<String, Object>> reportReviewList(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.success(projectService.listProjectReportReview(queryParams));
    }

    @PostMapping("/report/{id}/review")
    @RequireRole({"research_manager", "department_head"})
    public ApiResponse<Void> reviewReport(@PathVariable Long id,
                                          @RequestBody Map<String, Object> payload,
                                          HttpServletRequest request) {
        projectService.reviewProjectReport(id, payload, request.getRemoteAddr());
        return ApiResponse.success();
    }

    @GetMapping("/{projectId}/documents")
    @RequireRole({"admin", "research_manager", "department_head", "researcher"})
    public ApiResponse<List<Map<String, Object>>> documentList(@PathVariable Long projectId) {
        return ApiResponse.success(projectService.getProjectDocuments(projectId));
    }

    @PostMapping(value = "/document/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @RequireRole({"admin", "research_manager", "department_head", "researcher"})
    public ApiResponse<Map<String, Object>> uploadDocument(@RequestPart("file") MultipartFile file,
                                                            @RequestParam("projectId") Long projectId,
                                                            @RequestParam(value = "type", required = false) String type,
                                                            HttpServletRequest request) {
        return ApiResponse.success(projectService.uploadProjectDocument(file, projectId, type, request.getRemoteAddr()));
    }

    @DeleteMapping("/document/{id}")
    @RequireRole({"admin", "research_manager", "department_head", "researcher"})
    public ApiResponse<Void> deleteDocument(@PathVariable Long id, HttpServletRequest request) {
        projectService.deleteProjectDocument(id, request.getRemoteAddr());
        return ApiResponse.success();
    }

    @GetMapping("/document/{id}/download")
    @RequireRole({"admin", "research_manager", "department_head", "researcher"})
    public ResponseEntity<Resource> downloadDocument(@PathVariable Long id) {
        Resource resource = projectService.downloadProjectDocument(id);
        String filename = resource.getFilename() == null ? "document" : resource.getFilename();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + java.net.URLEncoder.encode(filename, StandardCharsets.UTF_8))
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }

    @GetMapping("/statistics")
    @RequireRole({"admin", "research_manager", "department_head", "researcher"})
    public ApiResponse<Map<String, Object>> statistics(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.success(projectService.getProjectStatistics(queryParams));
    }

    @GetMapping("/export")
    @RequireRole({"admin", "research_manager", "department_head", "researcher"})
    public ApiResponse<List<Map<String, Object>>> export(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.success(projectService.exportProjectList(queryParams));
    }

    @GetMapping("/types")
    @RequireRole({"admin", "research_manager", "department_head", "researcher"})
    public ApiResponse<List<Map<String, Object>>> types() {
        return ApiResponse.success(projectService.getProjectTypes());
    }

    @GetMapping("/levels")
    @RequireRole({"admin", "research_manager", "department_head", "researcher"})
    public ApiResponse<List<Map<String, Object>>> levels() {
        return ApiResponse.success(projectService.getProjectLevels());
    }

    @GetMapping("/user/list")
    @RequireRole({"admin", "research_manager", "department_head", "researcher"})
    public ApiResponse<Map<String, Object>> userList(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.success(projectService.listProjectUsers(queryParams));
    }

    @GetMapping("/departments")
    public ApiResponse<List<Map<String, Object>>> departments() {
        return ApiResponse.success(projectService.getDepartmentList());
    }

    @GetMapping("/{projectId}/members")
    @RequireRole({"admin", "research_manager", "department_head", "researcher"})
    public ApiResponse<List<Map<String, Object>>> members(@PathVariable Long projectId) {
        return ApiResponse.success(projectService.getProjectMembers(projectId));
    }

    @PostMapping("/{projectId}/member")
    @RequireRole({"admin", "department_head", "researcher"})
    public ApiResponse<Map<String, Object>> addMember(@PathVariable Long projectId,
                                                       @RequestBody Map<String, Object> payload,
                                                       HttpServletRequest request) {
        return ApiResponse.success(projectService.addProjectMember(projectId, payload, request.getRemoteAddr()));
    }

    @DeleteMapping("/{projectId}/member/{memberId}")
    @RequireRole({"admin", "department_head", "researcher"})
    public ApiResponse<Void> removeMember(@PathVariable Long projectId,
                                          @PathVariable Long memberId,
                                          HttpServletRequest request) {
        projectService.removeProjectMember(projectId, memberId, request.getRemoteAddr());
        return ApiResponse.success();
    }

    @GetMapping("/{projectId}/timeline")
    @RequireRole({"admin", "research_manager", "department_head", "researcher"})
    public ApiResponse<List<Map<String, Object>>> timeline(@PathVariable Long projectId) {
        return ApiResponse.success(projectService.getProjectTimeline(projectId));
    }

    @GetMapping("/pending-review")
    @RequireRole({"research_manager", "department_head"})
    public ApiResponse<Map<String, Object>> pendingReview(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.success(projectService.listPendingReview(queryParams));
    }

    @PostMapping("/batch-review")
    @RequireRole({"research_manager", "department_head"})
    public ApiResponse<Void> batchReview(@RequestBody Map<String, Object> payload, HttpServletRequest request) {
        projectService.batchReviewProjects(payload, request.getRemoteAddr());
        return ApiResponse.success();
    }

    @GetMapping("/review/list")
    @RequireRole({"research_manager", "department_head"})
    public ApiResponse<Map<String, Object>> reviewList(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.success(projectService.listProjectReview(queryParams));
    }

    @GetMapping("/archive/list")
    @RequireRole({"admin", "research_manager", "department_head", "researcher"})
    public ApiResponse<Map<String, Object>> archiveList(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.success(projectService.getProjectArchiveList(queryParams));
    }

    @GetMapping("/process-engine/nodes")
    @RequireRole({"research_manager", "department_head"})
    public ApiResponse<Map<String, Object>> processEngineNodes(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.success(projectService.getProcessEngineNodes(queryParams));
    }

    @GetMapping("/process-engine/tasks")
    @RequireRole({"research_manager", "department_head"})
    public ApiResponse<Map<String, Object>> processEngineTasks(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.success(projectService.listProcessEngineTasks(queryParams));
    }

    @PostMapping("/{id}/archive")
    @RequireRole({"admin", "research_manager", "department_head", "researcher"})
    public ApiResponse<Void> archive(@PathVariable Long id, HttpServletRequest request) {
        projectService.archiveProject(id, request.getRemoteAddr());
        return ApiResponse.success();
    }

    @PostMapping("/batch-archive")
    @RequireRole({"admin", "research_manager", "department_head", "researcher"})
    public ApiResponse<Void> batchArchive(@RequestBody Map<String, Object> payload, HttpServletRequest request) {
        Object idsObj = payload.get("ids");
        List<Long> ids = idsObj instanceof List<?> list ? list.stream()
                .map(item -> {
                    try {
                        return Long.parseLong(String.valueOf(item));
                    } catch (NumberFormatException ex) {
                        return null;
                    }
                })
                .filter(java.util.Objects::nonNull)
                .toList() : List.of();
        projectService.batchArchiveProjects(ids, request.getRemoteAddr());
        return ApiResponse.success();
    }

    @GetMapping("/{id}/archive/download")
    @RequireRole({"admin", "research_manager", "department_head", "researcher"})
    public ResponseEntity<byte[]> downloadArchive(@PathVariable Long id) {
        byte[] data = projectService.downloadProjectArchive(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''project_archive_" + id + ".txt")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(data);
    }

    @GetMapping("/progress/list")
    @RequireRole({"admin", "research_manager", "department_head", "researcher"})
    public ApiResponse<Map<String, Object>> progressList(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.success(projectService.getProgressMonitorList(queryParams));
    }

    @GetMapping("/progress/stats")
    @RequireRole({"admin", "research_manager", "department_head", "researcher"})
    public ApiResponse<Map<String, Object>> progressStats() {
        return ApiResponse.success(projectService.getProgressStats());
    }

    @PostMapping("/{id}/remind")
    @RequireRole({"admin", "research_manager", "researcher", "department_head"})
    public ApiResponse<Map<String, Object>> remind(@PathVariable Long id, HttpServletRequest request) {
        Map<String, Object> result = projectService.sendRemindNotice(id, request.getRemoteAddr());
        return ApiResponse.success(result);
    }

    @GetMapping("/progress/export")
    @RequireRole({"admin", "research_manager", "department_head", "researcher"})
    public ResponseEntity<byte[]> exportProgress(@RequestParam Map<String, String> queryParams) {
        byte[] data = projectService.exportProgressMonitor(queryParams);
        String filename = "progress_monitor_" + java.time.LocalDate.now() + ".xlsx";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename*=UTF-8''" + java.net.URLEncoder.encode(filename, StandardCharsets.UTF_8))
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(data);
    }

    @GetMapping("/archive/export")
    @RequireRole({"admin", "research_manager", "department_head", "researcher"})
    public ResponseEntity<byte[]> exportArchive(@RequestParam Map<String, String> queryParams) {
        byte[] data = projectService.exportProjectArchive(queryParams);
        String filename = "project_archive_" + java.time.LocalDate.now() + ".xlsx";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename*=UTF-8''" + java.net.URLEncoder.encode(filename, StandardCharsets.UTF_8))
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(data);
    }
}
