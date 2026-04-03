package com.igor.cms.service.email;

public interface EmailService {

    void sendSimpleEmail(String to, String subject, String text);

    void sendHtmlEmail(String to, String subject, String htmlContent);

    void sendPasswordResetEmail(String to, String resetLink);
}