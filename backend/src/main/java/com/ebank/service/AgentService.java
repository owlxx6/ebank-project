package com.ebank.service;

import com.ebank.dto.AgentDashboardDTO;
import com.ebank.dto.ClientListDTO;
import com.ebank.dto.CompteListDTO;
import com.ebank.entity.Client;
import com.ebank.entity.CompteBancaire;
import com.ebank.repository.ClientRepository;
import com.ebank.repository.CompteBancaireRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AgentService {
    
    @Autowired
    private ClientRepository clientRepository;
    
    @Autowired
    private CompteBancaireRepository compteBancaireRepository;
    
    public AgentDashboardDTO getDashboard() {
        AgentDashboardDTO dashboard = new AgentDashboardDTO();
        
        List<Client> clients = clientRepository.findAll();
        List<CompteBancaire> comptes = compteBancaireRepository.findAll();
        
        dashboard.setNombreClients(clients.size());
        dashboard.setNombreComptes(comptes.size());
        dashboard.setNombreComptesOuverts(
            comptes.stream().filter(c -> c.getStatut() == CompteBancaire.StatutCompte.OUVERT).count()
        );
        dashboard.setNombreComptesBloques(
            comptes.stream().filter(c -> c.getStatut() == CompteBancaire.StatutCompte.BLOQUE).count()
        );
        dashboard.setNombreComptesClotures(
            comptes.stream().filter(c -> c.getStatut() == CompteBancaire.StatutCompte.CLOTURE).count()
        );
        
        BigDecimal totalSoldes = comptes.stream()
            .map(CompteBancaire::getSolde)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        dashboard.setTotalSoldes(totalSoldes);
        
        // Derniers 5 clients
        List<ClientListDTO> derniersClients = clients.stream()
            .sorted((c1, c2) -> c2.getId().compareTo(c1.getId()))
            .limit(5)
            .map(this::convertToClientListDTO)
            .collect(Collectors.toList());
        dashboard.setDerniersClients(derniersClients);
        
        // Derniers 5 comptes
        List<CompteListDTO> derniersComptes = comptes.stream()
            .sorted((c1, c2) -> c2.getId().compareTo(c1.getId()))
            .limit(5)
            .map(this::convertToCompteListDTO)
            .collect(Collectors.toList());
        dashboard.setDerniersComptes(derniersComptes);
        
        return dashboard;
    }
    
    public List<ClientListDTO> getAllClients() {
        return clientRepository.findAll().stream()
            .map(this::convertToClientListDTO)
            .collect(Collectors.toList());
    }
    
    public List<CompteListDTO> getAllComptes() {
        return compteBancaireRepository.findAll().stream()
            .map(this::convertToCompteListDTO)
            .collect(Collectors.toList());
    }
    
    private ClientListDTO convertToClientListDTO(Client client) {
        int nombreComptes = client.getComptes() != null ? client.getComptes().size() : 0;
        BigDecimal totalSoldes = client.getComptes() != null ? 
            client.getComptes().stream()
                .map(CompteBancaire::getSolde)
                .reduce(BigDecimal.ZERO, BigDecimal::add) : 
            BigDecimal.ZERO;
        
        String login = client.getUser() != null ? client.getUser().getLogin() : "";
        
        return new ClientListDTO(
            client.getId(),
            client.getNom(),
            client.getPrenom(),
            client.getNumeroIdentite(),
            client.getDateAnniversaire(),
            client.getEmail(),
            client.getAdressePostale(),
            login,
            nombreComptes,
            totalSoldes
        );
    }
    
    private CompteListDTO convertToCompteListDTO(CompteBancaire compte) {
        return new CompteListDTO(
            compte.getId(),
            compte.getRib(),
            compte.getSolde(),
            compte.getStatut().name(),
            compte.getClient().getId(),
            compte.getClient().getNom(),
            compte.getClient().getPrenom(),
            compte.getClient().getNumeroIdentite()
        );
    }
}

