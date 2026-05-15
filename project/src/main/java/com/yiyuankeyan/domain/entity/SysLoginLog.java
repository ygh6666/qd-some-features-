package com.yiyuankeyan.domain.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "sys_login_log")
public class SysLoginLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 64)
    private String username;

    @Column(length = 64)
    private String name;

    @Column(length = 64)
    private String ip;

    @Column(length = 128)
    private String location;

    @Column(length = 128)
    private String browser;

    @Column(length = 128)
    private String os;

    @Column(nullable = false)
    private Integer status = 1;

    @Column(length = 255)
    private String message;

    @Column(name = "token_id", length = 64)
    private String tokenId;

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
