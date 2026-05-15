package com.yiyuankeyan.repository;

import com.yiyuankeyan.domain.entity.AchAchievementProject;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AchAchievementProjectRepository extends JpaRepository<AchAchievementProject, Long> {

    List<AchAchievementProject> findByAchievementIdOrderByIdAsc(Long achievementId);

    List<AchAchievementProject> findByProjectIdOrderByIdAsc(Long projectId);

    Optional<AchAchievementProject> findByAchievementIdAndProjectId(Long achievementId, Long projectId);

    boolean existsByAchievementIdAndProjectId(Long achievementId, Long projectId);

    void deleteByAchievementId(Long achievementId);

    void deleteByAchievementIdAndProjectId(Long achievementId, Long projectId);
}
