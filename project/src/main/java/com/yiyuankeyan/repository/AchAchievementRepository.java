package com.yiyuankeyan.repository;

import com.yiyuankeyan.domain.entity.AchAchievement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AchAchievementRepository extends JpaRepository<AchAchievement, Long> {

    List<AchAchievement> findAllByOrderByIdDesc();

    List<AchAchievement> findByProjectIdOrderByIdDesc(Long projectId);

    Optional<AchAchievement> findByCode(String code);
}