package com.COFREM.reqflow.controller;

import com.COFREM.reqflow.dto.RequirementCommitteeDecisionRequest;
import com.COFREM.reqflow.entity.RequirementCommitteeDecision;
import com.COFREM.reqflow.service.RequirementCommitteeDecisionService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/requirements/{requirementId}/committee")
@CrossOrigin(origins = "*")
public class RequirementCommitteeDecisionController {

    private final RequirementCommitteeDecisionService committeeDecisionService;

    public RequirementCommitteeDecisionController(
            RequirementCommitteeDecisionService committeeDecisionService
    ) {
        this.committeeDecisionService = committeeDecisionService;
    }

    @PostMapping("/decision")
    public RequirementCommitteeDecision decide(@PathVariable Long requirementId,
                                               @Valid @RequestBody RequirementCommitteeDecisionRequest request) {

        RequirementCommitteeDecision committeeDecision = RequirementCommitteeDecision.builder()
                .coordinatorUser(request.getCoordinatorUser())
                .managerUser(request.getManagerUser())
                .analystUser(request.getAnalystUser())
                .decision(request.getDecision())
                .comments(request.getComments())
                .build();

        return committeeDecisionService.decide(requirementId, committeeDecision);
    }
}