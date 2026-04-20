package com.COFREM.reqflow.controller;

import com.COFREM.reqflow.dto.RequirementSummaryResponse;
import com.COFREM.reqflow.service.RequirementSummaryService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/requirements")
@CrossOrigin(origins = "*")
public class RequirementSummaryController {

    private final RequirementSummaryService summaryService;

    public RequirementSummaryController(RequirementSummaryService summaryService) {
        this.summaryService = summaryService;
    }

    @GetMapping("/{id}/summary")
    public RequirementSummaryResponse getSummary(@PathVariable Long id) {
        return summaryService.getSummary(id);
    }
}
