package com.COFREM.reqflow.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RequirementPrioritizationRequest {

    @NotBlank(message = "La prioridad final es obligatoria")
    private String finalPriority;

    @NotBlank(message = "El esfuerzo estimado es obligatorio")
    private String estimatedEffort;

    @NotBlank(message = "Los comentarios de planificación son obligatorios")
    private String planningComments;

    @NotBlank(message = "El usuario que prioriza es obligatorio")
    private String prioritizedBy;
}