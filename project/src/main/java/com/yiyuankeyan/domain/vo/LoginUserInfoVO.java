package com.yiyuankeyan.domain.vo;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class LoginUserInfoVO {
    private Long id;
    private String username;
    private String name;
    private String role;
    private String department;
    private String ethicsSubRole;
}
