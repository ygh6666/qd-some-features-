package com.yiyuankeyan.repository;

import com.yiyuankeyan.domain.entity.FundArrival;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FundArrivalRepository extends JpaRepository<FundArrival, Long> {

    List<FundArrival> findAllByOrderByIdDesc();

    List<FundArrival> findByProjectIdOrderByIdDesc(Long projectId);

    Optional<FundArrival> findByArrivalCode(String arrivalCode);
}

