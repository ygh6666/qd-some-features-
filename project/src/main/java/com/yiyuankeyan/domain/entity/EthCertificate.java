package com.yiyuankeyan.domain.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "eth_certificate")
public class EthCertificate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "application_id", nullable = false)
    private Long applicationId;

    @Column(name = "decision_id")
    private Long decisionId;

    @Column(name = "certificate_no", nullable = false, unique = true, length = 64)
    private String certificateNo;

    @Column(nullable = false, length = 16)
    private String status = "valid";

    @Column(name = "valid_until")
    private LocalDate validUntil;

    @Column(name = "approval_date")
    private LocalDate approvalDate;

    @Column(columnDefinition = "text")
    private String remark;

    @Column(name = "revoke_reason", length = 64)
    private String revokeReason;

    @Column(name = "revoke_description", columnDefinition = "text")
    private String revokeDescription;

    @Column(name = "revoke_time")
    private LocalDateTime revokeTime;

    @Column(length = 64)
    private String chairman;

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
            this.status = "valid";
        }
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
        if (this.status == null) {
            this.status = "valid";
        }
    }
}

