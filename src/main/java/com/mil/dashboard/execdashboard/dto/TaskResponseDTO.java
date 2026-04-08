package com.mil.dashboard.execdashboard.dto;

import java.time.LocalDate;

public class TaskResponseDTO {

    private Long id;
    private String title;
    private String description;
    private LocalDate creationDate;
    private LocalDate startDate;
    private LocalDate reviewDate;
    private LocalDate dueDate;
    private String remarks;
    private int progress;
    private String priority;
    /** Human-readable status (e.g. "On Track"). */
    private String performanceStatus;
    /** Canonical code: ON_TRACK, AT_RISK, DELAYED, COMPLETED (for filters/CSS). */
    private String statusCode;
    /** Expected progress 0–100 from timeline (start→due vs today). */
    private int expectedProgress;
    private String assignedToName;
    private String createdByName;
    private Long createdById;
    private String milestone;
    private String commandName;
    private Long assignedToId;
    private boolean canEditFull;
    private boolean canEditLimited;
    private boolean canDelete;

    public TaskResponseDTO(Long id,
                           String title,
                           String description,
                           LocalDate creationDate,
                           LocalDate startDate,
                           LocalDate reviewDate,
                           LocalDate dueDate,
                           String remarks,
                           int progress,
                           String priority,
                           String performanceStatus,
                           String statusCode,
                           int expectedProgress,
                           String assignedToName,
                           String createdByName,
                           Long createdById,
                           String milestone,
                           String commandName,
                           Long assignedToId,
                           boolean canEditFull,
                           boolean canEditLimited,
                           boolean canDelete) {

        this.id = id;
        this.title = title;
        this.description = description;
        this.creationDate = creationDate;
        this.startDate = startDate;
        this.reviewDate = reviewDate;
        this.dueDate = dueDate;
        this.remarks = remarks;
        this.progress = progress;
        this.priority = priority;
        this.performanceStatus = performanceStatus;
        this.statusCode = statusCode;
        this.expectedProgress = expectedProgress;
        this.assignedToName = assignedToName;
        this.createdByName = createdByName;
        this.createdById = createdById;
        this.milestone = milestone;
        this.commandName = commandName;
        this.assignedToId = assignedToId;
        this.canEditFull = canEditFull;
        this.canEditLimited = canEditLimited;
        this.canDelete = canDelete;
    }

    public Long getAssignedToId() {
        return assignedToId;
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

    public LocalDate getCreationDate() {
        return creationDate;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getReviewDate() {
        return reviewDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public String getRemarks() {
        return remarks;
    }

    public int getProgress() {
        return progress;
    }

    public String getPriority() {
        return priority;
    }

    public String getPerformanceStatus() {
        return performanceStatus;
    }

    public String getStatusCode() {
        return statusCode;
    }

    public int getExpectedProgress() {
        return expectedProgress;
    }

    public String getAssignedToName() {
        return assignedToName;
    }

    public String getCreatedByName() {
        return createdByName;
    }

    public Long getCreatedById() {
        return createdById;
    }

    public String getMilestone() {
        return milestone;
    }

    public String getCommandName() {
        return commandName;
    }

    public boolean isCanEditFull() {
        return canEditFull;
    }

    public boolean isCanEditLimited() {
        return canEditLimited;
    }

    public boolean isCanDelete() {
        return canDelete;
    }
}
