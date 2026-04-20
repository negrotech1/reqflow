package com.COFREM.reqflow.controller;

import com.COFREM.reqflow.dto.RequirementStatusHistoryMapper;
import com.COFREM.reqflow.dto.RequirementStatusHistoryResponse;
import com.COFREM.reqflow.service.RequirementStatusHistoryService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/requirements/{requirementId}/status-history")
@CrossOrigin(origins = "*")
public class RequirementStatusHistoryController {

    private final RequirementStatusHistoryService historyService;

    public RequirementStatusHistoryController(RequirementStatusHistoryService historyService) {
        this.historyService = historyService;
    }

    @GetMapping
    public List<RequirementStatusHistoryResponse> getByRequirementId(@PathVariable Long requirementId) {
        return historyService.findByRequirementId(requirementId)
                .stream()
                .map(RequirementStatusHistoryMapper::toResponse)
                .toList();
    }
}
