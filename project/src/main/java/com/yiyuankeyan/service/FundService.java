package com.yiyuankeyan.service;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

public interface FundService {

    Map<String, Object> getFundOverview(Map<String, String> queryParams);

    Map<String, Object> getFundTrend(Map<String, String> queryParams);

    List<Map<String, Object>> getFundByDepartment(Map<String, String> queryParams);

    List<Map<String, Object>> getFundByProjectType(Map<String, String> queryParams);

    List<Map<String, Object>> getFundByProjectLevel(Map<String, String> queryParams);

    Map<String, Object> listBudget(Map<String, String> queryParams);

    Map<String, Object> listBudgetReview(Map<String, String> queryParams);

    Map<String, Object> getBudgetDetail(Long id);

    Map<String, Object> getBudgetReviewDetail(Long id);

    Map<String, Object> createBudget(Map<String, Object> payload, String ip);

    Map<String, Object> updateBudget(Long id, Map<String, Object> payload, String ip);

    void deleteBudget(Long id, String ip);

    void submitBudget(Long id, String ip);

    void reviewBudget(Long id, Map<String, Object> payload, String ip);

    void submitBudgetReview(Long id, Map<String, Object> payload, String ip);

    List<Map<String, Object>> getBudgetItems(Long budgetId);

    Map<String, Object> applyBudgetAdjustment(Map<String, Object> payload, String ip);

    List<Map<String, Object>> getBudgetAdjustments(Long budgetId);

    Map<String, Object> listArrival(Map<String, String> queryParams);

    Map<String, Object> getArrivalDetail(Long id);

    Map<String, Object> createArrival(Map<String, Object> payload, String ip);

    Map<String, Object> updateArrival(Long id, Map<String, Object> payload, String ip);

    void deleteArrival(Long id, String ip);

    void confirmArrival(Long id, Map<String, Object> payload, String ip);

    List<Map<String, Object>> getProjectArrivals(Long projectId);

    Map<String, Object> listReimbursement(Map<String, String> queryParams);

    Map<String, Object> getReimbursementDetail(Long id);

    Map<String, Object> createReimbursement(Map<String, Object> payload, String ip);

    Map<String, Object> updateReimbursement(Long id, Map<String, Object> payload, String ip);

    void deleteReimbursement(Long id, String ip);

    void submitReimbursement(Long id, String ip);

    void reviewReimbursement(Long id, Map<String, Object> payload, String ip);

    Map<String, Object> listPendingReimbursements(Map<String, String> queryParams);

    void batchReviewReimbursements(Map<String, Object> payload, String ip);

    List<Map<String, Object>> getReimbursementItems(Long reimbursementId);

    Map<String, Object> uploadReimbursementAttachment(MultipartFile file, String ip);

    void deleteReimbursementAttachment(Long id, String ip);

    Map<String, Object> listWarning(Map<String, String> queryParams);

    Map<String, Object> getWarningDetail(Long id);

    void handleWarning(Long id, Map<String, Object> payload, String ip);

    void ignoreWarning(Long id, Map<String, Object> payload, String ip);

    List<Map<String, Object>> getWarningRules();

    Map<String, Object> updateWarningRule(Long id, Map<String, Object> payload, String ip);

    Map<String, Object> getWarningStatistics(Map<String, String> queryParams);

    Map<String, Object> getFundStatistics(Map<String, String> queryParams);

    List<Map<String, Object>> getDepartmentStatistics(Map<String, String> queryParams);

    List<Map<String, Object>> getPersonStatistics(Map<String, String> queryParams);

    List<Map<String, Object>> getProjectStatistics(Map<String, String> queryParams);

    List<Map<String, Object>> getYearlyStatistics(Map<String, String> queryParams);

    byte[] exportFundReport(Map<String, String> queryParams);

    byte[] exportBudgetExcel(Map<String, String> queryParams);

    byte[] exportReimbursement(Map<String, String> queryParams);

    List<Map<String, Object>> getExpenseCategories();

    List<Map<String, Object>> getFundSources();
}
