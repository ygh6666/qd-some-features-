package com.yiyuankeyan.repository;

import com.yiyuankeyan.domain.entity.EthApplicationFile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EthApplicationFileRepository extends JpaRepository<EthApplicationFile, Long> {

    List<EthApplicationFile> findByApplicationIdOrderByIdDesc(Long applicationId);

    void deleteByApplicationId(Long applicationId);
}

