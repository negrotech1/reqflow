package com.COFREM.reqflow.repository;

import com.COFREM.reqflow.entity.RequirementFormalization;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RequirementFormalizationRepository extends JpaRepository<RequirementFormalization, Long> {

    Optional<RequirementFormalization> findByRequirementId(Long requirementId);

}
