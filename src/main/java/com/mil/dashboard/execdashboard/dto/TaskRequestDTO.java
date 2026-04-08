package com.mil.dashboard.execdashboard.dto;

import com.mil.dashboard.execdashboard.domain.TaskPriorityCodes;
import com.mil.dashboard.execdashboard.validation.ValidReviewDateRange;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

@ValidReviewDateRange
public class TaskRequestDTO {

    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "Description is required")
    private String description;

    @NotNull(message = "Start date is required")
    private LocalDate startDate;

    @NotNull(message = "Review date is required")
    private LocalDate reviewDate;

    @NotNull(message = "Due date is required")
    private LocalDate dueDate;

    private String remarks;

    @Min(value = 0, message = "Progress must be at least 0")
    @Max(value = 100, message = "Progress cannot exceed 100")
    private int progress;

    @NotBlank(message = "Priority is required")
    private String priority;

    @NotNull(message = "Assignee is required")
    private Long assignedToId;

    private String milestone;

    public String getMilestone() {
        return milestone;
    }

    public void setMilestone(String milestone) {
        this.milestone = milestone;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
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

    public Long getAssignedToId() {
        return assignedToId;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public void setReviewDate(LocalDate reviewDate) {
        this.reviewDate = reviewDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public void setProgress(int progress) {
        this.progress = progress;
    }

    public void setPriority(String priority) {
        if (priority == null || priority.isBlank()) {
            this.priority = null;
        } else {
            this.priority = TaskPriorityCodes.normalize(priority);
        }
    }

    public void setAssignedToId(Long assignedToId) {
        this.assignedToId = assignedToId;
    }
}
