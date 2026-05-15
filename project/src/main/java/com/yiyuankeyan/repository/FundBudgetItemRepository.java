package com.yiyuankeyan.repository;

import com.yiyuankeyan.domain.entity.FundBudgetItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FundBudgetItemRepository extends JpaRepository<FundBudgetItem, Long> {

    List<FundBudgetItem> findByBudgetIdOrderBySortOrderAscIdAsc(Long budgetId);

    void deleteByBudgetId(Long budgetId);
}

