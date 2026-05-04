package com.employeems.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    
    @Autowired
    private JavaMailSender mailSender;
    
    @Value("${app.email.from}")
    private String fromEmail;
    
    public void sendSimpleEmail(String to, String subject, String body) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            System.out.println("Email sent to: " + to);
        } catch (Exception e) {
            System.err.println("Failed to send email to: " + to);
            e.printStackTrace();
        }
    }
    
    public void sendWelcomeEmail(String to, String name, String username, String tempPassword) {
        String subject = "Welcome to Employee Management System";
        String body = String.format(
            "Dear %s,\n\n" +
            "Your account has been created in the Employee Management System.\n\n" +
            "Login Credentials:\n" +
            "Username: %s\n" +
            "Temporary Password: %s\n\n" +
            "Please login and change your password immediately.\n\n" +
            "Login URL: http://localhost:3000\n\n" +
            "Best regards,\n" +
            "EMS Admin Team",
            name, username, tempPassword
        );
        sendSimpleEmail(to, subject, body);
    }
    
    public void sendLeaveStatusEmail(String to, String name, String leaveType, String startDate, String endDate, String status, String remarks) {
        String subject = "Leave Request " + status + " - " + leaveType;
        String body = String.format(
            "Dear %s,\n\n" +
            "Your leave request has been %s.\n\n" +
            "Leave Details:\n" +
            "Type: %s\n" +
            "From: %s\n" +
            "To: %s\n" +
            "Remarks: %s\n\n" +
            "Best regards,\n" +
            "EMS Admin Team",
            name, status.toLowerCase(), leaveType, startDate, endDate, remarks != null ? remarks : "None"
        );
        sendSimpleEmail(to, subject, body);
    }
    
    public void sendTaskAssignmentEmail(String to, String name, String taskTitle, String description, String dueDate, String priority) {
        String subject = "New Task Assigned: " + taskTitle;
        String body = String.format(
            "Dear %s,\n\n" +
            "A new task has been assigned to you.\n\n" +
            "Task Details:\n" +
            "Title: %s\n" +
            "Description: %s\n" +
            "Due Date: %s\n" +
            "Priority: %s\n\n" +
            "Please login to view and complete the task.\n\n" +
            "Best regards,\n" +
            "EMS Admin Team",
            name, taskTitle, description, dueDate != null ? dueDate : "Not set", priority
        );
        sendSimpleEmail(to, subject, body);
    }
    
    public void sendTaskStatusEmail(String to, String name, String taskTitle, String status, String feedback) {
        String subject = "Task " + status + " - " + taskTitle;
        String body = String.format(
            "Dear %s,\n\n" +
            "Your task '%s' has been %s.\n\n" +
            "Feedback: %s\n\n" +
            "Best regards,\n" +
            "EMS Admin Team",
            name, taskTitle, status.toLowerCase(), feedback != null ? feedback : "No feedback provided"
        );
        sendSimpleEmail(to, subject, body);
    }
    
    public void sendPayrollEmail(String to, String name, String month, int year, double netSalary) {
        String subject = "Payroll Generated - " + month + " " + year;
        String body = String.format(
            "Dear %s,\n\n" +
            "Your payroll for %s %d has been generated.\n\n" +
            "Net Salary: ₱%.2f\n\n" +
            "Please login to view your complete payslip.\n\n" +
            "Best regards,\n" +
            "EMS Admin Team",
            name, month, year, netSalary
        );
        sendSimpleEmail(to, subject, body);
    }
}