package com.COFREM.reqflow.service;

import com.COFREM.reqflow.entity.Requirement;
import com.COFREM.reqflow.entity.RequirementPrioritization;
import com.COFREM.reqflow.enums.InternalStatus;
import com.COFREM.reqflow.enums.RequirementPhase;
import com.COFREM.reqflow.exception.InvalidStateException;
import com.COFREM.reqflow.exception.ResourceNotFoundException;
import com.COFREM.reqflow.repository.RequirementPrioritizationRepository;
import com.COFREM.reqflow.repository.RequirementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RequirementPrioritizationService {

    private final RequirementPrioritizationRepository prioritizationRepository;
    private final RequirementRepository requirementRepository;
    private final RequirementStatusHistoryService historyService;

    public RequirementPrioritizationService(RequirementPrioritizationRepository prioritizationRepository,
                                            RequirementRepository requirementRepository,
                                            RequirementStatusHistoryService historyService) {
        this.prioritizationRepository = prioritizationRepository;
        this.requirementRepository = requirementRepository;
        this.historyService = historyService;
    }

    public RequirementPrioritization findByRequirementId(Long requirementId) {
        return prioritizationRepository.findByRequirementId(requirementId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Priorización no encontrada para el requerimiento con id: " + requirementId));
    }

    @Transactional
    public RequirementPrioritization create(Long requirementId, RequirementPrioritization prioritization) {
        Requirement requirement = requirementRepository.findById(requirementId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Requerimiento no encontrado con id: " + requirementId));

        if (prioritizationRepository.findByRequirementId(requirementId).isPresent()) {
            throw new InvalidStateException("El requerimiento ya tiene una priorización registrada");
        }

        if (requirement.getPhase() != RequirementPhase.PRIORITIZATION) {
            throw new InvalidStateException("El requerimiento no está en fase PRIORITIZATION");
        }

        if (requirement.getInternalStatus() != InternalStatus.COMMITTEE_APPROVED) {
            throw new InvalidStateException("El requerimiento no está en estado COMMITTEE_APPROVED");
        }

        InternalStatus previousStatus = requirement.getInternalStatus();

        prioritization.setRequirementId(requirementId);

        requirement.setPhase(RequirementPhase.DEVELOPMENT);
        requirement.setInternalStatus(InternalStatus.PENDING_DEVELOPER_ASSIGNMENT);
        requirementRepository.save(requirement);

        historyService.create(
                requirementId,
                previousStatus,
                InternalStatus.PENDING_DEVELOPER_ASSIGNMENT,
                prioritization.getPrioritizedBy(),
                prioritization.getPlanningComments()
        );

        return prioritizationRepository.save(prioritization);
    }
}