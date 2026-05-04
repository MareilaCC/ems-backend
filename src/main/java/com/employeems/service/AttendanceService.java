package com.employeems.service;

import com.employeems.model.Attendance;
import com.employeems.repository.AttendanceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
public class AttendanceService {
    @Autowired
    private AttendanceRepository attendanceRepository;
    
    public Attendance checkIn(Long employeeId) {
        LocalDate today = LocalDate.now();
        Attendance attendance = attendanceRepository.findByEmployeeIdAndDate(employeeId, today)
            .orElse(new Attendance());
        
        attendance.setEmployeeId(employeeId);
        attendance.setDate(today);
        attendance.setCheckIn(LocalTime.now());
        attendance.setStatus("PRESENT");
        
        return attendanceRepository.save(attendance);
    }
    
    public Attendance checkOut(Long employeeId) {
        LocalDate today = LocalDate.now();
        Attendance attendance = attendanceRepository.findByEmployeeIdAndDate(employeeId, today)
            .orElseThrow(() -> new RuntimeException("No check-in record found"));
        
        LocalTime checkOut = LocalTime.now();
        attendance.setCheckOut(checkOut);
        
        LocalTime checkIn = attendance.getCheckIn();
        double hours = (checkOut.getHour() - checkIn.getHour()) + 
                      (checkOut.getMinute() - checkIn.getMinute()) / 60.0;
        attendance.setWorkingHours(hours);
        
        return attendanceRepository.save(attendance);
    }
    
    public List<Attendance> getEmployeeAttendance(Long employeeId) {
        return attendanceRepository.findByEmployeeIdAndDateBetween(
            employeeId, LocalDate.now().minusMonths(1), LocalDate.now());
    }
}