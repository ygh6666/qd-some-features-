package com.yiyuankeyan.repository;

import com.yiyuankeyan.domain.entity.SysDept;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SysDeptRepository extends JpaRepository<SysDept, Long> {

    Optional<SysDept> findByIdAndDeletedFalse(Long id);

    Optional<SysDept> findByCodeAndDeletedFalse(String code);

    Optional<SysDept> findFirstByNameAndDeletedFalse(String name);

    List<SysDept> findByDeletedFalseOrderByParentIdAscSortAscIdAsc();

    long countByParentIdAndDeletedFalse(Long parentId);
}
