package com.COFREM.reqflow.service;

import com.COFREM.reqflow.entity.Requirement;
import com.COFREM.reqflow.entity.RequirementCommitteeDecision;

import com.COFREM.reqflow.enums.InternalStatus;
import com.COFREM.reqflow.enums.RequirementPhase;
import com.COFREM.reqflow.exception.InvalidStateException;
import com.COFREM.reqflow.exception.ResourceNotFoundException;
import com.COFREM.reqflow.repository.RequirementCommitteeDecisionRepository;
import com.COFREM.reqflow.repository.RequirementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RequirementCommitteeDecisionService {

    private final RequirementCommitteeDecisionRepository committeeDecisionRepository;
    private final RequirementRepository requirementRepository;
    private final RequirementStatusHistoryService historyService;

    public RequirementCommitteeDecisionService(RequirementCommitteeDecisionRepository committeeDecisionRepository,
            RequirementRepository requirementRepository,
            RequirementStatusHistoryService historyService) {
        this.committeeDecisionRepository = committeeDecisionRepository;
        this.requirementRepository = requirementRepository;
        this.historyService = historyService;
    }

    public List<RequirementCommitteeDecision> findByRequirementId(Long requirementId) {
        return committeeDecisionRepository.findByRequirementIdOrderByDecidedAtAsc(requirementId);
    }

    @Transactional
    public RequirementCommitteeDecision decide(Long requirementId,
            RequirementCommitteeDecision committeeDecision) {

        Requirement requirement = requirementRepository.findById(requirementId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Requerimiento no encontrado con id: " + requirementId));

        InternalStatus previousStatus = requirement.getInternalStatus();

        if (requirement.getPhase() != RequirementPhase.COMMITTEE_EVALUATION) {
            throw new InvalidStateException(
                    "El requerimiento no está en fase COMMITTEE_EVALUATION");
        }

        if (requirement.getInternalStatus() != InternalStatus.PENDING_COMMITTEE_DECISION) {
            throw new InvalidStateException(
                    "El requerimiento no está en estado PENDING_COMMITTEE_DECISION");
        }

        committeeDecision.setRequirementId(requirementId);

        switch (committeeDecision.getDecision()) {

            case APPROVED:
                requirement.setPhase(RequirementPhase.PRIORITIZATION);
                requirement.setInternalStatus(InternalStatus.COMMITTEE_APPROVED);
                break;

            case REJECTED:
                requirement.setInternalStatus(InternalStatus.COMMITTEE_REJECTED);
                break;

            case RETURNED_FOR_ADJUSTMENT:
                requirement.setPhase(RequirementPhase.REQUIREMENTS_GATHERING);
                requirement.setInternalStatus(InternalStatus.RETURNED_FOR_ADJUSTMENT);
                break;
        }

        requirementRepository.save(requirement);

        historyService.create(
                requirementId,
                previousStatus,
                requirement.getInternalStatus(),
                committeeDecision.getCoordinatorUser(),
                committeeDecision.getComments());

        return committeeDecisionRepository.save(committeeDecision);
    }
}

