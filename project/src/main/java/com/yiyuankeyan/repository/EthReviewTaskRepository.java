package com.yiyuankeyan.repository;

import com.yiyuankeyan.domain.entity.EthReviewTask;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EthReviewTaskRepository extends JpaRepository<EthReviewTask, Long> {

    List<EthReviewTask> findByApplicationIdOrderByIdDesc(Long applicationId);

    List<EthReviewTask> findByReviewerIdOrderByIdDesc(Long reviewerId);

    List<EthReviewTask> findByReviewerNameOrderByIdDesc(String reviewerName);

    long countByReviewerIdAndStatus(Long reviewerId, String status);

    void deleteByApplicationId(Long applicationId);
}

