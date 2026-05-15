package com.yiyuankeyan.repository;

import com.yiyuankeyan.domain.entity.SysDictData;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SysDictDataRepository extends JpaRepository<SysDictData, Long> {

    List<SysDictData> findByDictTypeIdAndDeletedFalseOrderBySortAscIdAsc(Long dictTypeId);

    List<SysDictData> findByDictTypeIdAndDeletedFalseAndStatusOrderBySortAscIdAsc(Long dictTypeId, Integer status);

    Optional<SysDictData> findByIdAndDeletedFalse(Long id);

    long countByDictTypeIdAndDeletedFalse(Long dictTypeId);
}
