package com.COFREM.reqflow.dto;

import com.COFREM.reqflow.enums.CommitteeDecision;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RequirementCommitteeDecisionRequest {

    @NotBlank
    private String coordinatorUser;

    @NotBlank
    private String managerUser;

    @NotBlank
    private String analystUser;

    @NotNull
    private CommitteeDecision decision;

    @NotBlank
    private String comments;
}
