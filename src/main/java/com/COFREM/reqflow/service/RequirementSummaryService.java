package com.COFREM.reqflow.service;

import com.COFREM.reqflow.dto.*;
import com.COFREM.reqflow.entity.Requirement;
import com.COFREM.reqflow.repository.RequirementFormalizationRepository;
import com.COFREM.reqflow.repository.RequirementRepository;
import com.COFREM.reqflow.repository.RequirementSignatureRepository;
import com.COFREM.reqflow.repository.RequirementStatusHistoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RequirementSummaryService {

    private final RequirementRepository requirementRepository;
    private final RequirementFormalizationRepository formalizationRepository;
    private final RequirementSignatureRepository signatureRepository;
    private final RequirementStatusHistoryRepository historyRepository;

    public RequirementSummaryService(RequirementRepository requirementRepository,
                                     RequirementFormalizationRepository formalizationRepository,
                                     RequirementSignatureRepository signatureRepository,
                                     RequirementStatusHistoryRepository historyRepository) {
        this.requirementRepository = requirementRepository;
        this.formalizationRepository = formalizationRepository;
        this.signatureRepository = signatureRepository;
        this.historyRepository = historyRepository;
    }

    public RequirementSummaryResponse getSummary(Long requirementId) {
        Requirement requirement = requirementRepository.findById(requirementId)
                .orElseThrow(() -> new RuntimeException(
                        "Requerimiento no encontrado con id: " + requirementId));

        RequirementFormalizationResponse formalizationResponse = formalizationRepository
                .findByRequirementId(requirementId)
                .map(RequirementFormalizationMapper::toResponse)
                .orElse(null);

        List<RequirementSignatureResponse> signatures = signatureRepository
                .findByRequirementId(requirementId)
                .stream()
                .map(RequirementSignatureMapper::toResponse)
                .toList();

        List<RequirementStatusHistoryResponse> statusHistory = historyRepository
                .findByRequirementIdOrderByChangedAtAsc(requirementId)
                .stream()
                .map(RequirementStatusHistoryMapper::toResponse)
                .toList();

        return RequirementSummaryResponse.builder()
                .requirement(RequirementMapper.toResponse(requirement))
                .formalization(formalizationResponse)
                .signatures(signatures)
                .statusHistory(statusHistory)
                .build();
    }
}