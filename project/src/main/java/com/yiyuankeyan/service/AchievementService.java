package com.yiyuankeyan.service;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

public interface AchievementService {

    Map<String, Object> listAchievements(Map<String, String> queryParams);

    Map<String, Object> getAchievementDetail(Long id);

    Map<String, Object> createAchievement(Map<String, Object> payload, String ip);

    Map<String, Object> updateAchievement(Long id, Map<String, Object> payload, String ip);

    void deleteAchievement(Long id, String ip);

    void submitAchievement(Long id, String ip);

    void batchDeleteAchievements(List<Long> ids, String ip);

    byte[] exportAchievementList(Map<String, String> queryParams);

    Map<String, Object> listAchievementByType(String type, Map<String, String> queryParams);

    Map<String, Object> createAchievementByType(String type, Map<String, Object> payload, String ip);

    Map<String, Object> updateAchievementByType(String type, Long id, Map<String, Object> payload, String ip);

    Map<String, Object> listPendingAchievements(Map<String, String> queryParams);

    void reviewAchievement(Long id, Map<String, Object> payload, String ip);

    List<Map<String, Object>> getAchievementReviewHistory(Long id);

    void batchReviewAchievements(Map<String, Object> payload, String ip);

    Map<String, Object> listArchivedAchievements(Map<String, String> queryParams);

    void archiveAchievement(Long id, String ip);

    void batchArchiveAchievements(List<Long> ids, String ip);

    byte[] exportArchivedAchievementList(Map<String, String> queryParams);

    Map<String, Object> getAchievementStatistics();

    List<Map<String, Object>> getAchievementStatisticsByType();

    List<Map<String, Object>> getAchievementStatisticsByDepartment();

    List<Map<String, Object>> getAchievementStatisticsByResearcher(Map<String, String> queryParams);

    List<Map<String, Object>> getAchievementStatisticsByYear(Map<String, String> queryParams);

    Map<String, Object> getAchievementTrend(Map<String, String> queryParams);

    Map<String, Object> uploadAchievementAttachment(Long achievementId, MultipartFile file, String ip);

    void deleteAchievementAttachment(Long achievementId, Long attachmentId, String ip);

    Resource downloadAchievementAttachment(Long achievementId, Long attachmentId);

    List<Map<String, Object>> getAchievementProjects(Long achievementId);

    Map<String, Object> linkAchievementProjects(Long achievementId, List<Long> projectIds, String ip);

    void unlinkAchievementProject(Long achievementId, Long projectId, String ip);
}
