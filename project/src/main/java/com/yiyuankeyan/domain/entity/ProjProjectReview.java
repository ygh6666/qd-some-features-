package com.yiyuankeyan.domain.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "proj_project_review")
public class ProjProjectReview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "project_id", nullable = false)
    private Long projectId;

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

    @Column(name = "project_code", length = 64)
    private String projectCode;

    @Column(name = "approved_budget", precision = 12, scale = 2)
    private BigDecimal approvedBudget;

    @Column(name = "revise_requirement", columnDefinition = "text")
    private String reviseRequirement;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }
}
