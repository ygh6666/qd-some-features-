package com.yiyuankeyan.repository;

import com.yiyuankeyan.domain.entity.SysRoleMenu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SysRoleMenuRepository extends JpaRepository<SysRoleMenu, Long> {

    @Query("select rm.menuId from SysRoleMenu rm where rm.roleCode = :roleCode")
    List<Long> findMenuIdsByRoleCode(@Param("roleCode") String roleCode);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from SysRoleMenu rm where rm.roleCode = :roleCode")
    int deleteByRoleCode(@Param("roleCode") String roleCode);
}
