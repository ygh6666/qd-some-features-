package com.yiyuankeyan.repository;

import com.yiyuankeyan.domain.entity.ProjProjectDocument;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProjProjectDocumentRepository extends JpaRepository<ProjProjectDocument, Long> {

    List<ProjProjectDocument> findByProjectIdOrderByIdDesc(Long projectId);

    void deleteByProjectId(Long projectId);
}
