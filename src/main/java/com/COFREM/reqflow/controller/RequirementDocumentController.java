package com.COFREM.reqflow.controller;

import com.COFREM.reqflow.service.RequirementDocumentService;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/requirements")
@CrossOrigin(origins = "*")
public class RequirementDocumentController {

    private final RequirementDocumentService requirementDocumentService;

    public RequirementDocumentController(RequirementDocumentService requirementDocumentService) {
        this.requirementDocumentService = requirementDocumentService;
    }

    @GetMapping(value = "/{id}/document/html", produces = MediaType.TEXT_HTML_VALUE)
    public String generateFinalHtml(@PathVariable Long id) {
        return requirementDocumentService.generateFinalHtml(id);
    }

    @GetMapping(value = "/{id}/document/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> generateFinalPdf(@PathVariable Long id) {
        byte[] pdfBytes = requirementDocumentService.generateFinalPdf(id);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(
                ContentDisposition.attachment()
                        .filename("requerimiento-" + id + ".pdf")
                        .build()
        );

        return ResponseEntity.ok()
                .headers(headers)
                .body(pdfBytes);
    }
}
