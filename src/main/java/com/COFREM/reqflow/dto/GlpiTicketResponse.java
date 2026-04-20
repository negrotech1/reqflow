package com.COFREM.reqflow.dto;

public class GlpiTicketResponse {

    private Long id;
    private String title;
    private String description;
    private String status;
    private String priority;
    private String requesterName;
    private String requesterEmail;
    private String assignedProgrammerUser;

    public GlpiTicketResponse() {
    }

    public GlpiTicketResponse(Long id,
                              String title,
                              String description,
                              String status,
                              String priority,
                              String requesterName,
                              String requesterEmail,
                              String assignedProgrammerUser) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.status = status;
        this.priority = priority;
        this.requesterName = requesterName;
        this.requesterEmail = requesterEmail;
        this.assignedProgrammerUser = assignedProgrammerUser;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getStatus() {
        return status;
    }

    public String getPriority() {
        return priority;
    }

    public String getRequesterName() {
        return requesterName;
    }

    public String getRequesterEmail() {
        return requesterEmail;
    }

    public String getAssignedProgrammerUser() {
        return assignedProgrammerUser;
    }
}