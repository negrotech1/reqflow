package com.COFREM.reqflow.controller;

import com.COFREM.reqflow.dto.RequirementMapper;
import com.COFREM.reqflow.dto.RequirementRequest;
import com.COFREM.reqflow.dto.RequirementResponse;
import com.COFREM.reqflow.entity.Requirement;
import com.COFREM.reqflow.service.RequirementService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import com.COFREM.reqflow.dto.RequirementFormalizationPrefillResponse;

import java.util.List;

@RestController
@RequestMapping("/api/requirements")
@CrossOrigin(origins = "*")
public class RequirementController {

    private final RequirementService requirementService;

    public RequirementController(RequirementService requirementService) {
        this.requirementService = requirementService;
    }

    @GetMapping
    public List<RequirementResponse> getAll() {
        return requirementService.findAll()
                .stream()
                .map(RequirementMapper::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public RequirementResponse getById(@PathVariable Long id) {
        return RequirementMapper.toResponse(requirementService.findById(id));
    }

    @GetMapping("/{id}/formalization/prefill")
    public RequirementFormalizationPrefillResponse getFormalizationPrefill(@PathVariable Long id) {
        return requirementService.getFormalizationPrefill(id);
    }

    @PostMapping
    public RequirementResponse create(@Valid @RequestBody RequirementRequest request) {
        Requirement requirement = new Requirement();
        requirement.setGlpiId(request.getGlpiId());
        requirement.setTitle(request.getTitle());
        requirement.setGlpiStatus(request.getGlpiStatus());
        requirement.setRequesterName(request.getRequesterName());
        requirement.setRequesterEmail(request.getRequesterEmail());
        requirement.setPriority(request.getPriority());
        requirement.setDescription(request.getDescription());
        requirement.setCoordinatorUser(request.getCoordinatorUser());

        return RequirementMapper.toResponse(requirementService.create(requirement));
    }

    @PatchMapping("/{id}/assign-developer")
    public RequirementResponse assignDeveloper(@PathVariable Long id,
            @RequestParam String developerUser) {
        return RequirementMapper.toResponse(requirementService.assignDeveloper(id, developerUser));
    }
}