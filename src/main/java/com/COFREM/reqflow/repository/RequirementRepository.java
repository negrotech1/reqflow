package com.COFREM.reqflow.repository;

import com.COFREM.reqflow.entity.Requirement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RequirementRepository extends JpaRepository<Requirement, Long> {

    Optional<Requirement> findByGlpiId(Long glpiId);

}
