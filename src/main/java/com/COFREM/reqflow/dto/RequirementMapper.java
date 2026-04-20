package com.COFREM.reqflow.dto;

import com.COFREM.reqflow.entity.Requirement;

public class RequirementMapper {

    private RequirementMapper() {
    }

    public static RequirementResponse toResponse(Requirement requirement) {
    return RequirementResponse.builder()
            .id(requirement.getId())
            .glpiId(requirement.getGlpiId())
            .title(requirement.getTitle())
            .glpiStatus(requirement.getGlpiStatus())
            .phase(requirement.getPhase())
            .internalStatus(requirement.getInternalStatus())
            .requesterName(requirement.getRequesterName())
            .requesterEmail(requirement.getRequesterEmail())
            .coordinatorUser(requirement.getCoordinatorUser())
            .leadProgrammerUser(requirement.getLeadProgrammerUser())
            .analystUser(requirement.getAnalystUser())
            .techManagerUser(requirement.getTechManagerUser())
            .developerUser(requirement.getDeveloperUser())
            .priority(requirement.getPriority())
            .description(requirement.getDescription())
            .createdAt(requirement.getCreatedAt())
            .updatedAt(requirement.getUpdatedAt())
            .build();
}
}
