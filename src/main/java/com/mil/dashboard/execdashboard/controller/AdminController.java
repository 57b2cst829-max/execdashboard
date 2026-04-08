package com.mil.dashboard.execdashboard.controller;

import com.mil.dashboard.execdashboard.dto.AuditLogViewDTO;
import com.mil.dashboard.execdashboard.dto.LogFilter;
import com.mil.dashboard.execdashboard.service.AuditLogQueryService;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.time.LocalDate;
import java.util.List;

@Controller
public class AdminController {

    private final AuditLogQueryService auditLogQueryService;

    public AdminController(AuditLogQueryService auditLogQueryService) {
        this.auditLogQueryService = auditLogQueryService;
    }

    @GetMapping("/admin")
    public String admin(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            HttpServletRequest request,
            Authentication authentication,
            Model model) {

        LogFilter filter = new LogFilter(search, dateFrom, dateTo);
        filter = auditLogQueryService.normalize(filter);
        List<AuditLogViewDTO> logs = auditLogQueryService.findLogsForDisplay(filter);

        model.addAttribute("username", authentication != null ? authentication.getName() : "Admin");
        model.addAttribute("logs", logs);
        model.addAttribute("filter", filter);
        model.addAttribute("exportUrl", buildExportUrl(request, filter));
        model.addAttribute("resetUrl", ServletUriComponentsBuilder.fromContextPath(request)
                .path("/admin")
                .build()
                .encode()
                .toUriString());

        return "admin";
    }

    private String buildExportUrl(HttpServletRequest request, LogFilter f) {
        UriComponentsBuilder b = ServletUriComponentsBuilder.fromContextPath(request).path("/admin/export/csv");
        if (StringUtils.hasText(f.getSearch())) {
            b.queryParam("search", f.getSearch());
        }
        if (f.getDateFrom() != null) {
            b.queryParam("dateFrom", f.getDateFrom().toString());
        }
        if (f.getDateTo() != null) {
            b.queryParam("dateTo", f.getDateTo().toString());
        }
        return b.build().encode().toUriString();
    }
}
