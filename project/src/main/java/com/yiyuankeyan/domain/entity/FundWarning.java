package com.yiyuankeyan.domain.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "fund_warning")
public class FundWarning {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "warning_type", nullable = false, length = 32)
    private String warningType;

    @Column(nullable = false, length = 16)
    private String level;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "text")
    private String description;

    @Column(name = "project_id")
    private Long projectId;

    @Column(name = "project_name", length = 200)
    private String projectName;

    @Column(length = 64)
    private String department;

    @Column(length = 64)
    private String leader;

    @Column(precision = 12, scale = 2)
    private BigDecimal budget;

    @Column(precision = 12, scale = 2)
    private BigDecimal expense;

    @Column(name = "usage_rate", precision = 6, scale = 2)
    private BigDecimal usageRate;

    @Column(nullable = false, length = 16)
    private String status = "pending";

    @Column(name = "handle_note", columnDefinition = "text")
    private String handleNote;

    @Column(name = "handled_by", length = 64)
    private String handledBy;

    @Column(name = "handled_time")
    private LocalDateTime handledTime;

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

