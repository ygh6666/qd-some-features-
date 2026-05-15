package com.yiyuankeyan.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class MenuPermissionVO {
    private List<MenuVO> menus;
    private List<String> perms;
}
