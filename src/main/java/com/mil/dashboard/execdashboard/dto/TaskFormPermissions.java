package com.mil.dashboard.execdashboard.dto;

/**
 * UI + form binding hints for task edit screens (enforcement remains server-side).
 */
public class TaskFormPermissions {

    private final boolean fullEdit;
    private final boolean limitedEdit;

    public TaskFormPermissions(boolean fullEdit, boolean limitedEdit) {
        this.fullEdit = fullEdit;
        this.limitedEdit = limitedEdit;
    }

    public boolean isFullEdit() {
        return fullEdit;
    }

    public boolean isLimitedEdit() {
        return limitedEdit;
    }

    public boolean isReadOnly() {
        return !fullEdit && !limitedEdit;
    }
}
