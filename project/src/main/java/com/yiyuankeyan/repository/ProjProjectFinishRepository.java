package com.yiyuankeyan.repository;

import com.yiyuankeyan.domain.entity.ProjProjectFinish;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProjProjectFinishRepository extends JpaRepository<ProjProjectFinish, Long> {

    List<ProjProjectFinish> findByProjectIdOrderByIdDesc(Long projectId);

    Optional<ProjProjectFinish> findTopByProjectIdOrderByIdDesc(Long projectId);

    void deleteByProjectId(Long projectId);
}
