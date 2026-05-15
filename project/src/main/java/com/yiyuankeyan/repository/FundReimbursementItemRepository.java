package com.yiyuankeyan.repository;

import com.yiyuankeyan.domain.entity.FundReimbursementItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FundReimbursementItemRepository extends JpaRepository<FundReimbursementItem, Long> {

    List<FundReimbursementItem> findByReimbursementIdOrderBySortOrderAscIdAsc(Long reimbursementId);

    void deleteByReimbursementId(Long reimbursementId);
}

