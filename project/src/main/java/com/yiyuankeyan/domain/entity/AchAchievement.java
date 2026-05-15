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
@Table(name = "ach_achievement")
public class AchAchievement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 64, unique = true)
    private String code;

    @Column(nullable = false, length = 32)
    private String type;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(nullable = false, length = 32)
    private String status = "draft";

    @Column(name = "project_id")
    private Long projectId;

    @Column(name = "project_code", length = 64)
    private String projectCode;

    @Column(name = "project_name", length = 200)
    private String projectName;

    @Column(length = 64)
    private String department;

    @Column(length = 64)
    private String creator;

    @Column(length = 128)
    private String author;

    @Column(name = "corresponding_author", length = 128)
    private String correspondingAuthor;

    @Column(name = "co_authors", columnDefinition = "text")
    private String coAuthors;

    @Column(name = "journal_name", length = 200)
    private String journalName;

    @Column(name = "journal_zone", length = 32)
    private String journalZone;

    @Column(name = "impact_factor", precision = 8, scale = 2)
    private BigDecimal impactFactor;

    @Column(name = "publish_date")
    private LocalDate publishDate;

    @Column(length = 128)
    private String doi;

    @Column(name = "patent_type", length = 32)
    private String patentType;

    @Column(name = "patent_number", length = 128)
    private String patentNumber;

    @Column(length = 255)
    private String inventor;

    @Column(name = "patent_holder", length = 255)
    private String patentHolder;

    @Column(name = "application_date")
    private LocalDate applicationDate;

    @Column(name = "authorization_date")
    private LocalDate authorizationDate;

    @Column(name = "patent_status", length = 32)
    private String patentStatus;

    @Column(name = "book_type", length = 32)
    private String bookType;

    @Column(length = 200)
    private String publisher;

    @Column(length = 64)
    private String isbn;

    @Column(name = "word_count", precision = 10, scale = 2)
    private BigDecimal wordCount;

    @Column(name = "award_name", length = 200)
    private String awardName;

    @Column(name = "award_level", length = 64)
    private String awardLevel;

    @Column(name = "award_grade", length = 64)
    private String awardGrade;

    @Column(length = 255)
    private String awardee;

    @Column(name = "award_organization", length = 200)
    private String awardOrganization;

    @Column(name = "award_date")
    private LocalDate awardDate;

    @Column(name = "certificate_number", length = 128)
    private String certificateNumber;

    @Column(name = "transformation_type", length = 32)
    private String transformationType;

    @Column(name = "transformation_result", length = 200)
    private String transformationResult;

    @Column(name = "partner_organization", length = 200)
    private String partnerOrganization;

    @Column(length = 64)
    private String principal;

    @Column(name = "transformation_amount", precision = 12, scale = 2)
    private BigDecimal transformationAmount;

    @Column(name = "contract_date")
    private LocalDate contractDate;

    @Column(name = "transformation_status", length = 32)
    private String transformationStatus;

    @Column(name = "abstract_text", columnDefinition = "text")
    private String abstractText;

    @Column(columnDefinition = "text")
    private String remark;

    @Column(name = "submit_time")
    private LocalDateTime submitTime;

    @Column(name = "reviewer", length = 64)
    private String reviewer;

    @Column(name = "review_time")
    private LocalDateTime reviewTime;

    @Column(name = "review_comment", columnDefinition = "text")
    private String reviewComment;

    @Column(name = "approve_time")
    private LocalDateTime approveTime;

    @Column(name = "archive_time")
    private LocalDateTime archiveTime;

    @Column(name = "archived_by", length = 64)
    private String archivedBy;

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
        if (this.transformationAmount == null) {
            this.transformationAmount = BigDecimal.ZERO;
        }
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
        if (this.status == null) {
            this.status = "draft";
        }
        if (this.transformationAmount == null) {
            this.transformationAmount = BigDecimal.ZERO;
        }
    }
}
