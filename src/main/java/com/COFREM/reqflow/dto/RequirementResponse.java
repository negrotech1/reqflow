package com.COFREM.reqflow.dto;

import com.COFREM.reqflow.enums.InternalStatus;
import com.COFREM.reqflow.enums.RequirementPhase;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class RequirementResponse {

    private Long id;
    private Long glpiId;
    private String title;
    private String glpiStatus;
    private RequirementPhase phase;
    private InternalStatus internalStatus;

    private String requesterName;
    private String requesterEmail;

    private String coordinatorUser;
    private String leadProgrammerUser;
    private String analystUser;
    private String techManagerUser;
    private String developerUser;

    private String priority;
    private String description;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}