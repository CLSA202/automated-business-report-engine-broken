package com.abre.report.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class EmailService {

    @Autowired(required = false)
    private JavaMailSender mailSender;

    /**
     * Sends a report as an email attachment to all recipients.
     * Falls back to logging if mail is not configured (test profile).
     */
    public void sendReport(String reportId, byte[] attachment, String format, List<String> recipients) {
        if (mailSender == null) {
            log.info("[EMAIL STUB] Would send report '{}' ({}) to: {}", reportId, format, recipients);
            return;
        }

        String filename = reportId + "_report." + format.toLowerCase();
        String mimeType = format.equalsIgnoreCase("pdf")
                ? "application/pdf"
                : "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

        for (String recipient : recipients) {
            try {
                MimeMessage message = mailSender.createMimeMessage();
                MimeMessageHelper helper = new MimeMessageHelper(message, true);
                helper.setTo(recipient);
                helper.setSubject("Report: " + reportId);
                helper.setText("Please find the attached report for '" + reportId + "'.\n\nGenerated automatically by ABRE.");
                helper.addAttachment(filename, new ByteArrayResource(attachment), mimeType);
                mailSender.send(message);
                log.info("Report '{}' sent to {}", reportId, recipient);
            } catch (MessagingException e) {
                log.error("Failed to send report '{}' to {}: {}", reportId, recipient, e.getMessage());
            }
        }
    }
}
