package com.COFREM.reqflow.dto;

import com.COFREM.reqflow.enums.InternalStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class RequirementStatusHistoryResponse {

    private Long id;
    private Long requirementId;
    private InternalStatus previousStatus;
    private InternalStatus newStatus;
    private String changedBy;
    private String changeComment;
    private LocalDateTime changedAt;
}
