package com.mil.dashboard.execdashboard.controller;

import com.mil.dashboard.execdashboard.dto.TaskFormPermissions;
import com.mil.dashboard.execdashboard.dto.TaskRequestDTO;
import com.mil.dashboard.execdashboard.entity.Employee;
import com.mil.dashboard.execdashboard.service.DashboardModelService;
import com.mil.dashboard.execdashboard.service.FormTokenService;
import com.mil.dashboard.execdashboard.service.TaskService;
import com.mil.dashboard.execdashboard.service.EmployeeService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.beans.PropertyEditorSupport;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/tasks")
public class TaskPageController {

    private final TaskService taskService;
    private final EmployeeService employeeService;
    private final DashboardModelService dashboardModelService;
    private final FormTokenService formTokenService;

    public TaskPageController(TaskService taskService,
                              EmployeeService employeeService,
                              DashboardModelService dashboardModelService,
                              FormTokenService formTokenService) {
        this.taskService = taskService;
        this.employeeService = employeeService;
        this.dashboardModelService = dashboardModelService;
        this.formTokenService = formTokenService;
    }

    @InitBinder("task")
    public void initTaskBinder(WebDataBinder binder) {
        binder.registerCustomEditor(int.class, "progress", new PropertyEditorSupport() {
            @Override
            public void setAsText(String text) throws IllegalArgumentException {
                if (text == null || text.isBlank()) {
                    setValue(0);
                    return;
                }
                setValue(Integer.parseInt(text.trim()));
            }
        });
    }

    private static void attachFormErrorsFromBinding(Model model, BindingResult br) {
        if (!br.hasErrors()) {
            return;
        }
        List<String> msgs = br.getAllErrors().stream()
                .map(TaskPageController::messageForError)
                .collect(Collectors.toList());
        model.addAttribute("formErrorMessagesJson", toJsonStringArray(msgs));
    }

    private static String messageForError(ObjectError e) {
        String d = e.getDefaultMessage();
        return d != null ? d : e.getCode();
    }

    private static String toJsonStringArray(List<String> msgs) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < msgs.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append('"').append(jsonEscape(msgs.get(i))).append('"');
        }
        sb.append(']');
        return sb.toString();
    }

    private static String jsonEscape(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private static void attachTokenReplayError(Model model) {
        model.addAttribute("formErrorMessagesJson",
                "[\"Invalid or expired form submission. Please try again.\"]");
    }

    @GetMapping("/new")
    public String createForm(Model model, Authentication auth, HttpSession session) {
        Employee user = employeeService.getEmployeeFromAuth(auth);
        boolean isAdmin = EmployeeService.isAdministrator(auth);
        model.addAttribute("task", new TaskRequestDTO());
        model.addAttribute("employees", employeeService.getEmployeesForAssignment(user, isAdmin));
        model.addAttribute("editMode", false);
        model.addAttribute("taskId", null);
        model.addAttribute("taskFormPermissions", new TaskFormPermissions(true, false));
        model.addAttribute("taskFormToken", formTokenService.ensureToken(session));
        return "task-form";
    }

    @PostMapping("/save")
    public String save(@RequestParam(value = "fromDashboard", required = false) String fromDashboard,
                       @RequestParam("formToken") String formToken,
                       @Valid @ModelAttribute("task") TaskRequestDTO dto,
                       BindingResult bindingResult,
                       Authentication auth,
                       Model model,
                       HttpSession session) {

        Employee user = employeeService.getEmployeeFromAuth(auth);
        boolean isAdmin = EmployeeService.isAdministrator(auth);

        boolean dashboard = "true".equalsIgnoreCase(fromDashboard);

        if (bindingResult.hasErrors()) {
            attachFormErrorsFromBinding(model, bindingResult);
            if (dashboard) {
                dashboardModelService.populateHome(auth, model, dto, session);
                model.addAttribute("openTaskModal", true);
                model.addAttribute("modalMode", "create");
                model.addAttribute("modalCanFull", true);
                model.addAttribute("modalCanLimited", false);
                return "home";
            }
            model.addAttribute("task", dto);
            model.addAttribute("employees", employeeService.getEmployeesForAssignment(user, isAdmin));
            model.addAttribute("editMode", false);
            model.addAttribute("taskId", null);
            model.addAttribute("taskFormPermissions", new TaskFormPermissions(true, false));
            model.addAttribute("taskFormToken", formTokenService.ensureToken(session));
            return "task-form";
        }

        if (!formTokenService.validateAndConsume(session, formToken)) {
            attachTokenReplayError(model);
            if (dashboard) {
                dashboardModelService.populateHome(auth, model, dto, session);
                model.addAttribute("openTaskModal", true);
                model.addAttribute("modalMode", "create");
                model.addAttribute("modalCanFull", true);
                model.addAttribute("modalCanLimited", false);
                return "home";
            }
            formTokenService.issueFreshToken(session);
            model.addAttribute("task", dto);
            model.addAttribute("employees", employeeService.getEmployeesForAssignment(user, isAdmin));
            model.addAttribute("editMode", false);
            model.addAttribute("taskId", null);
            model.addAttribute("taskFormPermissions", new TaskFormPermissions(true, false));
            model.addAttribute("taskFormToken", formTokenService.peekToken(session));
            return "task-form";
        }

        taskService.createTask(dto, user, isAdmin);

        return "redirect:/";
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Long id, Model model, Authentication auth) {
        Employee user = employeeService.getEmployeeFromAuth(auth);
        boolean isAdmin = EmployeeService.isAdministrator(auth);
        model.addAttribute("task", taskService.getTaskById(id, user, isAdmin));
        return "task-detail";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model, Authentication auth,
                       HttpSession session) {
        Employee user = employeeService.getEmployeeFromAuth(auth);
        boolean isAdmin = EmployeeService.isAdministrator(auth);

        TaskFormPermissions perms = taskService.getTaskFormPermissions(id, user, isAdmin);
        if (perms.isReadOnly()) {
            session.setAttribute(HomeController.SESSION_FLASH_ERROR, "access");
            return "redirect:/";
        }

        model.addAttribute("task", taskService.getTaskRequestDTO(id, user, isAdmin));
        model.addAttribute("employees", employeeService.getEmployeesForAssignment(user, isAdmin));
        model.addAttribute("editMode", true);
        model.addAttribute("taskId", id);
        model.addAttribute("taskFormPermissions", perms);
        model.addAttribute("taskFormToken", formTokenService.ensureToken(session));
        return "task-form";
    }

    @PostMapping("/update/{id}")
    public String update(@PathVariable Long id,
                         @RequestParam(value = "fromDashboard", required = false) String fromDashboard,
                         @RequestParam("formToken") String formToken,
                         @Valid @ModelAttribute("task") TaskRequestDTO dto,
                         BindingResult bindingResult,
                         Authentication auth,
                         Model model,
                         HttpSession session) {

        Employee user = employeeService.getEmployeeFromAuth(auth);
        boolean isAdmin = EmployeeService.isAdministrator(auth);

        TaskFormPermissions perms = taskService.getTaskFormPermissions(id, user, isAdmin);

        boolean dashboard = "true".equalsIgnoreCase(fromDashboard);

        if (bindingResult.hasErrors()) {
            attachFormErrorsFromBinding(model, bindingResult);
            if (dashboard) {
                dashboardModelService.populateHome(auth, model, dto, session);
                model.addAttribute("openTaskModal", true);
                model.addAttribute("modalMode", "edit");
                model.addAttribute("modalTaskId", id);
                model.addAttribute("modalCanFull", perms.isFullEdit());
                model.addAttribute("modalCanLimited", perms.isLimitedEdit());
                return "home";
            }
            model.addAttribute("task", dto);
            model.addAttribute("employees", employeeService.getEmployeesForAssignment(user, isAdmin));
            model.addAttribute("editMode", true);
            model.addAttribute("taskId", id);
            model.addAttribute("taskFormPermissions", perms);
            model.addAttribute("taskFormToken", formTokenService.ensureToken(session));
            return "task-form";
        }

        if (!formTokenService.validateAndConsume(session, formToken)) {
            attachTokenReplayError(model);
            if (dashboard) {
                dashboardModelService.populateHome(auth, model, dto, session);
                model.addAttribute("openTaskModal", true);
                model.addAttribute("modalMode", "edit");
                model.addAttribute("modalTaskId", id);
                model.addAttribute("modalCanFull", perms.isFullEdit());
                model.addAttribute("modalCanLimited", perms.isLimitedEdit());
                return "home";
            }
            formTokenService.issueFreshToken(session);
            model.addAttribute("task", dto);
            model.addAttribute("employees", employeeService.getEmployeesForAssignment(user, isAdmin));
            model.addAttribute("editMode", true);
            model.addAttribute("taskId", id);
            model.addAttribute("taskFormPermissions", perms);
            model.addAttribute("taskFormToken", formTokenService.peekToken(session));
            return "task-form";
        }

        taskService.updateTask(id, dto, user, isAdmin);

        return "redirect:/";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id,
                         @RequestParam("formToken") String formToken,
                         Authentication auth,
                         HttpSession session) {

        if (!formTokenService.validateAndConsume(session, formToken)) {
            session.setAttribute(HomeController.SESSION_FLASH_ERROR, "duplicate");
            return "redirect:/";
        }

        Employee user = employeeService.getEmployeeFromAuth(auth);
        boolean isAdmin = EmployeeService.isAdministrator(auth);
        taskService.deleteTask(id, user, isAdmin);

        return "redirect:/";
    }
}
