package com.COFREM.reqflow.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RequirementSignatureRequest {

    @NotBlank(message = "El nombre del firmante es obligatorio")
    private String signerName;

    private String comments;
}
