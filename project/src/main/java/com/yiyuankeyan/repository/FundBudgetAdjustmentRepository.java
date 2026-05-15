package com.yiyuankeyan.repository;

import com.yiyuankeyan.domain.entity.FundBudgetAdjustment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FundBudgetAdjustmentRepository extends JpaRepository<FundBudgetAdjustment, Long> {

    List<FundBudgetAdjustment> findByBudgetIdOrderByIdDesc(Long budgetId);
}

