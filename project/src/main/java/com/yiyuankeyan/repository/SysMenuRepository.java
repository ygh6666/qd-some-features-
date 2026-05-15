package com.yiyuankeyan.repository;

import com.yiyuankeyan.domain.entity.SysMenu;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface SysMenuRepository extends JpaRepository<SysMenu, Long> {

    List<SysMenu> findByEnabledTrueAndIdInOrderByParentIdAscSortOrderAscIdAsc(Collection<Long> ids);

    List<SysMenu> findByEnabledTrueOrderByParentIdAscSortOrderAscIdAsc();
}
