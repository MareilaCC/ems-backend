package com.employeems.service;

import com.employeems.dto.*;
import com.employeems.model.User;
import com.employeems.repository.UserRepository;
import com.employeems.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.UUID;  // ← ADD THIS IMPORT

@Service
public class AuthService {
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    public LoginResponse authenticate(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
            .orElseThrow(() -> new RuntimeException("Invalid credentials"));
        
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }
        
        String token = jwtUtil.generateToken(user.getUsername(), user.getRole());
        
        return new LoginResponse(
            token,
            user.getUsername(),
            user.getRole(),
            user.getFirstLogin(),
            user.getId(),
            user.getEmployeeId()
        );
    }
    
    public void changePassword(Long userId, ChangePasswordRequest request) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new RuntimeException("Current password is incorrect");
        }
        
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setFirstLogin(false);
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
    }
    
    public void forgotPassword(String email) {
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("Email not found"));
        
        // Generate temporary password
        String tempPassword = UUID.randomUUID().toString().substring(0, 8);
        
        // Update password
        user.setPassword(passwordEncoder.encode(tempPassword));
        user.setFirstLogin(true);
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
        
        // In real implementation, send email here
        // For demo, print to console
        System.out.println("========================================");
        System.out.println("FORGOT PASSWORD REQUEST");
        System.out.println("Email: " + email);
        System.out.println("Temporary Password: " + tempPassword);
        System.out.println("========================================");
    }
}