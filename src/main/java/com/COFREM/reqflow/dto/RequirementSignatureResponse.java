package com.COFREM.reqflow.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class RequirementSignatureResponse {

    private Long id;
    private Long requirementId;
    private String signerName;
    private String signerRole;
    private LocalDateTime signedAt;
    private Boolean accepted;
    private String comments;
}