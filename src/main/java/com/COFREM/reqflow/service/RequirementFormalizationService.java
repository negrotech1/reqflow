package com.COFREM.reqflow.service;

import com.COFREM.reqflow.entity.Requirement;
import com.COFREM.reqflow.entity.RequirementFormalization;
import com.COFREM.reqflow.enums.InternalStatus;
import com.COFREM.reqflow.enums.RequirementPhase;
import com.COFREM.reqflow.exception.InvalidStateException;
import com.COFREM.reqflow.exception.ResourceNotFoundException;
import com.COFREM.reqflow.repository.RequirementFormalizationRepository;
import com.COFREM.reqflow.repository.RequirementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RequirementFormalizationService {

    private final RequirementFormalizationRepository formalizationRepository;
    private final RequirementRepository requirementRepository;
    private final RequirementStatusHistoryService historyService;

    public RequirementFormalizationService(RequirementFormalizationRepository formalizationRepository,
                                           RequirementRepository requirementRepository,
                                           RequirementStatusHistoryService historyService) {
        this.formalizationRepository = formalizationRepository;
        this.requirementRepository = requirementRepository;
        this.historyService = historyService;
    }

    public RequirementFormalization findByRequirementId(Long requirementId) {
        return formalizationRepository.findByRequirementId(requirementId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Formalización no encontrada para el requerimiento con id: " + requirementId));
    }

    @Transactional
    public RequirementFormalization create(Long requirementId, RequirementFormalization formalization) {
        Requirement requirement = requirementRepository.findById(requirementId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Requerimiento no encontrado con id: " + requirementId));

        if (formalizationRepository.findByRequirementId(requirementId).isPresent()) {
            throw new InvalidStateException("El requerimiento ya tiene una formalización");
        }

        InternalStatus previousStatus = requirement.getInternalStatus();

        formalization.setRequirement(requirement);

        // Cambio de fase BPMN
        requirement.setPhase(RequirementPhase.REQUIREMENTS_GATHERING);

        // Estado operativo actual
        requirement.setInternalStatus(InternalStatus.PENDING_REQUESTER_SIGNATURE);
        requirementRepository.save(requirement);

        RequirementFormalization savedFormalization = formalizationRepository.save(formalization);

        historyService.create(
                requirement.getId(),
                previousStatus,
                InternalStatus.PENDING_REQUESTER_SIGNATURE,
                requirement.getCoordinatorUser(),
                "Formalización creada"
        );

        return savedFormalization;
    }
}