package com.company.project.event;

import com.company.project.domain.UserRegisteredEvent;
import com.company.project.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserRegisteredEventListener {

    private final EmailService emailService;

    @Async("applicationTaskExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleUserRegistered(UserRegisteredEvent event) {
        log.info("Processing UserRegisteredEvent for userId={}", event.userId());
        try {
            emailService.sendWelcomeEmail(event.email(), event.fullName());
        } catch (Exception ex) {
            log.error("Failed to send welcome email for userId={}: {}", event.userId(), ex.getMessage());
        }
    }
}