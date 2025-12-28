package com.ebank.controller;

import com.ebank.dto.DashboardDTO;
import com.ebank.dto.VirementDTO;
import com.ebank.service.DashboardService;
import com.ebank.service.VirementService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/client")
@CrossOrigin(origins = "http://localhost:3000")
public class ClientController {
    
    @Autowired
    private DashboardService dashboardService;
    
    @Autowired
    private VirementService virementService;
    
    @GetMapping("/dashboard")
    public ResponseEntity<?> getDashboard(
            @RequestParam(required = false) Long compteId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {
        try {
            String login = authentication.getName();
            DashboardDTO dashboard = dashboardService.getDashboard(login, compteId, page, size);
            return ResponseEntity.ok(dashboard);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                .body("{\"message\":\"" + e.getMessage() + "\"}");
        }
    }
    
    @PostMapping("/virement")
    public ResponseEntity<?> effectuerVirement(@Valid @RequestBody VirementDTO virementDTO,
                                                Authentication authentication) {
        try {
            virementService.effectuerVirement(virementDTO);
            return ResponseEntity.ok("{\"message\":\"Virement effectué avec succès\"}");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                .body("{\"message\":\"" + e.getMessage() + "\"}");
        }
    }
}

