package com.yiyuankeyan.repository;

import com.yiyuankeyan.domain.entity.ProjProjectMidterm;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProjProjectMidtermRepository extends JpaRepository<ProjProjectMidterm, Long> {

    List<ProjProjectMidterm> findByProjectIdOrderByIdDesc(Long projectId);

    Optional<ProjProjectMidterm> findTopByProjectIdOrderByIdDesc(Long projectId);

    void deleteByProjectId(Long projectId);
}
