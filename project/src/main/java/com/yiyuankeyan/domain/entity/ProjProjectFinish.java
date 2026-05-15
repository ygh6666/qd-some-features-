package com.yiyuankeyan.domain.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "proj_project_finish")
public class ProjProjectFinish {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "project_id", nullable = false)
    private Long projectId;

    @Column(name = "submit_date")
    private LocalDate submitDate;

    @Column(name = "actual_end_date")
    private LocalDate actualEndDate;

    @Column(name = "objective_completion", columnDefinition = "text")
    private String objectiveCompletion;

    @Column(columnDefinition = "text")
    private String achievements;

    @Column(precision = 12, scale = 2)
    private BigDecimal budget;

    @Column(precision = 12, scale = 2)
    private BigDecimal spent;

    @Column(name = "payload_json", columnDefinition = "longtext")
    private String payloadJson;

    @Column(nullable = false, length = 32)
    private String status = "pending";

    @Column
    private Integer score;

    @Column(name = "review_comment", columnDefinition = "text")
    private String reviewComment;

    @Column(name = "achievement_eval", columnDefinition = "text")
    private String achievementEval;

    @Column(length = 64)
    private String reviewer;

    @Column(name = "review_time")
    private LocalDateTime reviewTime;

    @Column(name = "created_by", length = 64)
    private String createdBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
        if (this.submitDate == null) {
            this.submitDate = LocalDate.now();
        }
        if (this.status == null) {
            this.status = "pending";
        }
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
        if (this.status == null) {
            this.status = "pending";
        }
    }
}
