package com.yiyuankeyan.repository;

import com.yiyuankeyan.domain.entity.EthPrecheckRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EthPrecheckRecordRepository extends JpaRepository<EthPrecheckRecord, Long> {

    List<EthPrecheckRecord> findByApplicationIdOrderByIdDesc(Long applicationId);

    void deleteByApplicationId(Long applicationId);
}
