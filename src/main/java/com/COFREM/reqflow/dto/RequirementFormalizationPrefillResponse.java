package com.COFREM.reqflow.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class RequirementFormalizationPrefillResponse {

    private Long requirementId;

    // Datos del solicitante
    private String requesterName;
    private String requesterEmail;
    private String requesterPosition;
    private String requesterDepartment;
    private String requesterPhone;
    private String requestDate;

    // Datos de la solicitud
    private String title;
    private String priority;
    private String moduleName;
    private String systemName;
    private String requestType;
    private String requestTypeOther;
    private String dueDate;

    // Bloques de formalización
    private String currentProcess;
    private String formalDescription;
    private String justification;

    // Complementarios
    private String observations;
    private String graphicInformation;
}