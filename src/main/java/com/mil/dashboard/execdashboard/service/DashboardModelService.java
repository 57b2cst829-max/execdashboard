package com.mil.dashboard.execdashboard.service;

import com.mil.dashboard.execdashboard.domain.TaskStatusCodes;
import com.mil.dashboard.execdashboard.dto.TaskRequestDTO;
import com.mil.dashboard.execdashboard.dto.TaskResponseDTO;
import com.mil.dashboard.execdashboard.entity.Employee;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;

import jakarta.servlet.http.HttpSession;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Populates the home dashboard model (tasks, analytics summaries, form backing bean).
 */
@Service
public class DashboardModelService {

    private final TaskService taskService;
    private final EmployeeService employeeService;
    private final FormTokenService formTokenService;

    public DashboardModelService(TaskService taskService,
                                 EmployeeService employeeService,
                                 FormTokenService formTokenService) {
        this.taskService = taskService;
        this.employeeService = employeeService;
        this.formTokenService = formTokenService;
    }

    /**
     * @param taskBinding backing object for the modal form (may contain validation errors)
     */
    public void populateHome(Authentication authentication, Model model, TaskRequestDTO taskBinding,
                             HttpSession session) {
        Employee employee = employeeService.getEmployeeFromAuth(authentication);
        boolean isAdmin = EmployeeService.isAdministrator(authentication);

        List<TaskResponseDTO> tasks = taskService.getTasksForEmployee(employee, isAdmin);

        model.addAttribute("taskFormToken", formTokenService.ensureToken(session));
        model.addAttribute("username", authentication.getName());
        model.addAttribute("tasks", tasks);
        model.addAttribute("task", taskBinding != null ? taskBinding : new TaskRequestDTO());
        model.addAttribute("employees", employeeService.getEmployeesForAssignment(employee, isAdmin));

        model.addAttribute("totalTasks", tasks.size());

        model.addAttribute("countOnTrack",
                tasks.stream()
                        .filter(t -> TaskStatusCodes.ON_TRACK.equals(t.getStatusCode()))
                        .count());

        model.addAttribute("countAtRisk",
                tasks.stream()
                        .filter(t -> TaskStatusCodes.AT_RISK.equals(t.getStatusCode()))
                        .count());

        model.addAttribute("countOverdue",
                tasks.stream()
                        .filter(t -> TaskStatusCodes.DELAYED.equals(t.getStatusCode()))
                        .count());

        model.addAttribute("countCompleted",
                tasks.stream()
                        .filter(t -> TaskStatusCodes.COMPLETED.equals(t.getStatusCode()))
                        .count());

        Map<String, Long> priorityStats = tasks.stream()
                .collect(Collectors.groupingBy(
                        t -> t.getPriority() == null ? "UNSET" : t.getPriority(),
                        Collectors.counting()
                ));

        model.addAttribute("priorityStats", priorityStats);

        double avgProgress = tasks.stream()
                .mapToInt(TaskResponseDTO::getProgress)
                .average()
                .orElse(0);

        model.addAttribute("avgProgress", avgProgress);

        Map<String, Long> assigneeStats = tasks.stream()
                .collect(Collectors.groupingBy(
                        t -> t.getAssignedToName() == null ? "Unassigned" : t.getAssignedToName(),
                        Collectors.counting()
                ));

        model.addAttribute("assigneeStats", assigneeStats);

        Map<String, Long> commandStats = tasks.stream()
                .filter(t -> t.getCommandName() != null)
                .collect(Collectors.groupingBy(
                        TaskResponseDTO::getCommandName,
                        Collectors.counting()
                ));

        model.addAttribute("commandStats", commandStats);

        if (!model.containsAttribute("openTaskModal")) {
            model.addAttribute("openTaskModal", false);
        }
        if (!model.containsAttribute("modalTaskId")) {
            model.addAttribute("modalTaskId", null);
        }
        if (!model.containsAttribute("modalMode")) {
            model.addAttribute("modalMode", null);
        }
        if (!model.containsAttribute("modalCanFull")) {
            model.addAttribute("modalCanFull", true);
        }
        if (!model.containsAttribute("modalCanLimited")) {
            model.addAttribute("modalCanLimited", false);
        }

        model.addAttribute("showLogsLink", EmployeeService.isAdministrator(authentication));
    }
}
