package com.yiyuankeyan.controller;

import com.yiyuankeyan.security.RequireRole;
import com.yiyuankeyan.service.EthicsService;
import com.yiyuankeyan.utils.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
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
@RequestMapping("/ethics")
public class EthicsController {

    private final EthicsService ethicsService;

    @PostMapping("/applications")
    @RequireRole({"department_head", "researcher", "ethics_committee"})
    public ApiResponse<Map<String, Object>> submitApplication(@RequestBody Map<String, Object> payload,
                                                              HttpServletRequest request) {
        return ApiResponse.success(ethicsService.submitApplication(payload, request.getRemoteAddr()));
    }

    @PostMapping("/applications/draft")
    @RequireRole({"department_head", "researcher", "ethics_committee"})
    public ApiResponse<Map<String, Object>> saveDraft(@RequestBody Map<String, Object> payload,
                                                      HttpServletRequest request) {
        return ApiResponse.success(ethicsService.saveApplicationDraft(payload, request.getRemoteAddr()));
    }

    @GetMapping("/applications")
    @RequireRole({"admin", "research_manager", "researcher", "ethics_committee"})
    public ApiResponse<Map<String, Object>> listApplications(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.success(ethicsService.listApplications(queryParams));
    }

    @GetMapping("/applications/{id}")
    @RequireRole({"admin", "research_manager", "researcher", "ethics_committee"})
    public ApiResponse<Map<String, Object>> getApplicationDetail(@PathVariable Long id) {
        return ApiResponse.success(ethicsService.getApplicationDetail(id));
    }

    @PutMapping("/applications/{id}")
    @RequireRole({"admin", "research_manager", "ethics_committee"})
    public ApiResponse<Map<String, Object>> updateApplication(@PathVariable Long id,
                                                              @RequestBody Map<String, Object> payload,
                                                              HttpServletRequest request) {
        return ApiResponse.success(ethicsService.updateApplication(id, payload, request.getRemoteAddr()));
    }

    @DeleteMapping("/applications/{id}")
    @RequireRole({"admin", "research_manager", "ethics_committee"})
    public ApiResponse<Void> deleteApplication(@PathVariable Long id, HttpServletRequest request) {
        ethicsService.deleteApplication(id, request.getRemoteAddr());
        return ApiResponse.success();
    }

    @PostMapping(value = "/applications/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @RequireRole({"department_head", "researcher", "ethics_committee"})
    public ApiResponse<Map<String, Object>> uploadApplicationFile(@RequestPart("file") MultipartFile file,
                                                                  @RequestParam(value = "type", required = false) String type,
                                                                  HttpServletRequest request) {
        return ApiResponse.success(ethicsService.uploadApplicationFile(file, type, request.getRemoteAddr()));
    }

    @GetMapping("/precheck/list")
    @RequireRole({"admin", "research_manager", "ethics_committee"})
    public ApiResponse<Map<String, Object>> getPrecheckList(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.success(ethicsService.listPrecheckApplications(queryParams));
    }

    @PostMapping("/precheck/{id}")
    @RequireRole({"admin", "research_manager", "ethics_committee"})
    public ApiResponse<Void> submitPrecheck(@PathVariable Long id,
                                            @RequestBody Map<String, Object> payload,
                                            HttpServletRequest request) {
        ethicsService.submitPrecheck(id, payload, request.getRemoteAddr());
        return ApiResponse.success();
    }

    @GetMapping("/precheck/{id}/history")
    @RequireRole({"admin", "research_manager", "ethics_committee"})
    public ApiResponse<List<Map<String, Object>>> getPrecheckHistory(@PathVariable Long id) {
        return ApiResponse.success(ethicsService.getPrecheckHistory(id));
    }

    @GetMapping("/assign/list")
    @RequireRole({"admin", "research_manager", "ethics_committee"})
    public ApiResponse<Map<String, Object>> getAssignList(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.success(ethicsService.listAssignApplications(queryParams));
    }

    @PostMapping("/assign/{id}")
    @RequireRole({"admin", "research_manager", "ethics_committee"})
    public ApiResponse<Void> assignReviewTask(@PathVariable Long id,
                                              @RequestBody Map<String, Object> payload,
                                              HttpServletRequest request) {
        ethicsService.assignReviewTask(id, payload, request.getRemoteAddr());
        return ApiResponse.success();
    }

    @PostMapping("/assign/batch")
    @RequireRole({"admin", "research_manager", "ethics_committee"})
    public ApiResponse<Map<String, Object>> batchAssignTasks(@RequestBody Map<String, Object> payload,
                                                             HttpServletRequest request) {
        return ApiResponse.success(ethicsService.batchAssignTasks(payload, request.getRemoteAddr()));
    }

    @GetMapping("/assign/workload")
    @RequireRole({"admin", "research_manager", "ethics_committee"})
    public ApiResponse<List<Map<String, Object>>> getReviewerWorkload() {
        return ApiResponse.success(ethicsService.getReviewerWorkload());
    }

    @GetMapping("/review/my-tasks")
    @RequireRole({"ethics_committee"})
    public ApiResponse<Map<String, Object>> getMyReviewTasks(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.success(ethicsService.listMyReviewTasks(queryParams));
    }

    @GetMapping("/review/tasks/{id}")
    @RequireRole({"ethics_committee"})
    public ApiResponse<Map<String, Object>> getReviewTaskDetail(@PathVariable Long id) {
        return ApiResponse.success(ethicsService.getReviewTaskDetail(id));
    }

    @PostMapping("/review/tasks/{id}/draft")
    @RequireRole({"ethics_committee"})
    public ApiResponse<Void> saveReviewDraft(@PathVariable Long id,
                                             @RequestBody Map<String, Object> payload,
                                             HttpServletRequest request) {
        ethicsService.saveReviewDraft(id, payload, request.getRemoteAddr());
        return ApiResponse.success();
    }

    @PostMapping("/review/tasks/{id}/submit")
    @RequireRole({"ethics_committee"})
    public ApiResponse<Void> submitReview(@PathVariable Long id,
                                          @RequestBody Map<String, Object> payload,
                                          HttpServletRequest request) {
        ethicsService.submitReview(id, payload, request.getRemoteAddr());
        return ApiResponse.success();
    }

    @GetMapping("/review/tasks/{id}/materials")
    @RequireRole({"ethics_committee"})
    public ResponseEntity<byte[]> downloadReviewMaterials(@PathVariable Long id) {
        byte[] data = ethicsService.downloadReviewMaterials(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''"
                        + java.net.URLEncoder.encode("ethics_review_materials_" + id + ".zip", StandardCharsets.UTF_8))
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(data);
    }

    @GetMapping("/decisions")
    @RequireRole({"admin", "research_manager", "ethics_committee"})
    public ApiResponse<Map<String, Object>> getDecisionList(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.success(ethicsService.listDecisions(queryParams));
    }

    @GetMapping("/decisions/{id}")
    @RequireRole({"admin", "research_manager", "ethics_committee"})
    public ApiResponse<Map<String, Object>> getDecisionDetail(@PathVariable Long id) {
        return ApiResponse.success(ethicsService.getDecisionDetail(id));
    }

    @PostMapping("/decisions/{id}")
    @RequireRole({"ethics_committee"})
    public ApiResponse<Void> makeDecision(@PathVariable Long id,
                                          @RequestBody Map<String, Object> payload,
                                          HttpServletRequest request) {
        ethicsService.makeDecision(id, payload, request.getRemoteAddr());
        return ApiResponse.success();
    }

    @GetMapping("/decisions/{id}/opinions")
    @RequireRole({"admin", "research_manager", "ethics_committee"})
    public ApiResponse<List<Map<String, Object>>> getReviewOpinionsSummary(@PathVariable Long id) {
        return ApiResponse.success(ethicsService.getReviewOpinionsSummary(id));
    }

    @GetMapping("/decisions/stats")
    @RequireRole({"admin", "research_manager", "ethics_committee"})
    public ApiResponse<Map<String, Object>> getDecisionStats() {
        return ApiResponse.success(ethicsService.getDecisionStats());
    }

    @GetMapping("/certificates")
    @RequireRole({"admin", "research_manager", "ethics_committee"})
    public ApiResponse<Map<String, Object>> getCertificateList(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.success(ethicsService.listCertificates(queryParams));
    }

    @GetMapping("/certificates/{id}")
    @RequireRole({"admin", "research_manager", "ethics_committee"})
    public ApiResponse<Map<String, Object>> getCertificateDetail(@PathVariable Long id) {
        return ApiResponse.success(ethicsService.getCertificateDetail(id));
    }

    @PostMapping("/certificates/generate/{id}")
    @RequireRole({"admin", "research_manager", "ethics_committee"})
    public ApiResponse<Map<String, Object>> generateCertificate(@PathVariable Long id,
                                                                @RequestBody(required = false) Map<String, Object> payload,
                                                                HttpServletRequest request) {
        return ApiResponse.success(ethicsService.generateCertificate(id, payload == null ? Map.of() : payload,
                request.getRemoteAddr()));
    }

    @GetMapping("/certificates/{id}/download")
    @RequireRole({"admin", "research_manager", "ethics_committee"})
    public ResponseEntity<byte[]> downloadCertificate(@PathVariable Long id) {
        byte[] data = ethicsService.downloadCertificate(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''"
                        + java.net.URLEncoder.encode("ethics_certificate_" + id + ".txt", StandardCharsets.UTF_8))
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(data);
    }

    @GetMapping("/certificates/{id}/print")
    @RequireRole({"admin", "research_manager", "ethics_committee"})
    public ResponseEntity<byte[]> printCertificate(@PathVariable Long id) {
        byte[] data = ethicsService.printCertificate(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''"
                        + java.net.URLEncoder.encode("ethics_certificate_print_" + id + ".txt", StandardCharsets.UTF_8))
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(data);
    }

    @PostMapping("/certificates/{id}/revoke")
    @RequireRole({"admin", "research_manager", "ethics_committee"})
    public ApiResponse<Void> revokeCertificate(@PathVariable Long id,
                                               @RequestBody Map<String, Object> payload,
                                               HttpServletRequest request) {
        ethicsService.revokeCertificate(id, payload, request.getRemoteAddr());
        return ApiResponse.success();
    }

    @PostMapping("/certificates/batch-export")
    @RequireRole({"admin", "research_manager", "ethics_committee"})
    public ResponseEntity<byte[]> batchExportCertificates(@RequestBody Map<String, Object> payload) {
        byte[] data = ethicsService.batchExportCertificates(parseIdList(payload.get("ids")));
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''"
                        + java.net.URLEncoder.encode("ethics_certificates_export.csv", StandardCharsets.UTF_8))
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(data);
    }

    @GetMapping("/certificates/stats")
    @RequireRole({"admin", "research_manager", "ethics_committee"})
    public ApiResponse<Map<String, Object>> getCertificateStats() {
        return ApiResponse.success(ethicsService.getCertificateStats());
    }

    @GetMapping("/committee/members")
    @RequireRole({"admin", "ethics_committee"})
    public ApiResponse<Map<String, Object>> getCommitteeMembers(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.success(ethicsService.listCommitteeMembers(queryParams));
    }

    @GetMapping("/committee/members/{id}")
    @RequireRole({"admin", "ethics_committee"})
    public ApiResponse<Map<String, Object>> getMemberDetail(@PathVariable Long id) {
        return ApiResponse.success(ethicsService.getCommitteeMemberDetail(id));
    }

    @PutMapping("/committee/members/{id}/role")
    @RequireRole({"admin", "ethics_committee"})
    public ApiResponse<Void> changeMemberRole(@PathVariable Long id,
                                              @RequestBody Map<String, Object> payload,
                                              HttpServletRequest request) {
        ethicsService.changeMemberRole(id, payload, request.getRemoteAddr());
        return ApiResponse.success();
    }

    @PostMapping("/committee/members")
    @RequireRole({"admin", "ethics_committee"})
    public ApiResponse<Map<String, Object>> addMember(@RequestBody Map<String, Object> payload,
                                                       HttpServletRequest request) {
        return ApiResponse.success(ethicsService.addMember(payload, request.getRemoteAddr()));
    }

    @DeleteMapping("/committee/members/{id}")
    @RequireRole({"admin", "ethics_committee"})
    public ApiResponse<Void> deleteMember(@PathVariable Long id, HttpServletRequest request) {
        ethicsService.deleteMember(id, request.getRemoteAddr());
        return ApiResponse.success();
    }

    @PutMapping("/committee/members/{id}")
    @RequireRole({"admin", "ethics_committee"})
    public ApiResponse<Map<String, Object>> updateMember(@PathVariable Long id,
                                                         @RequestBody Map<String, Object> payload,
                                                         HttpServletRequest request) {
        return ApiResponse.success(ethicsService.updateMember(id, payload, request.getRemoteAddr()));
    }

    @GetMapping("/committee/members/export")
    @RequireRole({"admin", "ethics_committee"})
    public ResponseEntity<byte[]> exportMemberList() {
        byte[] data = ethicsService.exportMemberList();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''"
                        + java.net.URLEncoder.encode("ethics_committee_members.csv", StandardCharsets.UTF_8))
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(data);
    }

    @GetMapping("/committee/stats")
    @RequireRole({"admin", "ethics_committee"})
    public ApiResponse<Map<String, Object>> getCommitteeStats() {
        return ApiResponse.success(ethicsService.getCommitteeStats());
    }

    @GetMapping("/archives")
    @RequireRole({"admin", "research_manager", "ethics_committee"})
    public ApiResponse<Map<String, Object>> getArchiveList(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.success(ethicsService.listArchives(queryParams));
    }

    @GetMapping("/archives/{id}")
    @RequireRole({"admin", "research_manager", "ethics_committee"})
    public ApiResponse<Map<String, Object>> getArchiveDetail(@PathVariable Long id) {
        return ApiResponse.success(ethicsService.getArchiveDetail(id));
    }

    @PostMapping("/archives/{id}")
    @RequireRole({"admin", "research_manager", "ethics_committee"})
    public ApiResponse<Void> archiveProject(@PathVariable Long id,
                                            @RequestBody(required = false) Map<String, Object> payload,
                                            HttpServletRequest request) {
        ethicsService.archiveProject(id, payload == null ? Map.of() : payload, request.getRemoteAddr());
        return ApiResponse.success();
    }

    @GetMapping("/archives/{id}/download")
    @RequireRole({"admin", "research_manager", "ethics_committee"})
    public ResponseEntity<byte[]> downloadArchive(@PathVariable Long id) {
        byte[] data = ethicsService.downloadArchive(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''"
                        + java.net.URLEncoder.encode("ethics_archive_" + id + ".zip", StandardCharsets.UTF_8))
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(data);
    }

    @PostMapping("/archives/batch-export")
    @RequireRole({"admin", "research_manager", "ethics_committee"})
    public ResponseEntity<byte[]> batchExportArchives(@RequestBody Map<String, Object> payload) {
        byte[] data = ethicsService.batchExportArchives(parseIdList(payload.get("ids")));
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''"
                        + java.net.URLEncoder.encode("ethics_archives_export.zip", StandardCharsets.UTF_8))
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(data);
    }

    @GetMapping("/archives/stats")
    @RequireRole({"admin", "research_manager", "ethics_committee"})
    public ApiResponse<Map<String, Object>> getArchiveStats() {
        return ApiResponse.success(ethicsService.getArchiveStats());
    }

    @GetMapping("/stats")
    @RequireRole({"admin", "research_manager", "ethics_committee"})
    public ApiResponse<Map<String, Object>> getEthicsStats(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.success(ethicsService.getEthicsStats(queryParams));
    }

    @GetMapping("/stats/trend")
    @RequireRole({"admin", "research_manager", "ethics_committee"})
    public ApiResponse<Map<String, Object>> getReviewTrend(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.success(ethicsService.getReviewTrend(queryParams));
    }

    @GetMapping("/stats/type-distribution")
    @RequireRole({"admin", "research_manager", "ethics_committee"})
    public ApiResponse<List<Map<String, Object>>> getReviewTypeDistribution() {
        return ApiResponse.success(ethicsService.getReviewTypeDistribution());
    }

    @GetMapping("/stats/result-distribution")
    @RequireRole({"admin", "research_manager", "ethics_committee"})
    public ApiResponse<List<Map<String, Object>>> getReviewResultDistribution() {
        return ApiResponse.success(ethicsService.getReviewResultDistribution());
    }

    @GetMapping("/stats/department")
    @RequireRole({"admin", "research_manager", "ethics_committee"})
    public ApiResponse<List<Map<String, Object>>> getDepartmentStats() {
        return ApiResponse.success(ethicsService.getDepartmentStats());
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
