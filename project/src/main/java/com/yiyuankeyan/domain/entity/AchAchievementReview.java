package com.yiyuankeyan.domain.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "ach_achievement_review")
public class AchAchievementReview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "achievement_id", nullable = false)
    private Long achievementId;

    @Column(name = "review_stage", length = 32)
    private String reviewStage;

    @Column(length = 64)
    private String reviewer;

    @Column(name = "reviewer_role", length = 32)
    private String reviewerRole;

    @Column(nullable = false, length = 32)
    private String result;

    @Column(columnDefinition = "text")
    private String comment;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }
}
