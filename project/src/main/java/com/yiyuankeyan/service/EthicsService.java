package com.yiyuankeyan.service;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

public interface EthicsService {

    Map<String, Object> submitApplication(Map<String, Object> payload, String ip);

    Map<String, Object> saveApplicationDraft(Map<String, Object> payload, String ip);

    Map<String, Object> listApplications(Map<String, String> queryParams);

    Map<String, Object> getApplicationDetail(Long id);

    Map<String, Object> updateApplication(Long id, Map<String, Object> payload, String ip);

    void deleteApplication(Long id, String ip);

    Map<String, Object> uploadApplicationFile(MultipartFile file, String fileType, String ip);

    Map<String, Object> listPrecheckApplications(Map<String, String> queryParams);

    void submitPrecheck(Long applicationId, Map<String, Object> payload, String ip);

    List<Map<String, Object>> getPrecheckHistory(Long applicationId);

    Map<String, Object> listAssignApplications(Map<String, String> queryParams);

    void assignReviewTask(Long applicationId, Map<String, Object> payload, String ip);

    Map<String, Object> batchAssignTasks(Map<String, Object> payload, String ip);

    List<Map<String, Object>> getReviewerWorkload();

    Map<String, Object> listMyReviewTasks(Map<String, String> queryParams);

    Map<String, Object> getReviewTaskDetail(Long taskId);

    void saveReviewDraft(Long taskId, Map<String, Object> payload, String ip);

    void submitReview(Long taskId, Map<String, Object> payload, String ip);

    byte[] downloadReviewMaterials(Long taskId);

    Map<String, Object> listDecisions(Map<String, String> queryParams);

    Map<String, Object> getDecisionDetail(Long decisionId);

    void makeDecision(Long decisionId, Map<String, Object> payload, String ip);

    List<Map<String, Object>> getReviewOpinionsSummary(Long id);

    Map<String, Object> getDecisionStats();

    Map<String, Object> listCertificates(Map<String, String> queryParams);

    Map<String, Object> getCertificateDetail(Long certificateId);

    Map<String, Object> generateCertificate(Long id, Map<String, Object> payload, String ip);

    byte[] downloadCertificate(Long certificateId);

    byte[] printCertificate(Long certificateId);

    void revokeCertificate(Long id, Map<String, Object> payload, String ip);

    byte[] batchExportCertificates(List<Long> ids);

    Map<String, Object> getCertificateStats();

    Map<String, Object> listCommitteeMembers(Map<String, String> queryParams);

    Map<String, Object> getCommitteeMemberDetail(Long userId);

    void changeMemberRole(Long userId, Map<String, Object> payload, String ip);

    Map<String, Object> addMember(Map<String, Object> payload, String ip);

    void deleteMember(Long userId, String ip);

    Map<String, Object> updateMember(Long userId, Map<String, Object> payload, String ip);

    byte[] exportMemberList();

    Map<String, Object> getCommitteeStats();

    Map<String, Object> listArchives(Map<String, String> queryParams);

    Map<String, Object> getArchiveDetail(Long archiveId);

    void archiveProject(Long id, Map<String, Object> payload, String ip);

    byte[] downloadArchive(Long archiveId);

    byte[] batchExportArchives(List<Long> ids);

    Map<String, Object> getArchiveStats();

    Map<String, Object> getEthicsStats(Map<String, String> queryParams);

    Map<String, Object> getReviewTrend(Map<String, String> queryParams);

    List<Map<String, Object>> getReviewTypeDistribution();

    List<Map<String, Object>> getReviewResultDistribution();

    List<Map<String, Object>> getDepartmentStats();
}

