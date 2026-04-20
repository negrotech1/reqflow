package com.COFREM.reqflow.service;

import com.COFREM.reqflow.dto.RequirementFormalizationResponse;
import com.COFREM.reqflow.dto.RequirementSignatureResponse;
import com.COFREM.reqflow.dto.RequirementStatusHistoryResponse;
import com.COFREM.reqflow.dto.RequirementSummaryResponse;
import com.COFREM.reqflow.entity.RequirementCommitteeDecision;
import com.COFREM.reqflow.enums.CommitteeDecision;
import com.COFREM.reqflow.enums.InternalStatus;
import com.COFREM.reqflow.exception.InvalidStateException;
import com.COFREM.reqflow.repository.RequirementCommitteeDecisionRepository;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
public class RequirementDocumentService {

    private final RequirementSummaryService requirementSummaryService;
    private final RequirementCommitteeDecisionRepository committeeDecisionRepository;

    public RequirementDocumentService(RequirementSummaryService requirementSummaryService,
                                      RequirementCommitteeDecisionRepository committeeDecisionRepository) {
        this.requirementSummaryService = requirementSummaryService;
        this.committeeDecisionRepository = committeeDecisionRepository;
    }

    public String generateFinalHtml(Long requirementId) {
        RequirementSummaryResponse summary = requirementSummaryService.getSummary(requirementId);

        if (summary.getRequirement() == null) {
            throw new InvalidStateException("No existe información del requerimiento");
        }

        if (summary.getRequirement().getInternalStatus() != InternalStatus.FORMALIZED_ASSIGNED) {
            throw new InvalidStateException(
                    "No se puede generar el documento final porque el requerimiento no está en estado FORMALIZED_ASSIGNED");
        }

        if (summary.getFormalization() == null) {
            throw new InvalidStateException("No existe formalización para este requerimiento");
        }

        if (summary.getSignatures() == null || summary.getSignatures().isEmpty()) {
            throw new InvalidStateException("No existen firmas registradas para este requerimiento");
        }

        String requesterSignature = findSignature(summary.getSignatures(), "REQUESTER");
        String managerSignature = findSignature(summary.getSignatures(), "MANAGER");

        if (requesterSignature == null || managerSignature == null) {
            throw new InvalidStateException(
                    "No se puede generar el documento final porque faltan firmas obligatorias");
        }

        RequirementCommitteeDecision approvedCommitteeDecision = findApprovedCommitteeDecision(requirementId)
                .orElseThrow(() -> new InvalidStateException(
                        "No se puede generar el documento final porque falta la aprobación del comité"));

        return buildHtml(summary, approvedCommitteeDecision);
    }

    public byte[] generateFinalPdf(Long requirementId) {
        String html = generateFinalHtml(requirementId);

        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.withHtmlContent(html, null);
            builder.toStream(outputStream);
            builder.run();
            return outputStream.toByteArray();
        } catch (Exception e) {
            e.printStackTrace();
            throw new InvalidStateException("No se pudo generar el PDF final del requerimiento: " + e.getMessage());
        }
    }

    private String buildHtml(RequirementSummaryResponse summary,
                             RequirementCommitteeDecision committeeDecision) {

        RequirementFormalizationResponse formalization = summary.getFormalization();
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        String html = loadTemplate();

        RequirementSignatureResponse requester = findSignatureObject(summary.getSignatures(), "REQUESTER");
        RequirementSignatureResponse manager = findSignatureObject(summary.getSignatures(), "MANAGER");

        html = html.replace("{{GLPI_ID}}", safe(summary.getRequirement().getGlpiId()));
        html = html.replace("{{REQUESTER_NAME}}", safe(summary.getRequirement().getRequesterName()));
        html = html.replace("{{REQUESTER_POSITION}}", "");
        html = html.replace("{{REQUESTER_DEPARTMENT}}", "");
        html = html.replace("{{REQUESTER_PHONE}}", "");
        html = html.replace("{{REQUESTER_EMAIL}}", safe(summary.getRequirement().getRequesterEmail()));
        html = html.replace("{{REQUEST_DATE}}",
                summary.getRequirement().getCreatedAt() != null
                        ? summary.getRequirement().getCreatedAt().toLocalDate().format(dateFormatter)
                        : "");

        html = html.replace("{{TITLE}}", safe(summary.getRequirement().getTitle()));
        html = html.replace("{{MODULE_NAME}}", safe(formalization.getModuleName()));
        html = html.replace("{{SYSTEM_NAME}}", safe(formalization.getSystemName()));
        html = html.replace("{{REQUEST_TYPE}}", safe(formalization.getRequestType()));
        html = html.replace("{{REQUEST_TYPE_OTHER}}", safe(formalization.getRequestTypeOther()));
        html = html.replace("{{PRIORITY}}", safe(summary.getRequirement().getPriority()));
        html = html.replace("{{DUE_DATE}}",
                formalization.getDueDate() != null
                        ? formalization.getDueDate().format(dateFormatter)
                        : "");

        html = html.replace("{{LEAD_PROGRAMMER_USER}}",
                safe(summary.getRequirement().getLeadProgrammerUser()));
        html = html.replace("{{COORDINATOR_USER}}",
                safe(summary.getRequirement().getCoordinatorUser()));

        html = html.replace("{{CURRENT_PROCESS}}", safe(formalization.getCurrentProcess()));
        html = html.replace("{{FORMAL_DESCRIPTION}}", safe(formalization.getFormalDescription()));
        html = html.replace("{{JUSTIFICATION}}", safe(formalization.getJustification()));

        html = html.replace("{{ATTACHMENTS_ROWS}}", buildAttachmentsRows());
        html = html.replace("{{GRAPHIC_INFO}}", "");
        html = html.replace("{{OBSERVATIONS}}", buildObservations(formalization.getCoordinatorNotes(), committeeDecision, dateTimeFormatter));

        html = html.replace("{{REQUESTER_SIGNATURE_NAME}}",
                requester != null ? safe(requester.getSignerName()) : "");
        html = html.replace("{{REQUESTER_SIGNATURE_STATUS}}",
                requester != null ? buildSignatureStatus(requester, dateTimeFormatter) : "");

        html = html.replace("{{MANAGER_SIGNATURE_NAME}}",
                manager != null ? safe(manager.getSignerName()) : "");
        html = html.replace("{{MANAGER_SIGNATURE_STATUS}}",
                manager != null ? buildSignatureStatus(manager, dateTimeFormatter) : "");

        html = html.replace("{{REVIEWED_FLAG}}", "SI");
        html = html.replace("{{REVIEWED_BY}}", safe(committeeDecision.getAnalystUser()));
        html = html.replace("{{REVIEWED_DATE}}",
                committeeDecision.getDecidedAt() != null
                        ? committeeDecision.getDecidedAt().format(dateTimeFormatter)
                        : "");

        html = html.replace("{{APPROVED_FLAG}}", "SI");
        html = html.replace("{{APPROVED_BY}}",
                safe(committeeDecision.getManagerUser()));
        html = html.replace("{{APPROVED_DATE}}",
                committeeDecision.getDecidedAt() != null
                        ? committeeDecision.getDecidedAt().format(dateTimeFormatter)
                        : "");

        html = html.replace("{{ASSIGNED_FLAG}}",
                summary.getRequirement().getDeveloperUser() != null
                        && !summary.getRequirement().getDeveloperUser().isBlank()
                        ? "SI" : "NO");
        html = html.replace("{{ASSIGNED_TO}}", safe(summary.getRequirement().getDeveloperUser()));
        html = html.replace("{{ASSIGNED_DATE}}",
                extractAssignedDate(summary.getStatusHistory(), dateTimeFormatter));

        html = html.replace("{{STATUS_HISTORY_ROWS}}",
                buildStatusHistoryRows(summary.getStatusHistory(), dateTimeFormatter));

        return html;
    }

    private Optional<RequirementCommitteeDecision> findApprovedCommitteeDecision(Long requirementId) {
        return committeeDecisionRepository.findByRequirementIdOrderByDecidedAtAsc(requirementId)
                .stream()
                .filter(decision -> decision.getDecision() == CommitteeDecision.APPROVED)
                .reduce((first, second) -> second);
    }

    private String buildObservations(String coordinatorNotes,
                                     RequirementCommitteeDecision committeeDecision,
                                     DateTimeFormatter formatter) {

        StringBuilder observations = new StringBuilder();

        if (coordinatorNotes != null && !coordinatorNotes.isBlank()) {
            observations.append("<div><strong>Observaciones del coordinador:</strong> ")
                    .append(safe(coordinatorNotes))
                    .append("</div>");
        }

        observations.append("<div style='margin-top:8px;'><strong>Decisión de comité:</strong> ")
                .append(safe(committeeDecision.getDecision()))
                .append("</div>");

        observations.append("<div><strong>Coordinador comité:</strong> ")
                .append(safe(committeeDecision.getCoordinatorUser()))
                .append("</div>");

        observations.append("<div><strong>Manager comité:</strong> ")
                .append(safe(committeeDecision.getManagerUser()))
                .append("</div>");

        observations.append("<div><strong>Analista comité:</strong> ")
                .append(safe(committeeDecision.getAnalystUser()))
                .append("</div>");

        observations.append("<div><strong>Comentario comité:</strong> ")
                .append(safe(committeeDecision.getComments()))
                .append("</div>");

        observations.append("<div><strong>Fecha decisión comité:</strong> ")
                .append(committeeDecision.getDecidedAt() != null
                        ? committeeDecision.getDecidedAt().format(formatter)
                        : "")
                .append("</div>");

        return observations.toString();
    }

    private String loadTemplate() {
        try (InputStream inputStream =
                     new ClassPathResource("templates/requirement-final-template.html").getInputStream()) {
            return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new InvalidStateException("No se pudo cargar la plantilla HTML institucional");
        }
    }

    private String findSignature(List<RequirementSignatureResponse> signatures, String role) {
        return signatures.stream()
                .filter(signature -> role.equals(signature.getSignerRole())
                        && Boolean.TRUE.equals(signature.getAccepted()))
                .map(RequirementSignatureResponse::getSignerName)
                .findFirst()
                .orElse(null);
    }

    private RequirementSignatureResponse findSignatureObject(List<RequirementSignatureResponse> signatures, String role) {
        return signatures.stream()
                .filter(signature -> role.equals(signature.getSignerRole())
                        && Boolean.TRUE.equals(signature.getAccepted()))
                .findFirst()
                .orElse(null);
    }

    private String buildSignatureStatus(RequirementSignatureResponse signature,
                                        DateTimeFormatter formatter) {
        String estado = Boolean.TRUE.equals(signature.getAccepted()) ? "Aprobado" : "Rechazado";
        String fecha = signature.getSignedAt() != null ? signature.getSignedAt().format(formatter) : "";
        String comentario = safe(signature.getComments());

        return "<div><strong>" + estado + "</strong></div>"
                + "<div>" + fecha + "</div>"
                + "<div>" + comentario + "</div>";
    }

    private String buildAttachmentsRows() {
        return """
                <tr>
                    <td class="center">1</td>
                    <td class="no-data">Sin anexos integrados</td>
                    <td class="no-data">Pendiente integración con adjuntos GLPI</td>
                </tr>
                """;
    }

    private String buildStatusHistoryRows(List<RequirementStatusHistoryResponse> historyList,
                                          DateTimeFormatter formatter) {
        if (historyList == null || historyList.isEmpty()) {
            return """
                    <tr>
                        <td colspan="5" class="no-data">No hay registros de historial</td>
                    </tr>
                    """;
        }

        StringBuilder rows = new StringBuilder();

        for (RequirementStatusHistoryResponse history : historyList) {
            rows.append("<tr>")
                    .append("<td>").append(safe(history.getPreviousStatus())).append("</td>")
                    .append("<td>").append(safe(history.getNewStatus())).append("</td>")
                    .append("<td>").append(safe(history.getChangedBy())).append("</td>")
                    .append("<td>").append(safe(history.getChangeComment())).append("</td>")
                    .append("<td>")
                    .append(history.getChangedAt() != null
                            ? history.getChangedAt().format(formatter)
                            : "")
                    .append("</td>")
                    .append("</tr>");
        }

        return rows.toString();
    }

    private String extractAssignedDate(List<RequirementStatusHistoryResponse> historyList,
                                       DateTimeFormatter formatter) {
        if (historyList == null || historyList.isEmpty()) {
            return "";
        }

        return historyList.stream()
                .filter(history -> history.getNewStatus() == InternalStatus.FORMALIZED_ASSIGNED)
                .findFirst()
                .map(history -> history.getChangedAt() != null
                        ? history.getChangedAt().format(formatter)
                        : "")
                .orElse("");
    }

    private String safe(Object value) {
        if (value == null) {
            return "";
        }

        return value.toString()
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }
}