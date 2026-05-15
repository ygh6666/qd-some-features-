package com.yiyuankeyan.repository;

import com.yiyuankeyan.domain.entity.FundWarningRule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FundWarningRuleRepository extends JpaRepository<FundWarningRule, Long> {

    List<FundWarningRule> findAllByOrderByIdAsc();

    Optional<FundWarningRule> findByRuleType(String ruleType);
}

