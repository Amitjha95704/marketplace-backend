package com.project.marketplace.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    // application.properties se 'from' email address laayega
    @Value("${spring.mail.from}")
    private String fromEmail;

    /**
     * Ek simple text-based email bhejta hai.
     * @param to Email address jisko bhejna hai
     * @param subject Email ka subject
     * @param body Email ka content
     */
    public void sendSimpleMessage(String to, String subject, String text) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(text);
            mailSender.send(message);
        } catch (Exception e) {
            // Production mein, yahaan behtar error logging honi chahiye
            System.err.println("Error sending email: " + e.getMessage());
        }
    }
}