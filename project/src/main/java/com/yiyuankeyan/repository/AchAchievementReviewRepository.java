package com.yiyuankeyan.repository;

import com.yiyuankeyan.domain.entity.AchAchievementReview;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AchAchievementReviewRepository extends JpaRepository<AchAchievementReview, Long> {

    List<AchAchievementReview> findByAchievementIdOrderByCreatedAtAsc(Long achievementId);

    void deleteByAchievementId(Long achievementId);
}
