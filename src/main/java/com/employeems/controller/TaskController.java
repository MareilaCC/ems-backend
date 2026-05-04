package com.employeems.controller;

import com.employeems.model.Task;
import com.employeems.repository.TaskRepository;
import com.employeems.service.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/tasks")
@CrossOrigin(origins = "http://localhost:3000")
public class TaskController {
    
    @Autowired
    private TaskService taskService;
    
    @Autowired
    private TaskRepository taskRepository;

    @PostMapping
    public ResponseEntity<?> createTask(@RequestBody Task task) {
        try {
            return ResponseEntity.ok(taskService.createTask(task));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateTaskStatus(@PathVariable Long id, @RequestParam String status) {
        try {
            return ResponseEntity.ok(taskService.updateTaskStatus(id, status));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<?> getEmployeeTasks(@PathVariable Long employeeId) {
        try {
            return ResponseEntity.ok(taskService.getEmployeeTasks(employeeId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @GetMapping("/all")
    public ResponseEntity<?> getAllTasks() {
        try {
            return ResponseEntity.ok(taskRepository.findAll());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTask(@PathVariable Long id) {
        try {
            taskService.deleteTask(id);
            return ResponseEntity.ok("Task deleted successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // ============================================
    // NEW ENDPOINTS FOR APPROVAL WORKFLOW
    // ============================================

    /**
     * Employee submits task for approval with completion notes
     * PUT /api/tasks/{id}/submit?completionNotes=...
     */
    @PutMapping("/{id}/submit")
    public ResponseEntity<?> submitForApproval(@PathVariable Long id, @RequestParam String completionNotes) {
        try {
            return ResponseEntity.ok(taskService.submitForApproval(id, completionNotes));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Admin approves task with optional feedback
     * PUT /api/tasks/{id}/approve?feedback=...
     */
    @PutMapping("/{id}/approve")
    public ResponseEntity<?> approveTask(@PathVariable Long id, @RequestParam(required = false) String feedback) {
        try {
            return ResponseEntity.ok(taskService.approveTask(id, feedback != null ? feedback : "Approved"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Admin rejects task with required feedback
     * PUT /api/tasks/{id}/reject?feedback=...
     */
    @PutMapping("/{id}/reject")
    public ResponseEntity<?> rejectTask(@PathVariable Long id, @RequestParam String feedback) {
        try {
            return ResponseEntity.ok(taskService.rejectTask(id, feedback));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Delete task with confirmation
     * DELETE /api/tasks/{id}/confirm
     */
    @DeleteMapping("/{id}/confirm")
    public ResponseEntity<?> deleteTaskWithConfirm(@PathVariable Long id) {
        try {
            taskService.deleteTaskWithConfirm(id);
            return ResponseEntity.ok("Task deleted successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}