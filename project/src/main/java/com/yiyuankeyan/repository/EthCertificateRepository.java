package com.yiyuankeyan.repository;

import com.yiyuankeyan.domain.entity.EthCertificate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EthCertificateRepository extends JpaRepository<EthCertificate, Long> {

    Optional<EthCertificate> findByApplicationId(Long applicationId);

    Optional<EthCertificate> findByDecisionId(Long decisionId);

    List<EthCertificate> findAllByOrderByIdDesc();
}

