package com.ebank.service;

import com.ebank.dto.LoginRequest;
import com.ebank.dto.LoginResponse;
import com.ebank.entity.User;
import com.ebank.repository.UserRepository;
import com.ebank.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    public LoginResponse authenticate(LoginRequest request) {
        User user = userRepository.findByLogin(request.getLogin())
            .orElseThrow(() -> new RuntimeException("Login ou mot de passe erronés"));
        
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Login ou mot de passe erronés");
        }
        
        String token = jwtUtil.generateToken(user.getLogin(), user.getRole().name());
        return new LoginResponse(token, user.getRole().name(), user.getId());
    }
    
    public void changePassword(String login, String oldPassword, String newPassword) {
        User user = userRepository.findByLogin(login)
            .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new RuntimeException("Ancien mot de passe incorrect");
        }
        
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }
}

