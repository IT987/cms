package com.igor.cms.service.email;

import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;

@Service
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    public EmailServiceImpl(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Override
    public void sendSimpleEmail(String to, String subject, String text) {
        sendHtmlEmail(to, subject, text);
    }

    @Override
    public void sendHtmlEmail(String to, String subject, String htmlContent) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);

            mailSender.send(message);

            System.out.println("📧 Email sent successfully to: " + to);

        } catch (Exception e) {
            System.out.println("⚠️ Email sending failed (ignored for bootstrap)");
            e.printStackTrace();
        }
    }

    @Override
    public void sendPasswordResetEmail(String to, String resetLink) {

        String html = """
            <html>
                <body>
                    <h2>Password Reset</h2>
                    <p>Click link below:</p>
                    <a href="%s">Reset Password</a>
                    <p>Expires in 30 minutes.</p>
                </body>
            </html>
        """.formatted(resetLink);

        sendHtmlEmail(to, "Password Reset", html);
    }
}