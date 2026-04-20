package com.COFREM.reqflow.dto;

import com.COFREM.reqflow.entity.RequirementSignature;

public class RequirementSignatureMapper {

    private RequirementSignatureMapper() {
    }

    public static RequirementSignatureResponse toResponse(RequirementSignature signature) {
        return RequirementSignatureResponse.builder()
                .id(signature.getId())
                .requirementId(signature.getRequirementId())
                .signerName(signature.getSignerName())
                .signerRole(signature.getSignerRole())
                .signedAt(signature.getSignedAt())
                .accepted(signature.getAccepted())
                .comments(signature.getComments())
                .build();
    }
}