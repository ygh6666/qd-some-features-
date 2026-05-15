package com.yiyuankeyan.domain.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "sys_role")
public class SysRole {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 64)
    private String name;

    @Column(nullable = false, length = 32, unique = true)
    private String code;

    @Column(length = 20)
    private String color;

    @Column(name = "sort_order", nullable = false)
    private Integer sort = 0;

    @Column(nullable = false)
    private Integer status = 1;

    @Column(name = "is_system", nullable = false)
    private Boolean isSystem = false;

    @Column(name = "data_scope", nullable = false)
    private Integer dataScope = 1;

    @Column(name = "dept_ids", length = 1000)
    private String deptIds;

    @Column(columnDefinition = "text")
    private String remark;

    @Column(nullable = false)
    private Boolean deleted = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
        if (this.sort == null) {
            this.sort = 0;
        }
        if (this.status == null) {
            this.status = 1;
        }
        if (this.isSystem == null) {
            this.isSystem = false;
        }
        if (this.dataScope == null) {
            this.dataScope = 1;
        }
        if (this.deleted == null) {
            this.deleted = false;
        }
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
