package com.yiyuankeyan.domain.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "eth_archive")
public class EthArchive {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "application_id", nullable = false)
    private Long applicationId;

    @Column(name = "archive_no", nullable = false, unique = true, length = 64)
    private String archiveNo;

    @Column(nullable = false, length = 16)
    private String status = "ongoing";

    @Column(name = "archive_type", length = 32)
    private String archiveType;

    @Column(name = "archive_date")
    private LocalDate archiveDate;

    @Column(name = "archive_remark", columnDefinition = "text")
    private String archiveRemark;

    @Column(name = "documents_json", columnDefinition = "longtext")
    private String documentsJson;

    @Column(name = "timeline_json", columnDefinition = "longtext")
    private String timelineJson;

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
            this.status = "ongoing";
        }
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
        if (this.status == null) {
            this.status = "ongoing";
        }
    }
}

