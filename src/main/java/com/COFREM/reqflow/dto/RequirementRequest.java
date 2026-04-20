package com.COFREM.reqflow.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RequirementRequest {

    @NotNull(message = "El glpiId es obligatorio")
    private Long glpiId;

    @NotBlank(message = "El título es obligatorio")
    private String title;

    @NotBlank(message = "El estado GLPI es obligatorio")
    private String glpiStatus;

    @NotBlank(message = "El nombre del solicitante es obligatorio")
    private String requesterName;

    @NotBlank(message = "El correo del solicitante es obligatorio")
    private String requesterEmail;

    @NotBlank(message = "La prioridad es obligatoria")
    private String priority;

    @NotBlank(message = "La descripción es obligatoria")
    private String description;

    @NotBlank(message = "El coordinador es obligatorio")
    private String coordinatorUser;
}