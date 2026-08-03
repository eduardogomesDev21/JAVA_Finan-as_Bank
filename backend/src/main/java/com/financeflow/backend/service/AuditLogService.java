package com.financeflow.backend.service;

import com.financeflow.backend.entity.AuditLog;
import com.financeflow.backend.entity.User;
import com.financeflow.backend.repository.AuditLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditLogService {
    private static final Logger logger = LoggerFactory.getLogger(AuditLogService.class);
    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional
    public void log(String acao, String detalhes, User user) {
        logger.info("Audit Log: action='{}', details='{}', user='{}'", acao, detalhes, user != null ? user.getEmail() : "SYSTEM");
        AuditLog auditLog = AuditLog.builder()
                .acao(acao)
                .detalhes(detalhes)
                .user(user)
                .build();
        auditLogRepository.save(auditLog);
    }
}
