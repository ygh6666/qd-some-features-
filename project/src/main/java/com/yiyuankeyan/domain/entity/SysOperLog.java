package com.yiyuankeyan.domain.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "sys_oper_log")
public class SysOperLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 32)
    private String module;

    @Column(length = 32)
    private String type;

    @Column(length = 255)
    private String description;

    @Column(length = 64)
    private String operator;

    @Column(length = 64)
    private String ip;

    @Column(nullable = false)
    private Integer status = 1;

    @Column(name = "params_json", columnDefinition = "text")
    private String params;

    @Column(name = "result_json", columnDefinition = "text")
    private String result;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime time;

    @PrePersist
    public void prePersist() {
        if (this.time == null) {
            this.time = LocalDateTime.now();
        }
        if (this.status == null) {
            this.status = 1;
        }
    }
}
