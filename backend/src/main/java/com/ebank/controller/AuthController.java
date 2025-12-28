package com.ebank.controller;

import com.ebank.dto.ChangePasswordDTO;
import com.ebank.dto.LoginRequest;
import com.ebank.dto.LoginResponse;
import com.ebank.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:3000")
public class AuthController {
    
    @Autowired
    private AuthService authService;
    
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        try {
            LoginResponse response = authService.authenticate(request);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                .body("{\"message\":\"" + e.getMessage() + "\"}");
        }
    }
    
    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@Valid @RequestBody ChangePasswordDTO changePasswordDTO,
                                           Authentication authentication) {
        try {
            String login = authentication.getName();
            authService.changePassword(login, changePasswordDTO.getOldPassword(), 
                                      changePasswordDTO.getNewPassword());
            return ResponseEntity.ok("{\"message\":\"Mot de passe modifié avec succès\"}");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                .body("{\"message\":\"" + e.getMessage() + "\"}");
        }
    }
}

