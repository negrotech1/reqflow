package com.COFREM.reqflow.dto;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class RequirementSummaryResponse {

    private RequirementResponse requirement;
    private RequirementFormalizationResponse formalization;
    private List<RequirementSignatureResponse> signatures;
    private List<RequirementStatusHistoryResponse> statusHistory;
}
