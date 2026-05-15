package com.yiyuankeyan.repository;

import com.yiyuankeyan.domain.entity.AchAchievementAttachment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AchAchievementAttachmentRepository extends JpaRepository<AchAchievementAttachment, Long> {

    List<AchAchievementAttachment> findByAchievementIdOrderByIdDesc(Long achievementId);

    void deleteByAchievementId(Long achievementId);
}
