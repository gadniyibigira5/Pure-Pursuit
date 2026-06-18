package com.school;

import javax.mail.*;
import javax.mail.internet.*;
import java.util.Properties;

public class EmailSender {
    
    // ========== EMAIL CONFIGURATION ==========
    private static final String FROM_EMAIL = "gadniyibigira5@gmail.com";
    private static final String FROM_PASSWORD = "pllippczgikuhctc";  // Your App Password
    // =========================================
    
    public static boolean sendRegistrationEmail(String toEmail, String studentName, String studentId, String studentClass) {
        
        if (toEmail == null || toEmail.isEmpty()) {
            System.out.println("No email provided, skipping notification");
            return false;
        }
        
        Properties props = new Properties();
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.ssl.trust", "smtp.gmail.com");
        props.put("mail.smtp.connectiontimeout", "10000");
        props.put("mail.smtp.timeout", "10000");
        
        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(FROM_EMAIL, FROM_PASSWORD);
            }
        });
        
        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(FROM_EMAIL, "Student Management System"));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
            message.setSubject("Student Registration Confirmation - " + studentName);
            
            String htmlContent = createRegistrationEmailContent(studentName, studentId, studentClass);
            message.setContent(htmlContent, "text/html");
            
            Transport.send(message);
            System.out.println("Email sent successfully to: " + toEmail);
            return true;
            
        } catch (AuthenticationFailedException e) {
            System.err.println("Authentication failed! Check your email/password.");
            System.err.println("Error: " + e.getMessage());
            return false;
        } catch (MessagingException e) {
            System.err.println("Failed to send email: " + e.getMessage());
            return false;
        } catch (Exception e) {
            System.err.println("Unexpected error: " + e.getMessage());
            return false;
        }
    }
    
    // ========== METHOD FOR CUSTOM EMAILS ==========
    public static boolean sendCustomEmail(String toEmail, String subject, String htmlContent) {
        if (toEmail == null || toEmail.isEmpty()) {
            System.out.println("No email provided, skipping");
            return false;
        }
        
        Properties props = new Properties();
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.ssl.trust", "smtp.gmail.com");
        props.put("mail.smtp.connectiontimeout", "10000");
        props.put("mail.smtp.timeout", "10000");
        
        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(FROM_EMAIL, FROM_PASSWORD);
            }
        });
        
        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(FROM_EMAIL, "GREENWOOD SCHOOL"));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
            message.setSubject(subject);
            message.setContent(htmlContent, "text/html");
            
            Transport.send(message);
            System.out.println("Custom email sent to: " + toEmail);
            return true;
            
        } catch (AuthenticationFailedException e) {
            System.err.println("Authentication failed! Check your email/password.");
            System.err.println("Error: " + e.getMessage());
            return false;
        } catch (MessagingException e) {
            System.err.println("Failed to send custom email: " + e.getMessage());
            return false;
        } catch (Exception e) {
            System.err.println("Unexpected error: " + e.getMessage());
            return false;
        }
    }
    // ================================================
    
    public static String getFromEmail() {
        return FROM_EMAIL;
    }
    
    public static String getFromPassword() {
        return FROM_PASSWORD;
    }
    
    private static String createRegistrationEmailContent(String studentName, String studentId, String studentClass) {
        return "<!DOCTYPE html>" +
               "<html>" +
               "<head><style>" +
               "body { font-family: 'Segoe UI', Arial, sans-serif; background-color: #f4f4f4; margin: 0; padding: 20px; }" +
               ".container { max-width: 600px; margin: 0 auto; background: white; border-radius: 15px; overflow: hidden; box-shadow: 0 5px 20px rgba(0,0,0,0.1); }" +
               ".header { background: linear-gradient(135deg, #405de6, #5b51d8, #833ab4); color: white; padding: 30px; text-align: center; }" +
               ".header h1 { margin: 0; font-size: 28px; }" +
               ".content { padding: 30px; }" +
               ".card { background: #f8f9fa; border-radius: 10px; padding: 20px; margin: 20px 0; }" +
               ".info-row { display: flex; justify-content: space-between; padding: 10px 0; border-bottom: 1px solid #e0e0e0; }" +
               ".info-label { font-weight: bold; color: #405de6; }" +
               ".info-value { color: #333; }" +
               ".footer { background: #f1f1f1; padding: 20px; text-align: center; color: #666; font-size: 12px; }" +
               "</style></head>" +
               "<body>" +
               "<div class='container'>" +
               "<div class='header'>" +
               "<h1>🎓 Registration Successful!</h1>" +
               "<p>Welcome to Student Management System</p>" +
               "</div>" +
               "<div class='content'>" +
               "<p>Dear <strong>" + studentName + "</strong>,</p>" +
               "<p>Your registration has been successfully completed.</p>" +
               "<div class='card'>" +
               "<h3 style='margin-top:0; color:#405de6;'>Student Information</h3>" +
               "<div class='info-row'><span class='info-label'>Student ID:</span><span class='info-value'>" + studentId + "</span></div>" +
               "<div class='info-row'><span class='info-label'>Full Name:</span><span class='info-value'>" + studentName + "</span></div>" +
               "<div class='info-row'><span class='info-label'>Class:</span><span class='info-value'>" + studentClass + "</span></div>" +
               "<div class='info-row'><span class='info-label'>Registration Date:</span><span class='info-value'>" + java.time.LocalDate.now() + "</span></div>" +
               "</div>" +
               "<p>Keep your Student ID for future reference.</p>" +
               "</div>" +
               "<div class='footer'>" +
               "<p>© 2025 Student Management System | Automated message</p>" +
               "</div>" +
               "</div>" +
               "</body>" +
               "</html>";
    }
}