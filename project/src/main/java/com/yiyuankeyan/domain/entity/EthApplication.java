package com.yiyuankeyan.domain.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "eth_application")
public class EthApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "application_no", nullable = false, unique = true, length = 64)
    private String applicationNo;

    @Column(name = "project_id")
    private Long projectId;

    @Column(name = "project_no", length = 64)
    private String projectNo;

    @Column(name = "project_name", nullable = false, length = 200)
    private String projectName;

    @Column(length = 64)
    private String applicant;

    @Column(length = 64)
    private String leader;

    @Column(length = 64)
    private String department;

    @Column(name = "review_type", length = 32)
    private String reviewType;

    @Column(name = "research_type", length = 32)
    private String researchType;

    @Column(nullable = false, length = 32)
    private String status = "draft";

    @Column(name = "assign_status", nullable = false, length = 32)
    private String assignStatus = "pending";

    @Column(name = "review_method", length = 32)
    private String reviewMethod;

    @Column(name = "risk_level", length = 16)
    private String riskLevel;

    @Column(name = "need_decision")
    private Boolean needDecision = Boolean.TRUE;

    @Column(name = "is_urgent")
    private Boolean isUrgent = Boolean.FALSE;

    @Column(name = "urgent_reason", columnDefinition = "text")
    private String urgentReason;

    @Column(length = 20)
    private String phone;

    @Column(length = 128)
    private String email;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(columnDefinition = "text")
    private String purpose;

    @Column(columnDefinition = "text")
    private String background;

    @Column(columnDefinition = "text")
    private String method;

    @Column(columnDefinition = "text")
    private String subjects;

    @Column(name = "sample_size", length = 64)
    private String sampleSize;

    @Column(length = 64)
    private String duration;

    @Column(name = "primary_endpoint", columnDefinition = "text")
    private String primaryEndpoint;

    @Column(name = "secondary_endpoint", columnDefinition = "text")
    private String secondaryEndpoint;

    @Column(columnDefinition = "text")
    private String risks;

    @Column(name = "risk_measures", columnDefinition = "text")
    private String riskMeasures;

    @Column(columnDefinition = "text")
    private String benefits;

    @Column(name = "consent_process", columnDefinition = "text")
    private String consentProcess;

    @Column(name = "privacy_measures", columnDefinition = "text")
    private String privacyMeasures;

    @Column(columnDefinition = "text")
    private String compensation;

    @Column(name = "has_conflict")
    private Boolean hasConflict = Boolean.FALSE;

    @Column(name = "conflict_detail", columnDefinition = "text")
    private String conflictDetail;

    @Column(name = "files_json", columnDefinition = "longtext")
    private String filesJson;

    @Column(name = "assigned_reviewer_ids_json", columnDefinition = "longtext")
    private String assignedReviewerIdsJson;

    @Column(name = "assigned_reviewer_names_json", columnDefinition = "longtext")
    private String assignedReviewerNamesJson;

    @Column(name = "apply_date")
    private LocalDate applyDate;

    @Column(name = "precheck_date")
    private LocalDate precheckDate;

    @Column(name = "review_date")
    private LocalDate reviewDate;

    @Column(name = "approved_date")
    private LocalDate approvedDate;

    @Column(name = "rejected_date")
    private LocalDate rejectedDate;

    @Column(name = "revision_date")
    private LocalDate revisionDate;

    @Column(columnDefinition = "text")
    private String remark;

    @Column(name = "created_by", length = 64)
    private String createdBy;

    @Column(name = "updated_by", length = 64)
    private String updatedBy;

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
            this.status = "draft";
        }
        if (this.assignStatus == null) {
            this.assignStatus = "pending";
        }
        if (this.needDecision == null) {
            this.needDecision = Boolean.TRUE;
        }
        if (this.isUrgent == null) {
            this.isUrgent = Boolean.FALSE;
        }
        if (this.hasConflict == null) {
            this.hasConflict = Boolean.FALSE;
        }
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
        if (this.status == null) {
            this.status = "draft";
        }
        if (this.assignStatus == null) {
            this.assignStatus = "pending";
        }
        if (this.needDecision == null) {
            this.needDecision = Boolean.TRUE;
        }
        if (this.isUrgent == null) {
            this.isUrgent = Boolean.FALSE;
        }
        if (this.hasConflict == null) {
            this.hasConflict = Boolean.FALSE;
        }
    }
}

