package com.employeems.controller;

import com.employeems.service.PayrollService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payroll")
@CrossOrigin(origins = "http://localhost:3000")
public class PayrollController {
    
    @Autowired
    private PayrollService payrollService;

    @PostMapping("/generate")
    public ResponseEntity<?> generatePayroll(@RequestParam Long employeeId, @RequestParam String month, @RequestParam Integer year) {
        try {
            return ResponseEntity.ok(payrollService.generatePayroll(employeeId, month, year));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<?> getEmployeePayroll(@PathVariable Long employeeId) {
        try {
            return ResponseEntity.ok(payrollService.getEmployeePayroll(employeeId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @GetMapping("/all")
    public ResponseEntity<?> getAllPayroll() {
        try {
            return ResponseEntity.ok(payrollService.getAllPayroll());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePayroll(@PathVariable Long id) {
        try {
            payrollService.deletePayroll(id);
            return ResponseEntity.ok("Payroll record deleted successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}