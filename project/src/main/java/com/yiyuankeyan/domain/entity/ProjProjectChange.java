package com.yiyuankeyan.domain.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "proj_project_change")
public class ProjProjectChange {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "project_id", nullable = false)
    private Long projectId;

    @Column(name = "change_type", nullable = false, length = 32)
    private String changeType;

    @Column(length = 64)
    private String applicant;

    @Column(name = "apply_date", nullable = false)
    private LocalDate applyDate;

    @Column(columnDefinition = "text")
    private String reason;

    @Column(columnDefinition = "text")
    private String impact;

    @Column(name = "detail_json", columnDefinition = "longtext")
    private String detailJson;

    @Column(nullable = false, length = 32)
    private String status = "pending";

    @Column(name = "review_comment", columnDefinition = "text")
    private String reviewComment;

    @Column(length = 64)
    private String reviewer;

    @Column(name = "review_time")
    private LocalDateTime reviewTime;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
        if (this.applyDate == null) {
            this.applyDate = LocalDate.now();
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
