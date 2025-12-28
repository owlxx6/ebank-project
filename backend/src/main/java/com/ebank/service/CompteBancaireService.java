package com.ebank.service;

import com.ebank.dto.CompteBancaireDTO;
import com.ebank.entity.Client;
import com.ebank.entity.CompteBancaire;
import com.ebank.repository.ClientRepository;
import com.ebank.repository.CompteBancaireRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class CompteBancaireService {
    
    @Autowired
    private CompteBancaireRepository compteBancaireRepository;
    
    @Autowired
    private ClientRepository clientRepository;
    
    @Transactional
    public CompteBancaire createCompte(CompteBancaireDTO compteDTO) {
        // Vérifier que le numéro d'identité existe
        Client client = clientRepository.findByNumeroIdentite(compteDTO.getNumeroIdentiteClient())
            .orElseThrow(() -> new RuntimeException("Le numéro d'identité n'existe pas"));
        
        // Vérifier que le RIB n'existe pas déjà
        if (compteBancaireRepository.existsByRib(compteDTO.getRib())) {
            throw new RuntimeException("Le RIB existe déjà");
        }
        
        // Vérifier que le RIB est valide (24 chiffres)
        if (!compteDTO.getRib().matches("^[0-9]{24}$")) {
            throw new RuntimeException("Le RIB doit contenir exactement 24 chiffres");
        }
        
        // Créer le compte avec statut OUVERT
        CompteBancaire compte = new CompteBancaire();
        compte.setRib(compteDTO.getRib());
        compte.setSolde(BigDecimal.ZERO);
        compte.setStatut(CompteBancaire.StatutCompte.OUVERT);
        compte.setClient(client);
        
        return compteBancaireRepository.save(compte);
    }
}

