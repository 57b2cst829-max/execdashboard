package com.mil.dashboard.execdashboard.dto;

import java.time.LocalDateTime;

public class AuditLogViewDTO {

    private LocalDateTime timestamp;
    private String action;
    private String taskTitle;
    /** Format: "RANK FULL_NAME" e.g. "MAJ GEN John Smith" */
    private String performedByName;
    private String details;

    public AuditLogViewDTO() {
    }

    public AuditLogViewDTO(LocalDateTime timestamp,
                           String action,
                           String taskTitle,
                           String performedByName,
                           String details) {
        this.timestamp = timestamp;
        this.action = action;
        this.taskTitle = taskTitle;
        this.performedByName = performedByName;
        this.details = details;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getTaskTitle() {
        return taskTitle;
    }

    public void setTaskTitle(String taskTitle) {
        this.taskTitle = taskTitle;
    }

    public String getPerformedByName() {
        return performedByName;
    }

    public void setPerformedByName(String performedByName) {
        this.performedByName = performedByName;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }
}
