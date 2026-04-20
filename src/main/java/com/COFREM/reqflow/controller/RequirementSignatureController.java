package com.COFREM.reqflow.controller;

import com.COFREM.reqflow.dto.RequirementSignatureMapper;
import com.COFREM.reqflow.dto.RequirementSignatureRequest;
import com.COFREM.reqflow.dto.RequirementSignatureResponse;
import com.COFREM.reqflow.entity.RequirementSignature;
import com.COFREM.reqflow.service.RequirementSignatureService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import com.COFREM.reqflow.dto.RequirementRejectionRequest;

import java.util.List;

@RestController
@RequestMapping("/api/requirements/{requirementId}/signatures")
@CrossOrigin(origins = "*")
public class RequirementSignatureController {

    private final RequirementSignatureService signatureService;

    public RequirementSignatureController(RequirementSignatureService signatureService) {
        this.signatureService = signatureService;
    }

    @GetMapping
    public List<RequirementSignatureResponse> getByRequirementId(@PathVariable Long requirementId) {
        return signatureService.findByRequirementId(requirementId)
                .stream()
                .map(RequirementSignatureMapper::toResponse)
                .toList();
    }

    @PostMapping("/requester")
    public RequirementSignatureResponse signRequester(@PathVariable Long requirementId,
            @Valid @RequestBody RequirementSignatureRequest request) {
        RequirementSignature signature = new RequirementSignature();
        signature.setSignerName(request.getSignerName());
        signature.setComments(request.getComments());

        return RequirementSignatureMapper.toResponse(
                signatureService.signRequester(requirementId, signature));
    }

    @PostMapping("/manager")
    public RequirementSignatureResponse signManager(@PathVariable Long requirementId,
            @Valid @RequestBody RequirementSignatureRequest request) {
        RequirementSignature signature = new RequirementSignature();
        signature.setSignerName(request.getSignerName());
        signature.setComments(request.getComments());

        return RequirementSignatureMapper.toResponse(
                signatureService.signManager(requirementId, signature));
    }

    @PostMapping("/analyst")
    public RequirementSignatureResponse signAnalyst(@PathVariable Long requirementId,
            @Valid @RequestBody RequirementSignatureRequest request) {
        RequirementSignature signature = new RequirementSignature();
        signature.setSignerName(request.getSignerName());
        signature.setComments(request.getComments());

        return RequirementSignatureMapper.toResponse(
                signatureService.signAnalyst(requirementId, signature));
    }

    @PostMapping("/manager/reject")
    public RequirementSignatureResponse rejectManager(@PathVariable Long requirementId,
            @Valid @RequestBody RequirementRejectionRequest request) {
        RequirementSignature signature = new RequirementSignature();
        signature.setSignerName(request.getSignerName());
        signature.setComments(request.getComments());

        return RequirementSignatureMapper.toResponse(
                signatureService.rejectManager(requirementId, signature));
    }
}