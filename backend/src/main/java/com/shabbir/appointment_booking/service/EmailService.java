package com.shabbir.appointment_booking.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    public void sendOtpEmail(String toEmail, String name, String otp, String purpose) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("Your OTP for " + purpose + " - SOT PDPU");

            String body = buildOtpEmailBody(name, otp, purpose);
            helper.setText(body, true);

            mailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send email: " + e.getMessage());
        }
    }

    public void sendBookingConfirmationEmail(String toEmail, String name, String meetingType, String date, String time) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("Meeting Request Submitted - SOT PDPU");

            String body = "<h2>Hello " + name + ",</h2>"
                    + "<p>Your meeting request has been submitted successfully.</p>"
                    + "<p><b>Meeting Type:</b> " + meetingType + "</p>"
                    + "<p><b>Date:</b> " + date + "</p>"
                    + "<p><b>Time:</b> " + time + "</p>"
                    + "<p>You will be notified once the admin approves your request.</p>"
                    + "<br><p>SOT PDPU Department</p>";

            helper.setText(body, true);
            mailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send email: " + e.getMessage());
        }
    }

    public void sendBookingStatusEmail(String toEmail, String name, String meetingType, String date, String time, String status) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("Meeting Request " + status + " - SOT PDPU");

            String color = status.equals("APPROVED") ? "green" : "red";
            String body = "<h2>Hello " + name + ",</h2>"
                    + "<p>Your meeting request has been <b style='color:" + color
                    + "'>" + status + "</b>.</p>"
                    + "<p><b>Meeting Type:</b> " + meetingType + "</p>"
                    + "<p><b>Date:</b> " + date + "</p>"
                    + "<p><b>Time:</b> " + time + "</p>"
                    + "<br><p>SOT PDPU Department</p>";

            helper.setText(body, true);
            mailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send email: " + e.getMessage());
        }
    }

    private String buildOtpEmailBody(String name, String otp, String purpose) {
        return "<h2>Hello " + name + ",</h2>"
                + "<p>Your OTP for <b>" + purpose + "</b> is:</p>"
                + "<h1 style='color:#4A90E2; letter-spacing: 8px'>" + otp + "</h1>"
                + "<p>This OTP is valid for <b>10 minutes</b>.</p>"
                + "<p>If you did not request this, please ignore this email.</p>"
                + "<br><p>SOT PDPU Department</p>";
    }
}