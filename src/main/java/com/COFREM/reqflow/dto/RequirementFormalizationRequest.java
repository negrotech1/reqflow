package com.COFREM.reqflow.dto;

import com.COFREM.reqflow.enums.RequestType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class RequirementFormalizationRequest {

    @NotBlank(message = "El módulo es obligatorio")
    private String moduleName;

    @NotBlank(message = "El sistema es obligatorio")
    private String systemName;

    @NotNull(message = "El tipo de solicitud es obligatorio")
    private RequestType requestType;

    private String requestTypeOther;

    @NotNull(message = "La fecha límite es obligatoria")
    private LocalDate dueDate;

    @NotBlank(message = "El proceso actual es obligatorio")
    private String currentProcess;

    @NotBlank(message = "La descripción formal es obligatoria")
    private String formalDescription;

    @NotBlank(message = "La justificación es obligatoria")
    private String justification;

    private String coordinatorNotes;
}