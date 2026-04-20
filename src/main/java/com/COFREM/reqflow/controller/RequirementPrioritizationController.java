package com.COFREM.reqflow.controller;

import com.COFREM.reqflow.dto.RequirementPrioritizationRequest;
import com.COFREM.reqflow.entity.RequirementPrioritization;
import com.COFREM.reqflow.service.RequirementPrioritizationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/requirements/{requirementId}/prioritization")
@CrossOrigin(origins = "*")
public class RequirementPrioritizationController {

    private final RequirementPrioritizationService prioritizationService;

    public RequirementPrioritizationController(RequirementPrioritizationService prioritizationService) {
        this.prioritizationService = prioritizationService;
    }

    @PostMapping
    public RequirementPrioritization create(@PathVariable Long requirementId,
                                            @Valid @RequestBody RequirementPrioritizationRequest request) {

        RequirementPrioritization prioritization = RequirementPrioritization.builder()
                .requirementId(requirementId)
                .finalPriority(request.getFinalPriority())
                .estimatedEffort(request.getEstimatedEffort())
                .planningComments(request.getPlanningComments())
                .prioritizedBy(request.getPrioritizedBy())
                .build();

        return prioritizationService.create(requirementId, prioritization);
    }

    @GetMapping
    public RequirementPrioritization getByRequirementId(@PathVariable Long requirementId) {
        return prioritizationService.findByRequirementId(requirementId);
    }
}