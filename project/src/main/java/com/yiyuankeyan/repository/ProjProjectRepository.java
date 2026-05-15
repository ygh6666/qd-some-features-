package com.yiyuankeyan.repository;

import com.yiyuankeyan.domain.entity.ProjProject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface ProjProjectRepository extends JpaRepository<ProjProject, Long>, JpaSpecificationExecutor<ProjProject> {

    Optional<ProjProject> findByCode(String code);
}
