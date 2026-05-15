package com.yiyuankeyan.repository;

import com.yiyuankeyan.domain.entity.ProjProjectReport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProjProjectReportRepository extends JpaRepository<ProjProjectReport, Long> {

    List<ProjProjectReport> findByProjectIdOrderByIdDesc(Long projectId);

    void deleteByProjectId(Long projectId);
}
