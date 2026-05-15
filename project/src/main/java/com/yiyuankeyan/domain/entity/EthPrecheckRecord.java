package com.yiyuankeyan.domain.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "eth_precheck_record")
public class EthPrecheckRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "application_id", nullable = false)
    private Long applicationId;

    @Column(nullable = false, length = 32)
    private String result;

    @Column(columnDefinition = "text")
    private String comment;

    @Column(name = "supplement_list", columnDefinition = "text")
    private String supplementList;

    @Column(name = "check_items_json", columnDefinition = "longtext")
    private String checkItemsJson;

    @Column(name = "risk_level", length = 16)
    private String riskLevel;

    @Column(name = "review_method", length = 32)
    private String reviewMethod;

    @Column(name = "method_reason", columnDefinition = "text")
    private String methodReason;

    @Column(name = "need_decision")
    private Boolean needDecision;

    @Column(name = "is_first_review")
    private Boolean isFirstReview;

    @Column(length = 64)
    private String operator;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }
}

