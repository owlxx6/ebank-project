package com.ebank.service;

import com.ebank.dto.CompteInfoDTO;
import com.ebank.dto.DashboardDTO;
import com.ebank.dto.OperationDTO;
import com.ebank.entity.Client;
import com.ebank.entity.CompteBancaire;
import com.ebank.entity.Operation;
import com.ebank.repository.ClientRepository;
import com.ebank.repository.CompteBancaireRepository;
import com.ebank.repository.OperationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DashboardService {
    
    @Autowired
    private ClientRepository clientRepository;
    
    @Autowired
    private CompteBancaireRepository compteBancaireRepository;
    
    @Autowired
    private OperationRepository operationRepository;
    
    public DashboardDTO getDashboard(String login, Long compteId, int page, int size) {
        // Récupérer le client via le login de l'utilisateur
        Client client = clientRepository.findAll().stream()
            .filter(c -> c.getUser() != null && c.getUser().getLogin().equals(login))
            .findFirst()
            .orElseThrow(() -> new RuntimeException("Client non trouvé"));
        
        // Récupérer tous les comptes du client
        List<CompteBancaire> comptes = compteBancaireRepository.findByClientId(client.getId());
        
        if (comptes.isEmpty()) {
            throw new RuntimeException("Aucun compte bancaire trouvé");
        }
        
        // Déterminer le compte à afficher
        CompteBancaire compte;
        if (compteId != null) {
            compte = comptes.stream()
                .filter(c -> c.getId().equals(compteId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Compte non trouvé"));
        } else {
            // Par défaut, afficher le compte récemment mouvementé
            compte = getCompteRecemmentMouvemente(comptes);
        }
        
        // Récupérer les opérations avec pagination
        Pageable pageable = PageRequest.of(page, size);
        Page<Operation> operationsPage = operationRepository.findByCompteIdOrderByDateOperationDesc(
            compte.getId(), pageable);
        
        // Convertir en DTO
        List<OperationDTO> operationsDTO = operationsPage.getContent().stream()
            .map(this::convertToOperationDTO)
            .collect(Collectors.toList());
        
        // Convertir les comptes en DTO
        List<CompteInfoDTO> comptesDTO = comptes.stream()
            .map(c -> new CompteInfoDTO(c.getId(), c.getRib(), c.getStatut().name()))
            .collect(Collectors.toList());
        
        DashboardDTO dashboard = new DashboardDTO();
        dashboard.setRib(compte.getRib());
        dashboard.setSolde(compte.getSolde());
        dashboard.setOperations(operationsDTO);
        dashboard.setComptes(comptesDTO);
        
        return dashboard;
    }
    
    private CompteBancaire getCompteRecemmentMouvemente(List<CompteBancaire> comptes) {
        return comptes.stream()
            .filter(c -> !c.getOperations().isEmpty())
            .max((c1, c2) -> {
                LocalDateTime date1 = c1.getOperations().stream()
                    .map(Operation::getDateOperation)
                    .max(LocalDateTime::compareTo)
                    .orElse(LocalDateTime.MIN);
                LocalDateTime date2 = c2.getOperations().stream()
                    .map(Operation::getDateOperation)
                    .max(LocalDateTime::compareTo)
                    .orElse(LocalDateTime.MIN);
                return date1.compareTo(date2);
            })
            .orElse(comptes.get(0));
    }
    
    private OperationDTO convertToOperationDTO(Operation operation) {
        return new OperationDTO(
            operation.getId(),
            operation.getIntitule(),
            operation.getType().name(),
            operation.getMontant(),
            operation.getDateOperation()
        );
    }
}

