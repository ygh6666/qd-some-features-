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
@Table(name = "fund_arrival")
public class FundArrival {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "arrival_code", nullable = false, unique = true, length = 64)
    private String arrivalCode;

    @Column(name = "project_id", nullable = false)
    private Long projectId;

    @Column(name = "project_name", nullable = false, length = 200)
    private String projectName;

    @Column(length = 64)
    private String department;

    @Column(name = "fund_source", length = 32)
    private String fundSource;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount = BigDecimal.ZERO;

    @Column(name = "confirmed_amount", precision = 12, scale = 2)
    private BigDecimal confirmedAmount;

    @Column(name = "arrival_date")
    private LocalDate arrivalDate;

    @Column(name = "voucher_no", length = 64)
    private String voucherNo;

    @Column(length = 64)
    private String batch;

    @Column(name = "payer_unit", length = 128)
    private String payerUnit;

    @Column(nullable = false, length = 32)
    private String status = "pending";

    @Column(name = "confirm_remark", columnDefinition = "text")
    private String confirmRemark;

    @Column(name = "confirm_time")
    private LocalDateTime confirmTime;

    @Column(name = "created_by", length = 64)
    private String createdBy;

    @Column(name = "updated_by", length = 64)
    private String updatedBy;

    @Column(columnDefinition = "text")
    private String remark;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
        if (this.amount == null) {
            this.amount = BigDecimal.ZERO;
        }
        if (this.status == null) {
            this.status = "pending";
        }
        if (this.arrivalDate == null) {
            this.arrivalDate = LocalDate.now();
        }
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
        if (this.amount == null) {
            this.amount = BigDecimal.ZERO;
        }
        if (this.status == null) {
            this.status = "pending";
        }
    }
}

