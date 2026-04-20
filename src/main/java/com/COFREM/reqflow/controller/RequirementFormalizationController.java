package com.COFREM.reqflow.controller;

import com.COFREM.reqflow.dto.RequirementFormalizationMapper;
import com.COFREM.reqflow.dto.RequirementFormalizationRequest;
import com.COFREM.reqflow.dto.RequirementFormalizationResponse;
import com.COFREM.reqflow.entity.RequirementFormalization;
import com.COFREM.reqflow.service.RequirementFormalizationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/requirements/{requirementId}/formalization")
@CrossOrigin(origins = "*")
public class RequirementFormalizationController {

    private final RequirementFormalizationService formalizationService;

    public RequirementFormalizationController(RequirementFormalizationService formalizationService) {
        this.formalizationService = formalizationService;
    }

    @GetMapping
    public RequirementFormalizationResponse getByRequirementId(@PathVariable Long requirementId) {
        return RequirementFormalizationMapper.toResponse(
                formalizationService.findByRequirementId(requirementId)
        );
    }

    @PostMapping
    public RequirementFormalizationResponse create(@PathVariable Long requirementId,
                                                   @Valid @RequestBody RequirementFormalizationRequest request) {
        RequirementFormalization formalization = new RequirementFormalization();
        formalization.setModuleName(request.getModuleName());
        formalization.setSystemName(request.getSystemName());
        formalization.setRequestType(request.getRequestType());
        formalization.setRequestTypeOther(request.getRequestTypeOther());
        formalization.setDueDate(request.getDueDate());
        formalization.setCurrentProcess(request.getCurrentProcess());
        formalization.setFormalDescription(request.getFormalDescription());
        formalization.setJustification(request.getJustification());
        formalization.setCoordinatorNotes(request.getCoordinatorNotes());

        return RequirementFormalizationMapper.toResponse(
                formalizationService.create(requirementId, formalization)
        );
    }
}