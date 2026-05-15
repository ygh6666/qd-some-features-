package com.yiyuankeyan.repository;

import com.yiyuankeyan.domain.entity.ProjProjectRemind;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface ProjProjectRemindRepository extends JpaRepository<ProjProjectRemind, Long> {

    List<ProjProjectRemind> findByProjectIdAndRemindTypeAndCreatedAtAfterOrderByCreatedAtDesc(
            Long projectId, String remindType, LocalDateTime after);

    List<ProjProjectRemind> findByProjectIdOrderByCreatedAtDesc(Long projectId);
}
