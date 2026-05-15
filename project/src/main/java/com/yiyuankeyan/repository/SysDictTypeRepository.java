package com.yiyuankeyan.repository;

import com.yiyuankeyan.domain.entity.SysDictType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SysDictTypeRepository extends JpaRepository<SysDictType, Long> {

    List<SysDictType> findByDeletedFalseOrderByIdDesc();

    Optional<SysDictType> findByIdAndDeletedFalse(Long id);

    Optional<SysDictType> findByCodeAndDeletedFalse(String code);

    Optional<SysDictType> findByCodeAndDeletedFalseAndStatus(String code, Integer status);
}
