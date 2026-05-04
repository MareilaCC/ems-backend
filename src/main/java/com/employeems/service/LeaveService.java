package com.employeems.service;

import com.employeems.model.Employee;
import com.employeems.model.LeaveRequest;
import com.employeems.repository.EmployeeRepository;
import com.employeems.repository.LeaveRequestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class LeaveService {
    @Autowired
    private LeaveRequestRepository leaveRequestRepository;
    
    @Autowired
    private EmployeeRepository employeeRepository;
    
    @Autowired
    private EmailService emailService;
    
    public LeaveRequest requestLeave(LeaveRequest leaveRequest) {
        leaveRequest.setStatus("PENDING");
        leaveRequest.setRequestDate(LocalDateTime.now());
        return leaveRequestRepository.save(leaveRequest);
    }
    
    public LeaveRequest approveLeave(Long id) {
        LeaveRequest leave = leaveRequestRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Leave request not found"));
        leave.setStatus("APPROVED");
        LeaveRequest saved = leaveRequestRepository.save(leave);
        
        // Send email notification to employee
        Employee employee = employeeRepository.findById(leave.getEmployeeId()).orElse(null);
        if (employee != null) {
            emailService.sendLeaveStatusEmail(
                employee.getEmail(),
                employee.getFirstName() + " " + employee.getLastName(),
                leave.getLeaveType(),
                leave.getStartDate().toString(),
                leave.getEndDate().toString(),
                "APPROVED",
                "Your leave request has been approved."
            );
        }
        
        return saved;
    }
    
    public LeaveRequest rejectLeave(Long id) {
        LeaveRequest leave = leaveRequestRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Leave request not found"));
        leave.setStatus("REJECTED");
        LeaveRequest saved = leaveRequestRepository.save(leave);
        
        // Send email notification to employee
        Employee employee = employeeRepository.findById(leave.getEmployeeId()).orElse(null);
        if (employee != null) {
            emailService.sendLeaveStatusEmail(
                employee.getEmail(),
                employee.getFirstName() + " " + employee.getLastName(),
                leave.getLeaveType(),
                leave.getStartDate().toString(),
                leave.getEndDate().toString(),
                "REJECTED",
                "Your leave request has been rejected. Please contact HR for more information."
            );
        }
        
        return saved;
    }
    
    public List<LeaveRequest> getEmployeeLeaves(Long employeeId) {
        return leaveRequestRepository.findByEmployeeId(employeeId);
    }
    
    public List<LeaveRequest> getPendingLeaves() {
        return leaveRequestRepository.findByStatus("PENDING");
    }
}