package com.yiyuankeyan.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class LoginVO {
    private String token;
    private LoginUserInfoVO userInfo;
}
