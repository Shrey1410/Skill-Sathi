package com.skillsathi.backend.utility.service;

import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Builds and asynchronously sends plain-text email messages.
 */
@Service
public class EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender javaMailSender;

    EmailService(JavaMailSender javaMailSender) {
        this.javaMailSender = javaMailSender;
    }

    /**
     * Creates and sends a plain-text message to the supplied recipient.
     * 
     * @param to recipient email address
     * @param subject message subject
     * @param body plain-text message body
     */
    @Async("emailExecutor")
    public void sendEmail(String to, String subject, String body) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);
        try {
            javaMailSender.send(message);
        } catch (MailException exception) {
            logger.error("Unable to send email to {} exception occured: {}", to, exception.getMessage());
            throw exception;
        }
    }

}
