package com.COFREM.reqflow.service;

import com.COFREM.reqflow.dto.GlpiTicketResponse;
import com.COFREM.reqflow.dto.RequirementFormalizationPrefillResponse;
import com.COFREM.reqflow.entity.Requirement;
import com.COFREM.reqflow.enums.InternalStatus;
import com.COFREM.reqflow.enums.RequirementPhase;
import com.COFREM.reqflow.enums.RequirementStatusFlow;
import com.COFREM.reqflow.exception.InvalidStateException;
import com.COFREM.reqflow.exception.ResourceNotFoundException;
import com.COFREM.reqflow.repository.RequirementRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RequirementService {

    private final RequirementRepository requirementRepository;
    private final RequirementStatusHistoryService historyService;
    private final GlpiService glpiService;

    public RequirementService(RequirementRepository requirementRepository,
            RequirementStatusHistoryService historyService,
            GlpiService glpiService) {
        this.requirementRepository = requirementRepository;
        this.historyService = historyService;
        this.glpiService = glpiService;
    }

    public List<Requirement> findAll() {
        return requirementRepository.findAll();
    }

    public Requirement findById(Long id) {
        return requirementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Requerimiento no encontrado con id: " + id));
    }

    public Requirement create(Requirement requirement) {
        requirement.setInternalStatus(InternalStatus.GLPI_IMPORTED);
        return requirementRepository.save(requirement);
    }

    public Requirement createFromGlpi(Long glpiId) {
        return requirementRepository.findByGlpiId(glpiId)
                .orElseGet(() -> {
                    GlpiTicketResponse glpiTicket = glpiService.getTicketById(glpiId);

                    Requirement requirement = new Requirement();
                    requirement.setGlpiId(glpiTicket.getId());
                    requirement.setTitle(glpiTicket.getTitle());
                    requirement.setDescription(glpiTicket.getDescription());
                    requirement.setGlpiStatus(glpiTicket.getStatus());
                    requirement.setPriority(glpiTicket.getPriority());
                    requirement.setRequesterName(glpiTicket.getRequesterName());
                    requirement.setRequesterEmail(glpiTicket.getRequesterEmail());
                    requirement.setCoordinatorUser("coordinador1");
                    requirement.setLeadProgrammerUser(glpiTicket.getAssignedProgrammerUser());
                    requirement.setInternalStatus(InternalStatus.GLPI_IMPORTED);

                    return requirementRepository.save(requirement);
                });
    }

    public Requirement assignDeveloper(Long id, String developerUser) {
        Requirement requirement = requirementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Requerimiento no encontrado con id: " + id));

        InternalStatus previousStatus = requirement.getInternalStatus();

        if (!RequirementStatusFlow.isValidTransition(
                previousStatus,
                InternalStatus.FORMALIZED_ASSIGNED)) {
            throw new InvalidStateException("Transición de estado no permitida");
        }

        requirement.setDeveloperUser(developerUser);
        requirement.setPhase(RequirementPhase.DEVELOPMENT);
        requirement.setInternalStatus(InternalStatus.FORMALIZED_ASSIGNED);

        Requirement savedRequirement = requirementRepository.save(requirement);

        historyService.create(
                id,
                previousStatus,
                InternalStatus.FORMALIZED_ASSIGNED,
                requirement.getCoordinatorUser(),
                "Asignado al desarrollador: " + developerUser);

        return savedRequirement;
    }

    public RequirementFormalizationPrefillResponse getFormalizationPrefill(Long id) {

        Requirement requirement = requirementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Requerimiento no encontrado con id: " + id));

        return RequirementFormalizationPrefillResponse.builder()
                .requirementId(requirement.getId())

                // Datos del solicitante
                .requesterName(requirement.getRequesterName())
                .requesterEmail(requirement.getRequesterEmail())
                .requesterPosition("")
                .requesterDepartment("")
                .requesterPhone("")
                .requestDate(requirement.getCreatedAt() != null
                        ? requirement.getCreatedAt().toLocalDate().toString()
                        : "")

                // Datos de la solicitud
                .title(requirement.getTitle())
                .priority(requirement.getPriority())
                .moduleName("")
                .systemName("Complementos SEVEN")
                .requestType("")
                .requestTypeOther("")
                .dueDate("")

                // Bloques de formalización
                .currentProcess(requirement.getDescription())
                .formalDescription(requirement.getDescription())
                .justification(requirement.getDescription())

                // Complementarios
                .observations("")
                .graphicInformation("")
                .build();
    }

    public Requirement assignLeadProgrammer(Long id, String leadProgrammerUser) {
        Requirement requirement = requirementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Requerimiento no encontrado con id: " + id));

        requirement.setLeadProgrammerUser(leadProgrammerUser);
        requirement.setPhase(RequirementPhase.REQUIREMENTS_GATHERING);

        return requirementRepository.save(requirement);
    }
}