package com.COFREM.reqflow.repository;

import com.COFREM.reqflow.entity.RequirementCommitteeDecision;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RequirementCommitteeDecisionRepository extends JpaRepository<RequirementCommitteeDecision, Long> {

    List<RequirementCommitteeDecision> findByRequirementIdOrderByDecidedAtAsc(Long requirementId);
}
