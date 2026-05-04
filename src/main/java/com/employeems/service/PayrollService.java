package com.employeems.service;

import com.employeems.model.Attendance;
import com.employeems.model.Employee;
import com.employeems.model.Payroll;
import com.employeems.repository.AttendanceRepository;
import com.employeems.repository.EmployeeRepository;
import com.employeems.repository.PayrollRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.List;

@Service
public class PayrollService {
    @Autowired
    private PayrollRepository payrollRepository;
    
    @Autowired
    private EmployeeRepository employeeRepository;
    
    @Autowired
    private AttendanceRepository attendanceRepository;
    
    @Autowired
    private EmailService emailService;
    
    private static final int WORKING_DAYS_PER_MONTH = 22;
    
    public Payroll generatePayroll(Long employeeId, String month, Integer year) {
        Employee employee = employeeRepository.findById(employeeId)
            .orElseThrow(() -> new RuntimeException("Employee not found"));
        
        // Get the month and year
        int monthNumber = getMonthNumber(month);
        YearMonth yearMonth = YearMonth.of(year, monthNumber);
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();
        
        // Get attendance records for the month
        List<Attendance> attendances = attendanceRepository
            .findByEmployeeIdAndDateBetween(employeeId, startDate, endDate);
        
        // Calculate working days and absences
        int totalWorkDays = 0;
        int absentDays = 0;
        double totalLateHours = 0;
        int presentDays = 0;
        
        // Get all dates in the month
        for (LocalDate currentDate = startDate; currentDate.isBefore(endDate.plusDays(1)); currentDate = currentDate.plusDays(1)) {
            // Skip Sundays (optional - adjust based on company policy)
            if (currentDate.getDayOfWeek().getValue() == 7) { // Sunday
                continue;
            }
            totalWorkDays++;
            
            // Find attendance for this date using a temporary variable
            final LocalDate searchDate = currentDate;
            Attendance att = attendances.stream()
                .filter(a -> a.getDate().equals(searchDate))
                .findFirst()
                .orElse(null);
            
            if (att == null || att.getCheckIn() == null) {
                absentDays++;
            } else {
                presentDays++;
                // Calculate late hours (if check-in after 8:00 AM)
                LocalTime checkIn = att.getCheckIn();
                LocalTime expectedStart = LocalTime.of(8, 0); // 8:00 AM start time
                if (checkIn.isAfter(expectedStart)) {
                    long minutesLate = java.time.Duration.between(expectedStart, checkIn).toMinutes();
                    totalLateHours += minutesLate / 60.0;
                }
            }
        }
        
        // Calculate daily rate
        double dailyRate = employee.getSalary() / WORKING_DAYS_PER_MONTH;
        
        // Calculate deductions
        double absentDeduction = absentDays * dailyRate;
        double hourlyRate = dailyRate / 8; // 8 hours per day
        double lateDeduction = totalLateHours * hourlyRate;
        
        // Calculate allowances and net salary
        double allowances = employee.getSalary() * 0.10; // 10% allowances
        double totalDeductions = absentDeduction + lateDeduction;
        double netSalary = employee.getSalary() + allowances - totalDeductions;
        
        // Ensure net salary doesn't go below zero
        netSalary = Math.max(netSalary, 0);
        
        Payroll payroll = new Payroll();
        payroll.setEmployeeId(employeeId);
        payroll.setMonth(month);
        payroll.setYear(year);
        payroll.setBasicSalary(employee.getSalary());
        payroll.setAllowances(allowances);
        payroll.setDeductions(totalDeductions);
        payroll.setNetSalary(netSalary);
        payroll.setStatus("GENERATED");
        
        Payroll saved = payrollRepository.save(payroll);
        
        // Send email notification to employee
        emailService.sendPayrollEmail(
            employee.getEmail(),
            employee.getFirstName() + " " + employee.getLastName(),
            month,
            year,
            netSalary
        );
        
        // Print details to console
        System.out.println("========================================");
        System.out.println("PAYROLL DETAILS FOR " + employee.getFirstName() + " " + employee.getLastName());
        System.out.println("Month: " + month + " " + year);
        System.out.println("Basic Salary: ₱" + employee.getSalary());
        System.out.println("Working Days: " + totalWorkDays);
        System.out.println("Present Days: " + presentDays);
        System.out.println("Absent Days: " + absentDays);
        System.out.println("Total Late Hours: " + totalLateHours);
        System.out.println("Daily Rate: ₱" + String.format("%.2f", dailyRate));
        System.out.println("Absent Deduction: ₱" + String.format("%.2f", absentDeduction));
        System.out.println("Late Deduction: ₱" + String.format("%.2f", lateDeduction));
        System.out.println("Total Deductions: ₱" + String.format("%.2f", totalDeductions));
        System.out.println("Allowances (10%): ₱" + String.format("%.2f", allowances));
        System.out.println("Net Salary: ₱" + String.format("%.2f", netSalary));
        System.out.println("Email sent to: " + employee.getEmail());
        System.out.println("========================================");
        
        return saved;
    }
    
    public List<Payroll> getEmployeePayroll(Long employeeId) {
        return payrollRepository.findByEmployeeId(employeeId);
    }
    
    public List<Payroll> getAllPayroll() {
        return payrollRepository.findAll();
    }
    
    public void deletePayroll(Long id) {
        if (payrollRepository.existsById(id)) {
            payrollRepository.deleteById(id);
        } else {
            throw new RuntimeException("Payroll record not found");
        }
    }
    
    private int getMonthNumber(String month) {
        switch (month.toLowerCase()) {
            case "january": return 1;
            case "february": return 2;
            case "march": return 3;
            case "april": return 4;
            case "may": return 5;
            case "june": return 6;
            case "july": return 7;
            case "august": return 8;
            case "september": return 9;
            case "october": return 10;
            case "november": return 11;
            case "december": return 12;
            default: return 1;
        }
    }
}