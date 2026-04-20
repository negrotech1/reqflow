package com.COFREM.reqflow.dto;

import com.COFREM.reqflow.entity.RequirementFormalization;

public class RequirementFormalizationMapper {

    private RequirementFormalizationMapper() {
    }

    public static RequirementFormalizationResponse toResponse(RequirementFormalization formalization) {
        return RequirementFormalizationResponse.builder()
                .id(formalization.getId())
                .requirementId(formalization.getRequirement().getId())
                .moduleName(formalization.getModuleName())
                .systemName(formalization.getSystemName())
                .requestType(formalization.getRequestType())
                .requestTypeOther(formalization.getRequestTypeOther())
                .dueDate(formalization.getDueDate())
                .currentProcess(formalization.getCurrentProcess())
                .formalDescription(formalization.getFormalDescription())
                .justification(formalization.getJustification())
                .coordinatorNotes(formalization.getCoordinatorNotes())
                .createdAt(formalization.getCreatedAt())
                .updatedAt(formalization.getUpdatedAt())
                .build();
    }
}