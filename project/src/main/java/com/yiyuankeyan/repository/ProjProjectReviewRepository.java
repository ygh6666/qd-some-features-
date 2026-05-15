package com.yiyuankeyan.repository;

import com.yiyuankeyan.domain.entity.ProjProjectReview;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProjProjectReviewRepository extends JpaRepository<ProjProjectReview, Long> {

    List<ProjProjectReview> findByProjectIdOrderByCreatedAtAsc(Long projectId);

    Optional<ProjProjectReview> findFirstByProjectIdOrderByIdDesc(Long projectId);

    void deleteByProjectId(Long projectId);
}
