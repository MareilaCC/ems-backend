package com.employeems.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LoginResponse {
    private String token;
    private String username;
    private String role;
    private Boolean firstLogin;
    private Long userId;
    private Long employeeId;
}