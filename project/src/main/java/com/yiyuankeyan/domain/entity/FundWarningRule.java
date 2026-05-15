package com.yiyuankeyan.domain.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "fund_warning_rule")
public class FundWarningRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "rule_type", nullable = false, unique = true, length = 32)
    private String ruleType;

    @Column(name = "rule_name", nullable = false, length = 64)
    private String ruleName;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal threshold = BigDecimal.ZERO;

    @Column(nullable = false)
    private Boolean enabled = Boolean.TRUE;

    @Column(columnDefinition = "text")
    private String remark;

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
        if (this.threshold == null) {
            this.threshold = BigDecimal.ZERO;
        }
        if (this.enabled == null) {
            this.enabled = Boolean.TRUE;
        }
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
        if (this.threshold == null) {
            this.threshold = BigDecimal.ZERO;
        }
        if (this.enabled == null) {
            this.enabled = Boolean.TRUE;
        }
    }
}

