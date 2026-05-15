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
@Table(name = "proj_project")
public class ProjProject {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 64, unique = true)
    private String code;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(length = 32)
    private String type;

    @Column(length = 32)
    private String level;

    @Column(length = 128)
    private String source;

    @Column(length = 64)
    private String department;

    @Column(length = 64)
    private String leader;

    @Column(length = 20)
    private String phone;

    @Column(length = 128)
    private String email;

    @Column(name = "apply_date")
    private LocalDate applyDate;

    @Column(name = "approval_date")
    private LocalDate approvalDate;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(precision = 12, scale = 2)
    private BigDecimal budget;

    @Column(name = "approved_budget", precision = 12, scale = 2)
    private BigDecimal approvedBudget;

    @Column(precision = 12, scale = 2)
    private BigDecimal received;

    @Column(precision = 12, scale = 2)
    private BigDecimal spent;

    @Column(nullable = false)
    private Integer progress = 0;

    @Column(name = "progress_status", length = 16)
    private String progressStatus;

    @Column(nullable = false, length = 32)
    private String status = "draft";

    @Column(name = "needs_ethics", nullable = false)
    private Boolean needsEthics = Boolean.FALSE;

    @Column(name = "ethics_gate_status", nullable = false, length = 32)
    private String ethicsGateStatus = "none";

    @Column(name = "ethics_gate_reason", length = 64)
    private String ethicsGateReason;

    @Column(name = "ethics_passed_at")
    private LocalDateTime ethicsPassedAt;

    @Column(columnDefinition = "text")
    private String background;

    @Column(columnDefinition = "text")
    private String objectives;

    @Column(columnDefinition = "text")
    private String content;

    @Column(columnDefinition = "text")
    private String innovation;

    @Column(name = "expected_results", columnDefinition = "text")
    private String expectedResults;

    @Column(name = "members_json", columnDefinition = "longtext")
    private String membersJson;

    @Column(name = "budget_details_json", columnDefinition = "longtext")
    private String budgetDetailsJson;

    @Column(name = "attachments_json", columnDefinition = "longtext")
    private String attachmentsJson;

    @Column(name = "archive_date")
    private LocalDate archiveDate;

    @Column(name = "archive_note", columnDefinition = "text")
    private String archiveNote;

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
        if (this.needsEthics == null) {
            this.needsEthics = Boolean.FALSE;
        }
        if (!Boolean.TRUE.equals(this.needsEthics)) {
            this.ethicsGateStatus = "none";
            this.ethicsGateReason = null;
            this.ethicsPassedAt = null;
        } else if (this.ethicsGateStatus == null) {
            this.ethicsGateStatus = "pending";
        }
        if (this.progress == null) {
            this.progress = 0;
        }
        if (this.progressStatus == null) {
            this.progressStatus = "ontrack";
        }
        if (this.budget == null) {
            this.budget = BigDecimal.ZERO;
        }
        if (this.received == null) {
            this.received = BigDecimal.ZERO;
        }
        if (this.spent == null) {
            this.spent = BigDecimal.ZERO;
        }
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
        if (this.needsEthics == null) {
            this.needsEthics = Boolean.FALSE;
        }
        if (!Boolean.TRUE.equals(this.needsEthics)) {
            this.ethicsGateStatus = "none";
            this.ethicsGateReason = null;
            this.ethicsPassedAt = null;
        } else if (this.ethicsGateStatus == null) {
            this.ethicsGateStatus = "pending";
        }
        if (this.progress == null) {
            this.progress = 0;
        }
        if (this.progressStatus == null) {
            this.progressStatus = "ontrack";
        }
        if (this.budget == null) {
            this.budget = BigDecimal.ZERO;
        }
        if (this.received == null) {
            this.received = BigDecimal.ZERO;
        }
        if (this.spent == null) {
            this.spent = BigDecimal.ZERO;
        }
    }
}
