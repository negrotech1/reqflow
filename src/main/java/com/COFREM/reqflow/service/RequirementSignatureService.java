package com.COFREM.reqflow.service;

import com.COFREM.reqflow.entity.Requirement;
import com.COFREM.reqflow.entity.RequirementSignature;
import com.COFREM.reqflow.enums.InternalStatus;
import com.COFREM.reqflow.enums.RequirementPhase;
import com.COFREM.reqflow.enums.RequirementStatusFlow;
import com.COFREM.reqflow.exception.InvalidStateException;
import com.COFREM.reqflow.exception.ResourceNotFoundException;
import com.COFREM.reqflow.repository.RequirementRepository;
import com.COFREM.reqflow.repository.RequirementSignatureRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RequirementSignatureService {

    private final RequirementSignatureRepository signatureRepository;
    private final RequirementRepository requirementRepository;
    private final RequirementStatusHistoryService historyService;

    public RequirementSignatureService(RequirementSignatureRepository signatureRepository,
                                       RequirementRepository requirementRepository,
                                       RequirementStatusHistoryService historyService) {
        this.signatureRepository = signatureRepository;
        this.requirementRepository = requirementRepository;
        this.historyService = historyService;
    }

    public List<RequirementSignature> findByRequirementId(Long requirementId) {
        return signatureRepository.findByRequirementId(requirementId);
    }

    @Transactional
    public RequirementSignature signRequester(Long requirementId, RequirementSignature signature) {
        Requirement requirement = requirementRepository.findById(requirementId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Requerimiento no encontrado con id: " + requirementId));

        InternalStatus previousStatus = requirement.getInternalStatus();

        if (!RequirementStatusFlow.isValidTransition(
                previousStatus,
                InternalStatus.PENDING_MANAGER_SIGNATURE)) {
            throw new InvalidStateException("Transición de estado no permitida");
        }

        signature.setRequirementId(requirementId);
        signature.setSignerRole("REQUESTER");
        signature.setAccepted(true);

        RequirementSignature savedSignature = signatureRepository.save(signature);

        requirement.setInternalStatus(InternalStatus.PENDING_MANAGER_SIGNATURE);
        requirementRepository.save(requirement);

        historyService.create(
                requirementId,
                previousStatus,
                InternalStatus.PENDING_MANAGER_SIGNATURE,
                signature.getSignerName(),
                signature.getComments()
        );

        return savedSignature;
    }

    @Transactional
    public RequirementSignature signManager(Long requirementId, RequirementSignature signature) {
        Requirement requirement = requirementRepository.findById(requirementId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Requerimiento no encontrado con id: " + requirementId));

        InternalStatus previousStatus = requirement.getInternalStatus();

        if (!RequirementStatusFlow.isValidTransition(
                previousStatus,
                InternalStatus.PENDING_COMMITTEE_DECISION)) {
            throw new InvalidStateException("Transición de estado no permitida");
        }

        signature.setRequirementId(requirementId);
        signature.setSignerRole("MANAGER");
        signature.setAccepted(true);

        RequirementSignature savedSignature = signatureRepository.save(signature);

        requirement.setPhase(RequirementPhase.COMMITTEE_EVALUATION);
        requirement.setInternalStatus(InternalStatus.PENDING_COMMITTEE_DECISION);
        requirementRepository.save(requirement);

        historyService.create(
                requirementId,
                previousStatus,
                InternalStatus.PENDING_COMMITTEE_DECISION,
                signature.getSignerName(),
                signature.getComments()
        );

        return savedSignature;
    }

    @Transactional
    public RequirementSignature signAnalyst(Long requirementId, RequirementSignature signature) {
        throw new InvalidStateException(
                "La firma individual del analista ya no aplica en el flujo actual. El analista participa mediante la decisión del comité.");
    }

    @Transactional
    public RequirementSignature rejectManager(Long requirementId, RequirementSignature signature) {
        Requirement requirement = requirementRepository.findById(requirementId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Requerimiento no encontrado con id: " + requirementId));

        InternalStatus previousStatus = requirement.getInternalStatus();

        if (previousStatus != InternalStatus.PENDING_MANAGER_SIGNATURE) {
            throw new InvalidStateException("El requerimiento no está en estado PENDING_MANAGER_SIGNATURE");
        }

        signature.setRequirementId(requirementId);
        signature.setSignerRole("MANAGER");
        signature.setAccepted(false);

        RequirementSignature savedSignature = signatureRepository.save(signature);

        requirement.setPhase(RequirementPhase.REQUIREMENTS_GATHERING);
        requirement.setInternalStatus(InternalStatus.RETURNED_FOR_ADJUSTMENT);
        requirementRepository.save(requirement);

        historyService.create(
                requirementId,
                previousStatus,
                InternalStatus.RETURNED_FOR_ADJUSTMENT,
                signature.getSignerName(),
                signature.getComments()
        );

        return savedSignature;
    }
}