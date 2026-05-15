package com.yiyuankeyan.repository;

import com.yiyuankeyan.domain.entity.FundWarning;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FundWarningRepository extends JpaRepository<FundWarning, Long> {

    List<FundWarning> findAllByOrderByIdDesc();

    List<FundWarning> findByProjectIdOrderByIdDesc(Long projectId);

    void deleteByProjectId(Long projectId);

    long countByStatus(String status);
}
