package com.yiyuankeyan.domain.vo;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Builder
public class MenuVO {
    private Long id;
    private String name;
    private String path;
    private String icon;
    @Builder.Default
    private List<MenuVO> children = new ArrayList<>();
}
