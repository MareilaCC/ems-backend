package com.employeems.service;

import com.employeems.model.Employee;
import com.employeems.model.Task;
import com.employeems.repository.EmployeeRepository;
import com.employeems.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class TaskService {
    @Autowired
    private TaskRepository taskRepository;
    
    @Autowired
    private EmployeeRepository employeeRepository;
    
    @Autowired
    private EmailService emailService;
    
    public Task createTask(Task task) {
        task.setStatus("PENDING");
        task.setCreatedAt(LocalDateTime.now());
        Task saved = taskRepository.save(task);
        
        // Send email notification to assigned employee
        Employee employee = employeeRepository.findById(task.getAssignedTo()).orElse(null);
        if (employee != null) {
            emailService.sendTaskAssignmentEmail(
                employee.getEmail(),
                employee.getFirstName() + " " + employee.getLastName(),
                task.getTitle(),
                task.getDescription(),
                task.getDueDate() != null ? task.getDueDate().toString() : null,
                task.getPriority()
            );
        }
        
        return saved;
    }
    
    public Task updateTaskStatus(Long id, String status) {
        Task task = taskRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Task not found"));
        task.setStatus(status);
        return taskRepository.save(task);
    }
    
    public List<Task> getEmployeeTasks(Long employeeId) {
        return taskRepository.findByAssignedTo(employeeId);
    }
    
    public void deleteTask(Long id) {
        taskRepository.deleteById(id);
    }
    
    // ============================================
    // NEW METHODS FOR APPROVAL WORKFLOW
    // ============================================
    
    /**
     * Employee submits task for admin approval
     */
    public Task submitForApproval(Long id, String completionNotes) {
        Task task = taskRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Task not found"));
        task.setStatus("PENDING_APPROVAL");
        task.setCompletionNotes(completionNotes);
        task.setSubmittedDate(LocalDateTime.now());
        return taskRepository.save(task);
    }
    
    /**
     * Admin approves the task - marks as COMPLETED
     */
    public Task approveTask(Long id, String feedback) {
        Task task = taskRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Task not found"));
        task.setStatus("COMPLETED");
        task.setFeedback(feedback);
        task.setApprovedDate(LocalDateTime.now());
        Task saved = taskRepository.save(task);
        
        // Send email notification to assigned employee
        Employee employee = employeeRepository.findById(task.getAssignedTo()).orElse(null);
        if (employee != null) {
            emailService.sendTaskStatusEmail(
                employee.getEmail(),
                employee.getFirstName() + " " + employee.getLastName(),
                task.getTitle(),
                "APPROVED",
                feedback
            );
        }
        
        return saved;
    }
    
    /**
     * Admin rejects the task - sends back to PENDING with feedback
     */
    public Task rejectTask(Long id, String feedback) {
        Task task = taskRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Task not found"));
        task.setStatus("PENDING");
        task.setFeedback(feedback);
        task.setRejectedDate(LocalDateTime.now());
        Task saved = taskRepository.save(task);
        
        // Send email notification to assigned employee
        Employee employee = employeeRepository.findById(task.getAssignedTo()).orElse(null);
        if (employee != null) {
            emailService.sendTaskStatusEmail(
                employee.getEmail(),
                employee.getFirstName() + " " + employee.getLastName(),
                task.getTitle(),
                "REJECTED",
                feedback
            );
        }
        
        return saved;
    }
    
    /**
     * Delete task with confirmation
     */
    public void deleteTaskWithConfirm(Long id) {
        if (taskRepository.existsById(id)) {
            taskRepository.deleteById(id);
        } else {
            throw new RuntimeException("Task not found");
        }
    }
}