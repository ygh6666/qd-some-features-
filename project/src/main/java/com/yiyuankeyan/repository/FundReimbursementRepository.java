package com.yiyuankeyan.repository;

import com.yiyuankeyan.domain.entity.FundReimbursement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FundReimbursementRepository extends JpaRepository<FundReimbursement, Long> {

    List<FundReimbursement> findAllByOrderByIdDesc();

    List<FundReimbursement> findByProjectIdOrderByIdDesc(Long projectId);

    Optional<FundReimbursement> findByCode(String code);
}
