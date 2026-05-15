package com.yiyuankeyan.repository;

import com.yiyuankeyan.domain.entity.EthApplication;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EthApplicationRepository extends JpaRepository<EthApplication, Long> {

    List<EthApplication> findAllByOrderByIdDesc();

    List<EthApplication> findByProjectIdOrderByIdDesc(Long projectId);

    Optional<EthApplication> findByApplicationNo(String applicationNo);
}
