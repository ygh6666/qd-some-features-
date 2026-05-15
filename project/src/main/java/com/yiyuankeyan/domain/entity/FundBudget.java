package com.yiyuankeyan.domain.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "fund_budget")
public class FundBudget {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "project_id", nullable = false)
    private Long projectId;

    @Column(name = "project_code", length = 64)
    private String projectCode;

    @Column(name = "project_name", nullable = false, length = 200)
    private String projectName;

    @Column(length = 64)
    private String department;

    @Column(length = 64)
    private String leader;

    @Column(nullable = false)
    private Integer year;

    @Column(name = "total_budget", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalBudget = BigDecimal.ZERO;

    @Column(name = "used_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal usedAmount = BigDecimal.ZERO;

    @Column(nullable = false, length = 32)
    private String status = "draft";

    @Column(columnDefinition = "text")
    private String remark;

    @Column(name = "submit_time")
    private LocalDateTime submitTime;

    @Column(length = 64)
    private String reviewer;

    @Column(name = "review_time")
    private LocalDateTime reviewTime;

    @Column(name = "review_comment", columnDefinition = "text")
    private String reviewComment;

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
        if (this.year == null) {
            this.year = now.getYear();
        }
        if (this.totalBudget == null) {
            this.totalBudget = BigDecimal.ZERO;
        }
        if (this.usedAmount == null) {
            this.usedAmount = BigDecimal.ZERO;
        }
        if (this.status == null) {
            this.status = "draft";
        }
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
        if (this.totalBudget == null) {
            this.totalBudget = BigDecimal.ZERO;
        }
        if (this.usedAmount == null) {
            this.usedAmount = BigDecimal.ZERO;
        }
        if (this.status == null) {
            this.status = "draft";
        }
    }
}

