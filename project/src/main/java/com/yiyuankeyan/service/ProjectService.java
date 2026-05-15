package com.yiyuankeyan.service;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

public interface ProjectService {

    Map<String, Object> listProjects(Map<String, String> queryParams);

    Map<String, Object> getProjectDetail(Long id);

    Map<String, Object> getProjectGateStatus(Long id);

    Map<String, Object> createProject(Map<String, Object> payload, String ip);

    Map<String, Object> saveProjectDraft(Map<String, Object> payload, String ip);

    void deleteProjectDraft(Long id, String ip);

    Map<String, Object> updateProject(Long id, Map<String, Object> payload, String ip);

    void deleteProject(Long id, String ip);

    void submitProject(Long id, String ip);

    void reviewProject(Long id, Map<String, Object> payload, String ip);

    List<Map<String, Object>> getProjectReviewHistory(Long projectId);

    Map<String, Object> listProjectReview(Map<String, String> queryParams);

    Map<String, Object> listPendingReview(Map<String, String> queryParams);

    void batchReviewProjects(Map<String, Object> payload, String ip);

    Map<String, Object> createProjectChange(Map<String, Object> payload, String ip);

    List<Map<String, Object>> getProjectChangeList(Long projectId);

    Map<String, Object> getProjectChangeDetail(Long id);

    void reviewProjectChange(Long id, Map<String, Object> payload, String ip);

    Map<String, Object> listProjectChangeApprovals(Map<String, String> queryParams);

    Map<String, Object> createMidtermCheck(Map<String, Object> payload, String ip);

    List<Map<String, Object>> getMidtermCheckList(Long projectId);

    Map<String, Object> getMidtermCheckDetail(Long id);

    void reviewMidtermCheck(Long id, Map<String, Object> payload, String ip);

    Map<String, Object> listMidtermChecks(Map<String, String> queryParams);

    Map<String, Object> createProjectFinish(Map<String, Object> payload, String ip);

    Map<String, Object> getProjectFinishDetail(Long id);

    void reviewProjectFinish(Long id, Map<String, Object> payload, String ip);

    Map<String, Object> listProjectFinish(Map<String, String> queryParams);

    void terminateProject(Long projectId, Map<String, Object> payload, String ip);

    List<Map<String, Object>> getProjectReports(Long projectId);

    Map<String, Object> createProjectReport(Map<String, Object> payload, String ip);

    Map<String, Object> getProjectReportDetail(Long id);

    Map<String, Object> updateProjectReport(Long id, Map<String, Object> payload, String ip);

    void submitProjectReport(Long id, String ip);

    Map<String, Object> listProjectReportReview(Map<String, String> queryParams);

    void reviewProjectReport(Long id, Map<String, Object> payload, String ip);

    List<Map<String, Object>> getProjectDocuments(Long projectId);

    Map<String, Object> uploadProjectDocument(MultipartFile file, Long projectId, String type, String ip);

    void deleteProjectDocument(Long id, String ip);

    Resource downloadProjectDocument(Long id);

    Map<String, Object> getProjectStatistics(Map<String, String> queryParams);

    List<Map<String, Object>> exportProjectList(Map<String, String> queryParams);

    List<Map<String, Object>> getProjectTypes();

    List<Map<String, Object>> getProjectLevels();

    Map<String, Object> listProjectUsers(Map<String, String> queryParams);

    List<Map<String, Object>> getDepartmentList();

    List<Map<String, Object>> getProjectMembers(Long projectId);

    Map<String, Object> addProjectMember(Long projectId, Map<String, Object> payload, String ip);

    void removeProjectMember(Long projectId, Long memberId, String ip);

    List<Map<String, Object>> getProjectTimeline(Long projectId);

    Map<String, Object> getProjectArchiveList(Map<String, String> queryParams);

    Map<String, Object> getProcessEngineNodes(Map<String, String> queryParams);

    Map<String, Object> listProcessEngineTasks(Map<String, String> queryParams);

    void archiveProject(Long id, String ip);

    void batchArchiveProjects(List<Long> ids, String ip);

    byte[] downloadProjectArchive(Long id);

    Map<String, Object> getProgressMonitorList(Map<String, String> queryParams);

    Map<String, Object> getProgressStats();

    Map<String, Object> sendRemindNotice(Long id, String ip);

    byte[] exportProgressMonitor(Map<String, String> queryParams);

    byte[] exportProjectArchive(Map<String, String> queryParams);
}
