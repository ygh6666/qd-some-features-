package com.yiyuankeyan.repository;

import com.yiyuankeyan.domain.entity.SysUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface SysUserRepository extends JpaRepository<SysUser, Long>, JpaSpecificationExecutor<SysUser> {

    Optional<SysUser> findByUsernameAndDeletedFalse(String username);

    Optional<SysUser> findByIdAndDeletedFalse(Long id);

    long countByRoleAndDeletedFalse(String role);

    List<SysUser> findByRoleAndDeletedFalseOrderByIdDesc(String role);

    long countByDeptIdAndDeletedFalse(Long deptId);
}
