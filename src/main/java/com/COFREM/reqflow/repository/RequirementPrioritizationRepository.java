package com.COFREM.reqflow.repository;

import com.COFREM.reqflow.entity.RequirementPrioritization;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RequirementPrioritizationRepository extends JpaRepository<RequirementPrioritization, Long> {

    Optional<RequirementPrioritization> findByRequirementId(Long requirementId);
}