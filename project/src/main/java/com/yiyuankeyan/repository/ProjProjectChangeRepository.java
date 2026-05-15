package com.yiyuankeyan.repository;

import com.yiyuankeyan.domain.entity.ProjProjectChange;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProjProjectChangeRepository extends JpaRepository<ProjProjectChange, Long> {

    List<ProjProjectChange> findByProjectIdOrderByIdDesc(Long projectId);

    void deleteByProjectId(Long projectId);
}
