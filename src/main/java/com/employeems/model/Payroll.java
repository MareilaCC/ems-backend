package com.employeems.model;

import lombok.*;
import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "payroll")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Payroll {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "employee_id")
    private Long employeeId;
    
    private String month;
    private Integer year;
    
    @Column(name = "basic_salary")
    private Double basicSalary;
    
    private Double allowances;
    private Double deductions;
    
    @Column(name = "net_salary")
    private Double netSalary;
    
    private String status;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
}