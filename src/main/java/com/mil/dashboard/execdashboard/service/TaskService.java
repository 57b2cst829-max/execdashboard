package com.mil.dashboard.execdashboard.service;

import com.mil.dashboard.execdashboard.domain.TaskPriorityCodes;
import com.mil.dashboard.execdashboard.domain.TaskStatusCodes;
import com.mil.dashboard.execdashboard.dto.TaskFormPermissions;
import com.mil.dashboard.execdashboard.dto.TaskRequestDTO;
import com.mil.dashboard.execdashboard.dto.TaskResponseDTO;
import com.mil.dashboard.execdashboard.entity.Command;
import com.mil.dashboard.execdashboard.entity.Employee;
import com.mil.dashboard.execdashboard.entity.Task;
import com.mil.dashboard.execdashboard.exception.AccessDeniedException;
import com.mil.dashboard.execdashboard.exception.ErrorCode;
import com.mil.dashboard.execdashboard.exception.ResourceNotFoundException;
import com.mil.dashboard.execdashboard.repository.TaskRepository;
import com.mil.dashboard.execdashboard.validation.ReviewDateRules;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class TaskService {

    /** Actual progress this far below timeline expectation → At Risk (before due date). */
    private static final int AT_RISK_MARGIN_POINTS = 10;

    private final TaskRepository taskRepository;
    private final EmployeeService employeeService;
    private final AuditLogService auditLogService;
    private final TaskPermissionService taskPermissionService;

    public TaskService(TaskRepository taskRepository,
                       EmployeeService employeeService,
                       AuditLogService auditLogService,
                       TaskPermissionService taskPermissionService) {
        this.taskRepository = taskRepository;
        this.employeeService = employeeService;
        this.auditLogService = auditLogService;
        this.taskPermissionService = taskPermissionService;
    }

    @Transactional
    public TaskResponseDTO createTask(TaskRequestDTO dto, Employee currentUser, boolean isAdmin) {

        Task task = new Task();

        Employee assignee = employeeService.getEmployeeById(dto.getAssignedToId());
        validateAssignmentForTask(currentUser, assignee, currentUser.getCommand(), isAdmin);

        ReviewDateRules.assertValid(dto.getStartDate(), dto.getReviewDate(), dto.getDueDate());

        mapFull(dto, task);

        task.setCreatedBy(currentUser);
        task.setCommand(currentUser.getCommand());
        task.setCreationDate(LocalDate.now());
        task.setAssignedTo(assignee);

        setDerivedFields(task);

        Task saved = taskRepository.save(task);

        auditLogService.logFieldChange("CREATE", saved.getId(), currentUser.getId(),
                "TASK", null, "created id=" + saved.getId());
        logFullSnapshotOnCreate(saved, currentUser.getId());

        return mapToDTO(saved, currentUser, isAdmin);
    }

    private void logFullSnapshotOnCreate(Task task, Long performedBy) {
        auditLogService.logFieldChange("FIELD_CHANGE", task.getId(), performedBy, "title", null, str(task.getTitle()));
        auditLogService.logFieldChange("FIELD_CHANGE", task.getId(), performedBy, "description", null, str(task.getDescription()));
        auditLogService.logFieldChange("FIELD_CHANGE", task.getId(), performedBy, "assignedToId", null,
                task.getAssignedTo() != null ? str(task.getAssignedTo().getId()) : null);
        auditLogService.logFieldChange("FIELD_CHANGE", task.getId(), performedBy, "priority", null, str(task.getPriority()));
        auditLogService.logFieldChange("FIELD_CHANGE", task.getId(), performedBy, "startDate", null, str(task.getStartDate()));
        auditLogService.logFieldChange("FIELD_CHANGE", task.getId(), performedBy, "reviewDate", null, str(task.getReviewDate()));
        auditLogService.logFieldChange("FIELD_CHANGE", task.getId(), performedBy, "dueDate", null, str(task.getDueDate()));
    }

    @Transactional
    public TaskResponseDTO updateTask(Long id, TaskRequestDTO dto, Employee currentUser, boolean isAdmin) {

        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Task not found",
                        ErrorCode.ERR_TASK_NOT_FOUND.name()));

        if (!taskPermissionService.canViewTask(currentUser, task, isAdmin)) {
            throw new AccessDeniedException("Cannot view or edit this task", ErrorCode.ERR_ACCESS_DENIED.name());
        }

        boolean full = taskPermissionService.canEditTaskFull(currentUser, task, isAdmin);
        boolean limited = taskPermissionService.canEditTaskLimited(currentUser, task, isAdmin);

        if (!full && !limited) {
            throw new AccessDeniedException("No permission to edit this task", ErrorCode.ERR_ACCESS_DENIED.name());
        }

        if (full) {
            return applyFullUpdate(task, dto, currentUser, isAdmin);
        }

        assertNoTamperingForLimitedEdit(task, dto);
        return applyLimitedUpdate(task, dto, currentUser, isAdmin);
    }

    private TaskResponseDTO applyFullUpdate(Task task, TaskRequestDTO dto, Employee currentUser, boolean isAdmin) {

        Employee newAssignee = employeeService.getEmployeeById(dto.getAssignedToId());
        validateAssignmentForTask(currentUser, newAssignee, task.getCommand(), isAdmin);

        Long oldAssigneeId = task.getAssignedTo() != null ? task.getAssignedTo().getId() : null;

        logFieldDiffs(task, dto, currentUser.getId());

        if (!Objects.equals(oldAssigneeId, newAssignee.getId())) {
            auditLogService.logFieldChange(
                    "REASSIGN",
                    task.getId(),
                    currentUser.getId(),
                    "assignedToId",
                    str(oldAssigneeId),
                    str(newAssignee.getId()));
        }

        ReviewDateRules.assertValid(dto.getStartDate(), dto.getReviewDate(), dto.getDueDate());

        mapFull(dto, task);
        task.setAssignedTo(newAssignee);

        setDerivedFields(task);

        Task updated = taskRepository.save(task);

        return mapToDTO(updated, currentUser, isAdmin);
    }

    private void validateAssignmentForTask(Employee assigner, Employee assignee, Command taskCommand, boolean isAdmin) {
        if (taskCommand == null) {
            throw new AccessDeniedException("Invalid task command", ErrorCode.ERR_INVALID_ASSIGNMENT.name());
        }
        if (assignee.getCommand() == null) {
            throw new AccessDeniedException("Invalid assignee command", ErrorCode.ERR_INVALID_ASSIGNMENT.name());
        }
        if (taskPermissionService.isGlobalCommand5Employee(assigner)) {
            if (!taskPermissionService.outranks(assigner, assignee)) {
                throw new AccessDeniedException(
                        "Command 5: assignee must be strictly outranked",
                        ErrorCode.ERR_INVALID_ASSIGNMENT.name());
            }
            return;
        }
        if (!taskPermissionService.canAssignTo(assigner, assignee, isAdmin)) {
            throw new AccessDeniedException(
                    "Cannot assign task to a senior (higher rank) or invalid command",
                    ErrorCode.ERR_INVALID_ASSIGNMENT.name());
        }
        if (!assignee.getCommand().getId().equals(taskCommand.getId())) {
            throw new AccessDeniedException(
                    "Assignee must belong to the same command as the task",
                    ErrorCode.ERR_INVALID_ASSIGNMENT.name());
        }
    }

    private void logFieldDiffs(Task before, TaskRequestDTO dto, Long performedBy) {
        diffLog(performedBy, before.getId(), "title", before.getTitle(), dto.getTitle());
        diffLog(performedBy, before.getId(), "description", before.getDescription(), dto.getDescription());
        diffLog(performedBy, before.getId(), "startDate", str(before.getStartDate()), str(dto.getStartDate()));
        diffLog(performedBy, before.getId(), "reviewDate", str(before.getReviewDate()), str(dto.getReviewDate()));
        diffLog(performedBy, before.getId(), "dueDate", str(before.getDueDate()), str(dto.getDueDate()));
        diffLog(performedBy, before.getId(), "remarks", before.getRemarks(), dto.getRemarks());
        diffLog(performedBy, before.getId(), "progress", str(before.getProgress()), str(dto.getProgress()));
        diffLog(performedBy, before.getId(), "priority", before.getPriority(), dto.getPriority());
        diffLog(performedBy, before.getId(), "milestone", before.getMilestone(), dto.getMilestone());
    }

    private void diffLog(Long userId, Long taskId, String field, String oldV, String newV) {
        if (Objects.equals(oldV, newV)) {
            return;
        }
        auditLogService.logFieldChange("FIELD_CHANGE", taskId, userId, field, oldV, newV);
    }

    private TaskResponseDTO applyLimitedUpdate(Task task, TaskRequestDTO dto, Employee currentUser, boolean isAdmin) {

        diffLog(currentUser.getId(), task.getId(), "progress", str(task.getProgress()), str(dto.getProgress()));
        diffLog(currentUser.getId(), task.getId(), "remarks", task.getRemarks(), dto.getRemarks());
        diffLog(currentUser.getId(), task.getId(), "milestone", task.getMilestone(), dto.getMilestone());

        task.setProgress(dto.getProgress());
        task.setRemarks(dto.getRemarks());
        task.setMilestone(dto.getMilestone());

        setDerivedFields(task);

        Task updated = taskRepository.save(task);

        return mapToDTO(updated, currentUser, isAdmin);
    }

    private void assertNoTamperingForLimitedEdit(Task task, TaskRequestDTO dto) {
        if (!Objects.equals(dto.getTitle(), task.getTitle())) {
            throw new AccessDeniedException("Cannot modify title", ErrorCode.ERR_ACCESS_DENIED.name());
        }
        if (!Objects.equals(dto.getDescription(), task.getDescription())) {
            throw new AccessDeniedException("Cannot modify description", ErrorCode.ERR_ACCESS_DENIED.name());
        }
        if (!Objects.equals(dto.getStartDate(), task.getStartDate())) {
            throw new AccessDeniedException("Cannot modify start date", ErrorCode.ERR_ACCESS_DENIED.name());
        }
        if (!Objects.equals(dto.getReviewDate(), task.getReviewDate())) {
            throw new AccessDeniedException("Cannot modify review date", ErrorCode.ERR_ACCESS_DENIED.name());
        }
        if (!Objects.equals(dto.getDueDate(), task.getDueDate())) {
            throw new AccessDeniedException("Cannot modify due date", ErrorCode.ERR_ACCESS_DENIED.name());
        }
        if (!Objects.equals(TaskPriorityCodes.normalize(dto.getPriority()),
                TaskPriorityCodes.normalize(task.getPriority()))) {
            throw new AccessDeniedException("Cannot modify priority", ErrorCode.ERR_ACCESS_DENIED.name());
        }
        if (!Objects.equals(dto.getAssignedToId(), task.getAssignedTo().getId())) {
            throw new AccessDeniedException("Cannot reassign task", ErrorCode.ERR_ACCESS_DENIED.name());
        }
    }

    @Transactional
    public void deleteTask(Long id, Employee currentUser, boolean isAdmin) {

        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Task not found",
                        ErrorCode.ERR_TASK_NOT_FOUND.name()));

        if (!taskPermissionService.canViewTask(currentUser, task, isAdmin)) {
            throw new AccessDeniedException("Cannot access this task", ErrorCode.ERR_ACCESS_DENIED.name());
        }

        if (!taskPermissionService.canDeleteTask(currentUser, task, isAdmin)) {
            throw new AccessDeniedException("No permission to delete this task", ErrorCode.ERR_ACCESS_DENIED.name());
        }

        auditLogService.logFieldChange("DELETE", task.getId(), currentUser.getId(),
                "TASK", "exists", "deleted");

        taskRepository.delete(task);
    }

    @Transactional(readOnly = true)
    public List<TaskResponseDTO> getTasksForEmployee(Employee employee, boolean isAdmin) {
        List<Task> tasks = resolveVisibleTasks(employee, isAdmin);
        sortTasks(tasks);
        return tasks.stream()
                .map(t -> mapToDTO(t, employee, isAdmin))
                .collect(Collectors.toList());
    }

    private void sortTasks(List<Task> tasks) {
        Comparator<Task> byDue = Comparator.comparing(Task::getDueDate, Comparator.nullsLast(Comparator.naturalOrder()));
        Comparator<Task> byStatus = Comparator.comparing(
                t -> TaskStatusCodes.sortKey(computePerformanceStatusCode(t)));
        Comparator<Task> byPriority = Comparator.comparing(
                t -> TaskPriorityCodes.sortKey(TaskPriorityCodes.normalize(t.getPriority())));
        tasks.sort(byDue.thenComparing(byStatus).thenComparing(byPriority));
    }

    private List<Task> resolveVisibleTasks(Employee employee, boolean isAdmin) {
        if (isAdmin) {
            return taskRepository.findAll();
        }
        if (taskPermissionService.isGlobalCommand5Employee(employee)) {
            return taskRepository.findAll();
        }
        LinkedHashSet<Task> merged = new LinkedHashSet<>();
        merged.addAll(taskRepository.findByCreatedBy_Id(employee.getId()));
        merged.addAll(taskRepository.findByAssignedTo_Id(employee.getId()));
        if (employee.getCommand() != null) {
            merged.addAll(taskRepository.findLeadershipVisibleInCommand(
                    employee.getCommand().getId(),
                    taskPermissionService.rankLevel(employee)));
        }
        return new ArrayList<>(merged);
    }

    private void mapFull(TaskRequestDTO dto, Task task) {
        task.setTitle(dto.getTitle());
        task.setDescription(dto.getDescription());
        task.setStartDate(dto.getStartDate());
        task.setReviewDate(dto.getReviewDate());
        task.setDueDate(dto.getDueDate());
        task.setRemarks(dto.getRemarks());
        task.setProgress(dto.getProgress());
        task.setPriority(TaskPriorityCodes.normalize(dto.getPriority()));
        task.setMilestone(dto.getMilestone());
    }

    private void setDerivedFields(Task task) {
        task.setProgress(clampProgress(task.getProgress()));
        task.setPerformanceStatus(computePerformanceStatusCode(task));
    }

    /**
     * Derives performance status from progress and timeline. Same rules as persisted on save
     * and used for API/UI so counts and badges stay consistent.
     */
    private static String computePerformanceStatusCode(Task task) {
        int progress = clampProgress(task.getProgress());
        LocalDate today = LocalDate.now();
        LocalDate start = task.getStartDate();
        LocalDate due = task.getDueDate();

        if (progress >= 100) {
            return TaskStatusCodes.COMPLETED;
        }

        if (due != null && today.isAfter(due)) {
            return TaskStatusCodes.DELAYED;
        }

        if (start != null && today.isBefore(start)) {
            return TaskStatusCodes.ON_TRACK;
        }

        if (start == null || due == null) {
            return TaskStatusCodes.ON_TRACK;
        }

        int expected = computeExpectedProgress(task);
        long totalDays = ChronoUnit.DAYS.between(start, due);
        if (totalDays > 0) {
            if (progress < expected - AT_RISK_MARGIN_POINTS) {
                return TaskStatusCodes.AT_RISK;
            }
        } else if (start.equals(due) && today.equals(start)) {
            if (progress < 100 - AT_RISK_MARGIN_POINTS) {
                return TaskStatusCodes.AT_RISK;
            }
        }

        return TaskStatusCodes.ON_TRACK;
    }

    private static int clampProgress(int progress) {
        if (progress < 0) {
            return 0;
        }
        if (progress > 100) {
            return 100;
        }
        return progress;
    }

    private TaskResponseDTO mapToDTO(Task task, Employee viewer, boolean isAdmin) {
        boolean full = taskPermissionService.canEditTaskFull(viewer, task, isAdmin);
        boolean limited = taskPermissionService.canEditTaskLimited(viewer, task, isAdmin);
        boolean del = taskPermissionService.canDeleteTask(viewer, task, isAdmin);

        int progressForDto = clampProgress(task.getProgress());
        String statusCode = computePerformanceStatusCode(task);
        String display = TaskStatusCodes.toDisplay(statusCode);
        int expected = computeExpectedProgress(task);

        return new TaskResponseDTO(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getCreationDate(),
                task.getStartDate(),
                task.getReviewDate(),
                task.getDueDate(),
                task.getRemarks(),
                progressForDto,
                TaskPriorityCodes.normalize(task.getPriority()),
                display,
                statusCode,
                expected,
                task.getAssignedTo() != null ? task.getAssignedTo().getFullName() : null,
                task.getCreatedBy() != null ? task.getCreatedBy().getFullName() : null,
                task.getCreatedBy() != null ? task.getCreatedBy().getId() : null,
                task.getMilestone(),
                task.getCommand() != null ? task.getCommand().getName() : null,
                task.getAssignedTo() != null ? task.getAssignedTo().getId() : null,
                full,
                limited,
                del
        );
    }

    /**
     * Expected progress 0–100 from elapsed share of [start, due], for timeline comparison and UI marker.
     */
    private static int computeExpectedProgress(Task task) {
        LocalDate start = task.getStartDate();
        LocalDate due = task.getDueDate();
        if (start == null || due == null) {
            return 0;
        }
        LocalDate today = LocalDate.now();
        if (today.isBefore(start)) {
            return 0;
        }
        if (today.isAfter(due)) {
            return 100;
        }

        if (!due.isAfter(start)) {
            return 100;
        }

        long totalDays = ChronoUnit.DAYS.between(start, due);
        if (totalDays <= 0) {
            return 100;
        }
        long elapsed = ChronoUnit.DAYS.between(start, today);
        if (elapsed < 0) {
            return 0;
        }
        long cappedElapsed = Math.min(elapsed, totalDays);
        int p = (int) Math.round(100.0 * cappedElapsed / totalDays);
        return Math.min(100, Math.max(0, p));
    }

    @Transactional(readOnly = true)
    public TaskResponseDTO getTaskById(Long id, Employee currentUser, boolean isAdmin) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Task not found",
                        ErrorCode.ERR_TASK_NOT_FOUND.name()));
        if (!taskPermissionService.canViewTask(currentUser, task, isAdmin)) {
            throw new AccessDeniedException("Cannot view this task", ErrorCode.ERR_ACCESS_DENIED.name());
        }
        return mapToDTO(task, currentUser, isAdmin);
    }

    @Transactional(readOnly = true)
    public TaskRequestDTO getTaskRequestDTO(Long id, Employee currentUser, boolean isAdmin) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Task not found",
                        ErrorCode.ERR_TASK_NOT_FOUND.name()));

        if (!taskPermissionService.canViewTask(currentUser, task, isAdmin)) {
            throw new AccessDeniedException("Cannot view this task", ErrorCode.ERR_ACCESS_DENIED.name());
        }

        boolean full = taskPermissionService.canEditTaskFull(currentUser, task, isAdmin);
        boolean limited = taskPermissionService.canEditTaskLimited(currentUser, task, isAdmin);
        if (!full && !limited) {
            throw new AccessDeniedException("No permission to edit this task", ErrorCode.ERR_ACCESS_DENIED.name());
        }

        TaskRequestDTO dto = new TaskRequestDTO();
        dto.setTitle(task.getTitle());
        dto.setDescription(task.getDescription());
        dto.setStartDate(task.getStartDate());
        dto.setReviewDate(task.getReviewDate());
        dto.setDueDate(task.getDueDate());
        dto.setRemarks(task.getRemarks());
        dto.setProgress(task.getProgress());
        dto.setPriority(task.getPriority());
        dto.setAssignedToId(task.getAssignedTo().getId());
        dto.setMilestone(task.getMilestone());

        return dto;
    }

    @Transactional(readOnly = true)
    public TaskFormPermissions getTaskFormPermissions(Long taskId, Employee currentUser, boolean isAdmin) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Task not found",
                        ErrorCode.ERR_TASK_NOT_FOUND.name()));

        if (!taskPermissionService.canViewTask(currentUser, task, isAdmin)) {
            throw new AccessDeniedException("Cannot view this task", ErrorCode.ERR_ACCESS_DENIED.name());
        }

        boolean full = taskPermissionService.canEditTaskFull(currentUser, task, isAdmin);
        boolean limited = taskPermissionService.canEditTaskLimited(currentUser, task, isAdmin);
        return new TaskFormPermissions(full, limited);
    }

    private static String str(Object o) {
        return o == null ? null : String.valueOf(o);
    }
}
