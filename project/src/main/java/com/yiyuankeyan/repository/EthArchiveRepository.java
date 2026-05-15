package com.yiyuankeyan.repository;

import com.yiyuankeyan.domain.entity.EthArchive;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EthArchiveRepository extends JpaRepository<EthArchive, Long> {

    Optional<EthArchive> findByApplicationId(Long applicationId);

    Optional<EthArchive> findFirstByArchiveNoStartingWithOrderByArchiveNoDesc(String prefix);

    boolean existsByArchiveNo(String archiveNo);

    List<EthArchive> findAllByOrderByIdDesc();
}
