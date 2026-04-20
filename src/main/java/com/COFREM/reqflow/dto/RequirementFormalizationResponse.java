package com.COFREM.reqflow.dto;

import com.COFREM.reqflow.enums.RequestType;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Builder
public class RequirementFormalizationResponse {

    private Long id;
    private Long requirementId;
    private String moduleName;
    private String systemName;
    private RequestType requestType;
    private String requestTypeOther;
    private LocalDate dueDate;
    private String currentProcess;
    private String formalDescription;
    private String justification;
    private String coordinatorNotes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}