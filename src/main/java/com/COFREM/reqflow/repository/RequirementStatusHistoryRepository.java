package com.COFREM.reqflow.repository;

import com.COFREM.reqflow.entity.RequirementStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RequirementStatusHistoryRepository extends JpaRepository<RequirementStatusHistory, Long> {

    List<RequirementStatusHistory> findByRequirementIdOrderByChangedAtAsc(Long requirementId);

}