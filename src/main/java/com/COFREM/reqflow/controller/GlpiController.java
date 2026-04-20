package com.COFREM.reqflow.controller;

import com.COFREM.reqflow.dto.RequirementMapper;
import com.COFREM.reqflow.dto.RequirementResponse;
import com.COFREM.reqflow.service.RequirementService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/glpi")
@CrossOrigin(origins = "*")
public class GlpiController {

    private final RequirementService requirementService;

    public GlpiController(RequirementService requirementService) {
        this.requirementService = requirementService;
    }

    @PostMapping("/import/{glpiId}")
    public RequirementResponse importFromGlpi(@PathVariable Long glpiId) {
        return RequirementMapper.toResponse(
                requirementService.createFromGlpi(glpiId)
        );
    }
}