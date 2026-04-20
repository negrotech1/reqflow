package com.COFREM.reqflow.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RequirementRejectionRequest {

    @NotBlank(message = "El nombre del firmante es obligatorio")
    private String signerName;

    @NotBlank(message = "El motivo del rechazo es obligatorio")
    private String comments;
}
