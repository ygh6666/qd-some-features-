package com.yiyuankeyan.domain.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "eth_review_task")
public class EthReviewTask {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "application_id", nullable = false)
    private Long applicationId;

    @Column(name = "reviewer_id")
    private Long reviewerId;

    @Column(name = "reviewer_name", length = 64)
    private String reviewerName;

    @Column(name = "reviewer_role", length = 32)
    private String reviewerRole;

    @Column(name = "review_method", length = 32)
    private String reviewMethod;

    @Column(nullable = false, length = 32)
    private String status = "pending";

    @Column(name = "meeting_id")
    private Long meetingId;

    @Column
    private LocalDate deadline;

    @Column(columnDefinition = "text")
    private String remark;

    @Column(name = "draft_suggestion", length = 32)
    private String draftSuggestion;

    @Column(name = "draft_main_issues", columnDefinition = "text")
    private String draftMainIssues;

    @Column(name = "draft_modification_suggestions", columnDefinition = "text")
    private String draftModificationSuggestions;

    @Column(name = "draft_opinion", columnDefinition = "text")
    private String draftOpinion;

    @Column(name = "draft_review_points_json", columnDefinition = "longtext")
    private String draftReviewPointsJson;

    @Column(length = 32)
    private String suggestion;

    @Column(name = "main_issues", columnDefinition = "text")
    private String mainIssues;

    @Column(name = "modification_suggestions", columnDefinition = "text")
    private String modificationSuggestions;

    @Column(columnDefinition = "text")
    private String opinion;

    @Column(name = "review_points_json", columnDefinition = "longtext")
    private String reviewPointsJson;

    @Column(name = "submit_time")
    private LocalDateTime submitTime;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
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

