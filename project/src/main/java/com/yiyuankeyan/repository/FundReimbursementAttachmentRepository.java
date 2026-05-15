package com.yiyuankeyan.repository;

import com.yiyuankeyan.domain.entity.FundReimbursementAttachment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FundReimbursementAttachmentRepository extends JpaRepository<FundReimbursementAttachment, Long> {

    List<FundReimbursementAttachment> findByReimbursementIdOrderByIdDesc(Long reimbursementId);

    void deleteByReimbursementId(Long reimbursementId);
}

