package com.yiyuankeyan.repository;

import com.yiyuankeyan.domain.entity.FundBudget;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FundBudgetRepository extends JpaRepository<FundBudget, Long> {

    List<FundBudget> findAllByOrderByIdDesc();

    List<FundBudget> findByProjectIdOrderByIdDesc(Long projectId);

    Optional<FundBudget> findTopByProjectIdAndYearOrderByIdDesc(Long projectId, Integer year);
}
