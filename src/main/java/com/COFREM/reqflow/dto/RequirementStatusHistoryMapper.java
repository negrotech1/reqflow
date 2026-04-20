package com.COFREM.reqflow.dto;

import com.COFREM.reqflow.entity.RequirementStatusHistory;

public class RequirementStatusHistoryMapper {

    private RequirementStatusHistoryMapper() {
    }

    public static RequirementStatusHistoryResponse toResponse(RequirementStatusHistory history) {
        return RequirementStatusHistoryResponse.builder()
                .id(history.getId())
                .requirementId(history.getRequirementId())
                .previousStatus(history.getPreviousStatus())
                .newStatus(history.getNewStatus())
                .changedBy(history.getChangedBy())
                .changeComment(history.getChangeComment())
                .changedAt(history.getChangedAt())
                .build();
    }
}