package com.yiyuankeyan.repository;

import com.yiyuankeyan.domain.entity.EthDecision;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EthDecisionRepository extends JpaRepository<EthDecision, Long> {

    Optional<EthDecision> findByApplicationId(Long applicationId);

    List<EthDecision> findAllByOrderByIdDesc();
}

