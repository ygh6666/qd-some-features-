package com.yiyuankeyan.controller;

import com.yiyuankeyan.security.RequireRole;
import com.yiyuankeyan.service.FundService;
import com.yiyuankeyan.utils.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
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
@RequestMapping("/fund")
public class FundController {

    private final FundService fundService;

    @GetMapping("/overview")
    @RequireRole({"admin", "research_manager", "finance_staff", "department_head", "researcher"})
    public ApiResponse<Map<String, Object>> overview(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.success(fundService.getFundOverview(queryParams));
    }

    @GetMapping("/trend")
    @RequireRole({"admin", "research_manager", "finance_staff", "department_head", "researcher"})
    public ApiResponse<Map<String, Object>> trend(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.success(fundService.getFundTrend(queryParams));
    }

    @GetMapping("/by-department")
    @RequireRole({"admin", "research_manager", "finance_staff", "department_head", "researcher"})
    public ApiResponse<List<Map<String, Object>>> byDepartment(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.success(fundService.getFundByDepartment(queryParams));
    }

    @GetMapping("/by-project-type")
    @RequireRole({"admin", "research_manager", "finance_staff", "department_head", "researcher"})
    public ApiResponse<List<Map<String, Object>>> byProjectType(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.success(fundService.getFundByProjectType(queryParams));
    }

    @GetMapping("/by-project-level")
    @RequireRole({"admin", "research_manager", "finance_staff", "department_head", "researcher"})
    public ApiResponse<List<Map<String, Object>>> byProjectLevel(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.success(fundService.getFundByProjectLevel(queryParams));
    }

    @GetMapping("/budget/list")
    @RequireRole({"admin", "research_manager", "finance_staff", "department_head", "researcher"})
    public ApiResponse<Map<String, Object>> budgetList(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.success(fundService.listBudget(queryParams));
    }

    @GetMapping("/budget/review/list")
    @RequireRole({"finance_staff", "department_head"})
    public ApiResponse<Map<String, Object>> budgetReviewList(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.success(fundService.listBudgetReview(queryParams));
    }

    @GetMapping("/budget/{id}")
    @RequireRole({"admin", "research_manager", "finance_staff", "department_head", "researcher"})
    public ApiResponse<Map<String, Object>> budgetDetail(@PathVariable Long id) {
        return ApiResponse.success(fundService.getBudgetDetail(id));
    }

    @GetMapping("/budget/review/{id}")
    @RequireRole({"finance_staff", "department_head"})
    public ApiResponse<Map<String, Object>> budgetReviewDetail(@PathVariable Long id) {
        return ApiResponse.success(fundService.getBudgetReviewDetail(id));
    }

    @PostMapping("/budget/create")
    @RequireRole({"department_head", "researcher"})
    public ApiResponse<Map<String, Object>> createBudget(@RequestBody Map<String, Object> payload, HttpServletRequest request) {
        return ApiResponse.success(fundService.createBudget(payload, request.getRemoteAddr()));
    }

    @PutMapping("/budget/{id}")
    @RequireRole({"department_head", "researcher"})
    public ApiResponse<Map<String, Object>> updateBudget(@PathVariable Long id,
                                                         @RequestBody Map<String, Object> payload,
                                                         HttpServletRequest request) {
        return ApiResponse.success(fundService.updateBudget(id, payload, request.getRemoteAddr()));
    }

    @DeleteMapping("/budget/{id}")
    @RequireRole({"admin", "research_manager", "finance_staff"})
    public ApiResponse<Void> deleteBudget(@PathVariable Long id, HttpServletRequest request) {
        fundService.deleteBudget(id, request.getRemoteAddr());
        return ApiResponse.success();
    }

    @PostMapping("/budget/{id}/submit")
    @RequireRole({"department_head", "researcher"})
    public ApiResponse<Void> submitBudget(@PathVariable Long id, HttpServletRequest request) {
        fundService.submitBudget(id, request.getRemoteAddr());
        return ApiResponse.success();
    }

    @PostMapping("/budget/{id}/review")
    @RequireRole({"finance_staff", "department_head"})
    public ApiResponse<Void> reviewBudget(@PathVariable Long id,
                                          @RequestBody Map<String, Object> payload,
                                          HttpServletRequest request) {
        fundService.reviewBudget(id, payload, request.getRemoteAddr());
        return ApiResponse.success();
    }

    @PostMapping("/budget/review/{id}")
    @RequireRole({"finance_staff", "department_head"})
    public ApiResponse<Void> submitBudgetReview(@PathVariable Long id,
                                                @RequestBody Map<String, Object> payload,
                                                HttpServletRequest request) {
        fundService.submitBudgetReview(id, payload, request.getRemoteAddr());
        return ApiResponse.success();
    }

    @GetMapping("/budget/{budgetId}/items")
    @RequireRole({"admin", "research_manager", "finance_staff", "department_head", "researcher"})
    public ApiResponse<List<Map<String, Object>>> budgetItems(@PathVariable Long budgetId) {
        return ApiResponse.success(fundService.getBudgetItems(budgetId));
    }

    @PostMapping("/budget/adjustment")
    @RequireRole({"department_head", "researcher"})
    public ApiResponse<Map<String, Object>> applyAdjustment(@RequestBody Map<String, Object> payload, HttpServletRequest request) {
        return ApiResponse.success(fundService.applyBudgetAdjustment(payload, request.getRemoteAddr()));
    }

    @GetMapping("/budget/{budgetId}/adjustments")
    @RequireRole({"admin", "research_manager", "finance_staff", "department_head", "researcher"})
    public ApiResponse<List<Map<String, Object>>> budgetAdjustments(@PathVariable Long budgetId) {
        return ApiResponse.success(fundService.getBudgetAdjustments(budgetId));
    }

    @GetMapping("/arrival/list")
    @RequireRole({"admin", "research_manager", "finance_staff", "department_head", "researcher"})
    public ApiResponse<Map<String, Object>> arrivalList(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.success(fundService.listArrival(queryParams));
    }

    @GetMapping("/arrival/{id}")
    @RequireRole({"admin", "research_manager", "finance_staff", "department_head", "researcher"})
    public ApiResponse<Map<String, Object>> arrivalDetail(@PathVariable Long id) {
        return ApiResponse.success(fundService.getArrivalDetail(id));
    }

    @PostMapping("/arrival/create")
    @RequireRole({"finance_staff", "researcher"})
    public ApiResponse<Map<String, Object>> createArrival(@RequestBody Map<String, Object> payload, HttpServletRequest request) {
        return ApiResponse.success(fundService.createArrival(payload, request.getRemoteAddr()));
    }

    @PutMapping("/arrival/{id}")
    @RequireRole({"finance_staff", "researcher"})
    public ApiResponse<Map<String, Object>> updateArrival(@PathVariable Long id,
                                                          @RequestBody Map<String, Object> payload,
                                                          HttpServletRequest request) {
        return ApiResponse.success(fundService.updateArrival(id, payload, request.getRemoteAddr()));
    }

    @DeleteMapping("/arrival/{id}")
    @RequireRole({"admin", "research_manager", "finance_staff"})
    public ApiResponse<Void> deleteArrival(@PathVariable Long id, HttpServletRequest request) {
        fundService.deleteArrival(id, request.getRemoteAddr());
        return ApiResponse.success();
    }

    @PostMapping("/arrival/{id}/confirm")
    @RequireRole({"admin", "research_manager", "finance_staff"})
    public ApiResponse<Void> confirmArrival(@PathVariable Long id,
                                            @RequestBody(required = false) Map<String, Object> payload,
                                            HttpServletRequest request) {
        fundService.confirmArrival(id, payload == null ? Map.of() : payload, request.getRemoteAddr());
        return ApiResponse.success();
    }

    @GetMapping("/arrival/project/{projectId}")
    @RequireRole({"admin", "research_manager", "finance_staff", "department_head", "researcher"})
    public ApiResponse<List<Map<String, Object>>> projectArrivals(@PathVariable Long projectId) {
        return ApiResponse.success(fundService.getProjectArrivals(projectId));
    }

    @GetMapping("/reimbursement/list")
    @RequireRole({"admin", "research_manager", "finance_staff", "department_head", "researcher"})
    public ApiResponse<Map<String, Object>> reimbursementList(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.success(fundService.listReimbursement(queryParams));
    }

    @GetMapping("/reimbursement/{id}")
    @RequireRole({"admin", "research_manager", "finance_staff", "department_head", "researcher"})
    public ApiResponse<Map<String, Object>> reimbursementDetail(@PathVariable Long id) {
        return ApiResponse.success(fundService.getReimbursementDetail(id));
    }

    @PostMapping("/reimbursement/create")
    @RequireRole({"researcher"})
    public ApiResponse<Map<String, Object>> createReimbursement(@RequestBody Map<String, Object> payload,
                                                                HttpServletRequest request) {
        return ApiResponse.success(fundService.createReimbursement(payload, request.getRemoteAddr()));
    }

    @PutMapping("/reimbursement/{id}")
    @RequireRole({"researcher"})
    public ApiResponse<Map<String, Object>> updateReimbursement(@PathVariable Long id,
                                                                @RequestBody Map<String, Object> payload,
                                                                HttpServletRequest request) {
        return ApiResponse.success(fundService.updateReimbursement(id, payload, request.getRemoteAddr()));
    }

    @DeleteMapping("/reimbursement/{id}")
    @RequireRole({"admin", "research_manager", "finance_staff", "researcher"})
    public ApiResponse<Void> deleteReimbursement(@PathVariable Long id, HttpServletRequest request) {
        fundService.deleteReimbursement(id, request.getRemoteAddr());
        return ApiResponse.success();
    }

    @PostMapping("/reimbursement/{id}/submit")
    @RequireRole({"researcher"})
    public ApiResponse<Void> submitReimbursement(@PathVariable Long id, HttpServletRequest request) {
        fundService.submitReimbursement(id, request.getRemoteAddr());
        return ApiResponse.success();
    }

    @PostMapping("/reimbursement/{id}/review")
    @RequireRole({"finance_staff", "department_head"})
    public ApiResponse<Void> reviewReimbursement(@PathVariable Long id,
                                                 @RequestBody Map<String, Object> payload,
                                                 HttpServletRequest request) {
        fundService.reviewReimbursement(id, payload, request.getRemoteAddr());
        return ApiResponse.success();
    }

    @GetMapping("/reimbursement/pending")
    @RequireRole({"finance_staff", "department_head"})
    public ApiResponse<Map<String, Object>> pendingReimbursements(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.success(fundService.listPendingReimbursements(queryParams));
    }

    @PostMapping("/reimbursement/batch-review")
    @RequireRole({"finance_staff", "department_head"})
    public ApiResponse<Void> batchReviewReimbursements(@RequestBody Map<String, Object> payload, HttpServletRequest request) {
        fundService.batchReviewReimbursements(payload, request.getRemoteAddr());
        return ApiResponse.success();
    }

    @GetMapping("/reimbursement/{reimbursementId}/items")
    @RequireRole({"admin", "research_manager", "finance_staff", "department_head", "researcher"})
    public ApiResponse<List<Map<String, Object>>> reimbursementItems(@PathVariable Long reimbursementId) {
        return ApiResponse.success(fundService.getReimbursementItems(reimbursementId));
    }

    @PostMapping(value = "/reimbursement/attachment/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @RequireRole({"researcher"})
    public ApiResponse<Map<String, Object>> uploadReimbursementAttachment(@RequestPart("file") MultipartFile file,
                                                                          HttpServletRequest request) {
        return ApiResponse.success(fundService.uploadReimbursementAttachment(file, request.getRemoteAddr()));
    }

    @DeleteMapping("/reimbursement/attachment/{id}")
    @RequireRole({"admin", "research_manager", "researcher"})
    public ApiResponse<Void> deleteReimbursementAttachment(@PathVariable Long id, HttpServletRequest request) {
        fundService.deleteReimbursementAttachment(id, request.getRemoteAddr());
        return ApiResponse.success();
    }

    @GetMapping("/warning/list")
    @RequireRole({"admin", "finance_staff", "department_head"})
    public ApiResponse<Map<String, Object>> warningList(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.success(fundService.listWarning(queryParams));
    }

    @GetMapping("/warning/{id}")
    @RequireRole({"admin", "finance_staff", "department_head"})
    public ApiResponse<Map<String, Object>> warningDetail(@PathVariable Long id) {
        return ApiResponse.success(fundService.getWarningDetail(id));
    }

    @PostMapping("/warning/{id}/handle")
    @RequireRole({"admin", "finance_staff"})
    public ApiResponse<Void> handleWarning(@PathVariable Long id,
                                           @RequestBody(required = false) Map<String, Object> payload,
                                           HttpServletRequest request) {
        fundService.handleWarning(id, payload == null ? Map.of() : payload, request.getRemoteAddr());
        return ApiResponse.success();
    }

    @PostMapping("/warning/{id}/ignore")
    @RequireRole({"admin", "finance_staff"})
    public ApiResponse<Void> ignoreWarning(@PathVariable Long id,
                                           @RequestBody(required = false) Map<String, Object> payload,
                                           HttpServletRequest request) {
        fundService.ignoreWarning(id, payload == null ? Map.of() : payload, request.getRemoteAddr());
        return ApiResponse.success();
    }

    @GetMapping("/warning/rules")
    @RequireRole({"admin", "finance_staff"})
    public ApiResponse<List<Map<String, Object>>> warningRules() {
        return ApiResponse.success(fundService.getWarningRules());
    }

    @PutMapping("/warning/rule/{id}")
    @RequireRole({"admin", "finance_staff"})
    public ApiResponse<Map<String, Object>> updateWarningRule(@PathVariable Long id,
                                                              @RequestBody Map<String, Object> payload,
                                                              HttpServletRequest request) {
        return ApiResponse.success(fundService.updateWarningRule(id, payload, request.getRemoteAddr()));
    }

    @GetMapping("/warning/statistics")
    @RequireRole({"admin", "finance_staff", "department_head"})
    public ApiResponse<Map<String, Object>> warningStatistics(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.success(fundService.getWarningStatistics(queryParams));
    }

    @GetMapping("/statistics")
    @RequireRole({"admin", "research_manager", "finance_staff", "department_head", "researcher"})
    public ApiResponse<Map<String, Object>> fundStatistics(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.success(fundService.getFundStatistics(queryParams));
    }

    @GetMapping("/statistics/department")
    @RequireRole({"admin", "research_manager", "finance_staff", "department_head", "researcher"})
    public ApiResponse<List<Map<String, Object>>> departmentStatistics(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.success(fundService.getDepartmentStatistics(queryParams));
    }

    @GetMapping("/statistics/person")
    @RequireRole({"admin", "research_manager", "finance_staff", "department_head", "researcher"})
    public ApiResponse<List<Map<String, Object>>> personStatistics(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.success(fundService.getPersonStatistics(queryParams));
    }

    @GetMapping("/statistics/project")
    @RequireRole({"admin", "research_manager", "finance_staff", "department_head", "researcher"})
    public ApiResponse<List<Map<String, Object>>> projectStatistics(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.success(fundService.getProjectStatistics(queryParams));
    }

    @GetMapping("/statistics/yearly")
    @RequireRole({"admin", "research_manager", "finance_staff", "department_head", "researcher"})
    public ApiResponse<List<Map<String, Object>>> yearlyStatistics(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.success(fundService.getYearlyStatistics(queryParams));
    }

    @GetMapping("/export")
    @RequireRole({"admin", "research_manager", "finance_staff", "department_head", "researcher"})
    public ResponseEntity<byte[]> exportFundReport(@RequestParam Map<String, String> queryParams) {
        byte[] data = fundService.exportFundReport(queryParams);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + java.net.URLEncoder.encode("fund_report_" + java.time.LocalDate.now() + ".xlsx", StandardCharsets.UTF_8))
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(data);
    }

    @GetMapping("/budget/export")
    @RequireRole({"admin", "research_manager", "finance_staff", "department_head", "researcher"})
    public ResponseEntity<byte[]> exportBudgetExcel(@RequestParam Map<String, String> queryParams) {
        byte[] data = fundService.exportBudgetExcel(queryParams);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + java.net.URLEncoder.encode("budget.xlsx", StandardCharsets.UTF_8))
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(data);
    }

    @GetMapping("/reimbursement/export")
    @RequireRole({"admin", "research_manager", "finance_staff", "department_head", "researcher"})
    public ResponseEntity<byte[]> exportReimbursement(@RequestParam Map<String, String> queryParams) {
        byte[] data = fundService.exportReimbursement(queryParams);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + java.net.URLEncoder.encode("reimbursement.xlsx", StandardCharsets.UTF_8))
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(data);
    }

    @GetMapping("/expense-categories")
    @RequireRole({"admin", "research_manager", "finance_staff", "department_head", "researcher"})
    public ApiResponse<List<Map<String, Object>>> expenseCategories() {
        return ApiResponse.success(fundService.getExpenseCategories());
    }

    @GetMapping("/sources")
    @RequireRole({"admin", "research_manager", "finance_staff", "department_head", "researcher"})
    public ApiResponse<List<Map<String, Object>>> fundSources() {
        return ApiResponse.success(fundService.getFundSources());
    }
}
