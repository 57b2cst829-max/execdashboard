package com.mil.dashboard.execdashboard.service;

import com.mil.dashboard.execdashboard.entity.AuditLog;
import com.mil.dashboard.execdashboard.repository.AuditLogRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional
    public void log(String action, Long taskId, Long userId) {
        AuditLog log = new AuditLog(action, taskId, userId);
        auditLogRepository.save(log);
    }

    @Transactional
    public void logFieldChange(String action,
                               Long taskId,
                               Long performedBy,
                               String fieldName,
                               String oldValue,
                               String newValue) {
        AuditLog log = new AuditLog();
        log.setAction(action);
        log.setTaskId(taskId);
        log.setPerformedBy(performedBy);
        log.setTimestamp(LocalDateTime.now());
        log.setFieldName(fieldName);
        log.setOldValue(oldValue);
        log.setNewValue(newValue);
        auditLogRepository.save(log);
    }
}
