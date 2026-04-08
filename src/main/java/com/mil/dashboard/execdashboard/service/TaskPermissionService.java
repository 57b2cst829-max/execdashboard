package com.mil.dashboard.execdashboard.service;

import com.mil.dashboard.execdashboard.entity.Employee;
import com.mil.dashboard.execdashboard.entity.Task;
import org.springframework.stereotype.Service;

/**
 * Centralised task permission rules (single source of truth for authorisation).
 */
@Service
public class TaskPermissionService {

    /**
     * Command id 5 = global visibility / full override for members of that command (per product rules).
     */
    public static final long GLOBAL_COMMAND_ID = 5L;

    public boolean isGlobalCommand5Employee(Employee employee) {
        return employee.getCommand() != null
                && GLOBAL_COMMAND_ID == employee.getCommand().getId();
    }

    public int rankLevel(Employee employee) {
        if (employee == null || employee.getRank() == null) {
            return Integer.MIN_VALUE;
        }
        return employee.getRank().getLevel();
    }

    public boolean sameCommand(Employee a, Employee b) {
        if (a == null || b == null || a.getCommand() == null || b.getCommand() == null) {
            return false;
        }
        return a.getCommand().getId().equals(b.getCommand().getId());
    }

    /**
     * True if {@code viewer} has strictly higher rank level than {@code other}.
     */
    public boolean outranks(Employee viewer, Employee other) {
        return rankLevel(viewer) > rankLevel(other);
    }

    /**
     * Assignment rules:
     * <ul>
     *   <li>Administrators: any employee in the same command as the task (typical) — same-command check is enforced in {@code TaskService} for task command.</li>
     *   <li>Command 5: may assign to employees in any command only if assigner strictly outranks assignee (no equal/higher rank).</li>
     *   <li>Others: assignee must be in the same command as assigner; assignee must not outrank assigner (peer/junior allowed).</li>
     * </ul>
     */
    public boolean canAssignTo(Employee assigner, Employee assignee, boolean isAdmin) {
        if (assigner == null || assignee == null) {
            return false;
        }
        if (isAdmin) {
            return true;
        }
        if (isGlobalCommand5Employee(assigner)) {
            return outranks(assigner, assignee);
        }
        if (!sameCommand(assigner, assignee)) {
            return false;
        }
        return rankLevel(assignee) <= rankLevel(assigner);
    }

    public boolean canViewTask(Employee viewer, Task task, boolean isAdmin) {
        if (isAdmin) {
            return true;
        }
        if (task == null || viewer == null) {
            return false;
        }
        if (isGlobalCommand5Employee(viewer)) {
            return true;
        }
        if (task.getCreatedBy() != null && task.getCreatedBy().getId().equals(viewer.getId())) {
            return true;
        }
        if (task.getAssignedTo() != null && task.getAssignedTo().getId().equals(viewer.getId())) {
            return true;
        }
        if (task.getCreatedBy() != null
                && sameCommand(viewer, task.getCreatedBy())
                && outranks(viewer, task.getCreatedBy())) {
            return true;
        }
        return false;
    }

    /**
     * Full edit: creator, same-command senior outranking creator, Command 5 member, or admin.
     */
    public boolean canEditTaskFull(Employee viewer, Task task, boolean isAdmin) {
        if (isAdmin) {
            return true;
        }
        if (task == null || viewer == null) {
            return false;
        }
        if (isGlobalCommand5Employee(viewer)) {
            return true;
        }
        if (task.getCreatedBy() != null && task.getCreatedBy().getId().equals(viewer.getId())) {
            return true;
        }
        if (task.getCreatedBy() != null
                && sameCommand(viewer, task.getCreatedBy())
                && outranks(viewer, task.getCreatedBy())) {
            return true;
        }
        return false;
    }

    /**
     * Limited edit: assignee only when not eligible for full edit.
     */
    public boolean canEditTaskLimited(Employee viewer, Task task, boolean isAdmin) {
        if (canEditTaskFull(viewer, task, isAdmin)) {
            return false;
        }
        if (task == null || viewer == null || task.getAssignedTo() == null) {
            return false;
        }
        return task.getAssignedTo().getId().equals(viewer.getId());
    }

    public boolean canEditDates(Employee viewer, Task task, boolean isAdmin) {
        return canEditTaskFull(viewer, task, isAdmin);
    }

    public boolean canDeleteTask(Employee viewer, Task task, boolean isAdmin) {
        return canEditTaskFull(viewer, task, isAdmin);
    }
}
