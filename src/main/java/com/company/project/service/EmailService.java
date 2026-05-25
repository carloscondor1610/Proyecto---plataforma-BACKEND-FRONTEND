package com.company.project.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    @Value("${app.mail.enabled:true}")
    private boolean mailEnabled;

    @Value("${app.mail.from:no-reply@iwp.local}")
    private String from;

    @Value("${app.mail.password-reset-base-url:http://localhost:5173/reset-password?token=}")
    private String passwordResetBaseUrl;

    @Async("applicationTaskExecutor")
    public void sendWelcomeEmail(String to, String fullName) {
        if (!mailEnabled) {
            log.info("Email sending is disabled. Skipping welcome email for {}", to);
            return;
        }

        try {
            Context ctx = new Context();
            ctx.setVariable("fullName", fullName);
            ctx.setVariable("appName", "Intelligent Workflow Platform");

            String html = templateEngine.process("email/welcome", ctx);

            sendHtmlEmail(to, "Welcome to Intelligent Workflow Platform", html);
            log.info("Welcome email sent to {}", to);
        } catch (Exception ex) {
            log.warn("Could not send welcome email to {}: {}", to, ex.getMessage());
        }
    }

    @Async("applicationTaskExecutor")
    public void sendPasswordResetEmail(String to, String fullName, String resetToken) {
        if (!mailEnabled) {
            log.info("Email sending is disabled. Skipping password reset email for {}", to);
            return;
        }

        try {
            Context ctx = new Context();
            ctx.setVariable("fullName", fullName);
            ctx.setVariable("resetUrl", passwordResetBaseUrl + resetToken);
            ctx.setVariable("expirationMinutes", 30);

            String html = templateEngine.process("email/password-reset", ctx);

            sendHtmlEmail(to, "Password reset instructions", html);
            log.info("Password reset email sent to {}", to);
        } catch (Exception ex) {
            log.warn("Could not send password reset email to {}: {}", to, ex.getMessage());
        }
    }

    @Async("applicationTaskExecutor")
    public void sendWorkflowExecutionEmail(String to, String fullName, String workflowName, String status) {
        if (!mailEnabled) {
            log.info("Email sending is disabled. Skipping workflow execution email for {}", to);
            return;
        }

        try {
            Context ctx = new Context();
            ctx.setVariable("fullName", fullName);
            ctx.setVariable("workflowName", workflowName);
            ctx.setVariable("status", status);

            String html = templateEngine.process("email/workflow-execution", ctx);

            sendHtmlEmail(to, "Workflow execution: " + workflowName, html);
            log.info("Execution email sent to {} for workflow {}", to, workflowName);
        } catch (Exception ex) {
            log.warn("Could not send execution email to {}: {}", to, ex.getMessage());
        }
    }

    private void sendHtmlEmail(String to, String subject, String htmlBody) throws MessagingException, MailException {
        MimeMessage message = mailSender.createMimeMessage();

        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        helper.setFrom(from);
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(htmlBody, true);

        mailSender.send(message);
    }
}
