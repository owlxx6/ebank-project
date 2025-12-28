package com.ebank.controller;

import com.ebank.dto.AgentDashboardDTO;
import com.ebank.dto.ClientDTO;
import com.ebank.dto.ClientListDTO;
import com.ebank.dto.CompteBancaireDTO;
import com.ebank.dto.CompteListDTO;
import com.ebank.entity.Client;
import com.ebank.entity.CompteBancaire;
import com.ebank.service.AgentService;
import com.ebank.service.ClientService;
import com.ebank.service.CompteBancaireService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/agent")
@CrossOrigin(origins = "http://localhost:3000")
public class AgentController {
    
    @Autowired
    private ClientService clientService;
    
    @Autowired
    private CompteBancaireService compteBancaireService;
    
    @Autowired
    private AgentService agentService;
    
    @GetMapping("/dashboard")
    public ResponseEntity<?> getDashboard() {
        try {
            AgentDashboardDTO dashboard = agentService.getDashboard();
            return ResponseEntity.ok(dashboard);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body("{\"message\":\"Erreur lors de la récupération du tableau de bord: " + e.getMessage() + "\"}");
        }
    }
    
    @GetMapping("/clients")
    public ResponseEntity<?> getAllClients() {
        try {
            List<ClientListDTO> clients = agentService.getAllClients();
            return ResponseEntity.ok(clients);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body("{\"message\":\"Erreur lors de la récupération des clients: " + e.getMessage() + "\"}");
        }
    }
    
    @GetMapping("/comptes")
    public ResponseEntity<?> getAllComptes() {
        try {
            List<CompteListDTO> comptes = agentService.getAllComptes();
            return ResponseEntity.ok(comptes);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body("{\"message\":\"Erreur lors de la récupération des comptes: " + e.getMessage() + "\"}");
        }
    }
    
    @PostMapping("/clients")
    public ResponseEntity<?> createClient(@Valid @RequestBody ClientDTO clientDTO) {
        try {
            Client client = clientService.createClient(clientDTO);
            return ResponseEntity.ok("{\"message\":\"Client créé avec succès\", \"id\":" + client.getId() + "}");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                .body("{\"message\":\"" + e.getMessage() + "\"}");
        }
    }
    
    @PostMapping("/comptes")
    public ResponseEntity<?> createCompte(@Valid @RequestBody CompteBancaireDTO compteDTO) {
        try {
            CompteBancaire compte = compteBancaireService.createCompte(compteDTO);
            return ResponseEntity.ok("{\"message\":\"Compte bancaire créé avec succès\", \"id\":" + compte.getId() + "}");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                .body("{\"message\":\"" + e.getMessage() + "\"}");
        }
    }
}

