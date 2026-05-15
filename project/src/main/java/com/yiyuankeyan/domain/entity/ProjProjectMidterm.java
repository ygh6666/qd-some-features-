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
@Table(name = "proj_project_midterm")
public class ProjProjectMidterm {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "project_id", nullable = false)
    private Long projectId;

    @Column(name = "check_date")
    private LocalDate checkDate;

    @Column
    private Integer progress;

    @Column(name = "progress_status", length = 16)
    private String progressStatus;

    @Column(name = "work_summary", columnDefinition = "text")
    private String workSummary;

    @Column(columnDefinition = "text")
    private String achievements;

    @Column(columnDefinition = "text")
    private String problems;

    @Column(columnDefinition = "text")
    private String solutions;

    @Column(name = "received_funds", precision = 12, scale = 2)
    private BigDecimal receivedFunds;

    @Column(name = "spent_funds", precision = 12, scale = 2)
    private BigDecimal spentFunds;

    @Column(name = "fund_details_json", columnDefinition = "longtext")
    private String fundDetailsJson;

    @Column(name = "fund_usage_note", columnDefinition = "text")
    private String fundUsageNote;

    @Column(name = "future_plan", columnDefinition = "text")
    private String futurePlan;

    @Column(name = "expected_completion_date")
    private LocalDate expectedCompletionDate;

    @Column(name = "need_extension")
    private Boolean needExtension;

    @Column(name = "extension_reason", columnDefinition = "text")
    private String extensionReason;

    @Column(name = "report_file_json", columnDefinition = "longtext")
    private String reportFileJson;

    @Column(name = "attachments_json", columnDefinition = "longtext")
    private String attachmentsJson;

    @Column(columnDefinition = "text")
    private String remark;

    @Column(name = "payload_json", columnDefinition = "longtext")
    private String payloadJson;

    @Column(nullable = false, length = 32)
    private String status = "pending";

    @Column(name = "progress_eval", length = 16)
    private String progressEval;

    @Column(name = "review_comment", columnDefinition = "text")
    private String reviewComment;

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
