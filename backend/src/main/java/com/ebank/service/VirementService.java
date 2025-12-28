package com.ebank.service;

import com.ebank.dto.VirementDTO;
import com.ebank.entity.CompteBancaire;
import com.ebank.entity.Operation;
import com.ebank.repository.CompteBancaireRepository;
import com.ebank.repository.OperationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class VirementService {
    
    @Autowired
    private CompteBancaireRepository compteBancaireRepository;
    
    @Autowired
    private OperationRepository operationRepository;
    
    @Transactional
    public void effectuerVirement(VirementDTO virementDTO) {
        // Récupérer le compte source
        CompteBancaire compteSource = compteBancaireRepository.findByRib(virementDTO.getRibSource())
            .orElseThrow(() -> new RuntimeException("Compte source introuvable"));
        
        // Récupérer le compte destinataire
        CompteBancaire compteDestinataire = compteBancaireRepository.findByRib(virementDTO.getRibDestinataire())
            .orElseThrow(() -> new RuntimeException("Compte destinataire introuvable"));
        
        // RG_11 : Le compte bancaire ne doit pas être bloqué ou clôturé
        if (compteSource.getStatut() != CompteBancaire.StatutCompte.OUVERT) {
            throw new RuntimeException("Le compte source est bloqué ou clôturé");
        }
        
        if (compteDestinataire.getStatut() != CompteBancaire.StatutCompte.OUVERT) {
            throw new RuntimeException("Le compte destinataire est bloqué ou clôturé");
        }
        
        // RG_12 : Le solde de compte doit être supérieur au montant du virement
        if (compteSource.getSolde().compareTo(virementDTO.getMontant()) < 0) {
            throw new RuntimeException("Solde insuffisant");
        }
        
        // RG_13 : Le compte du client sera débité du montant du virement
        compteSource.setSolde(compteSource.getSolde().subtract(virementDTO.getMontant()));
        
        // RG_14 : Le compte du client destinataire sera crédité du montant du virement
        compteDestinataire.setSolde(compteDestinataire.getSolde().add(virementDTO.getMontant()));
        
        // RG_15 : L'application doit tracer les deux opérations avec leurs dates précises
        LocalDateTime now = LocalDateTime.now();
        
        // Opération de débit sur le compte source
        Operation operationDebit = new Operation();
        operationDebit.setIntitule("Virement vers " + compteDestinataire.getRib() + 
                                   (virementDTO.getMotif() != null && !virementDTO.getMotif().isEmpty() ? " - " + virementDTO.getMotif() : ""));
        operationDebit.setType(Operation.TypeOperation.DEBIT);
        operationDebit.setMontant(virementDTO.getMontant());
        operationDebit.setDateOperation(now);
        operationDebit.setCompte(compteSource);
        
        // Opération de crédit sur le compte destinataire
        Operation operationCredit = new Operation();
        operationCredit.setIntitule("Virement en votre faveur de " + compteSource.getRib() + 
                                    (virementDTO.getMotif() != null && !virementDTO.getMotif().isEmpty() ? " - " + virementDTO.getMotif() : ""));
        operationCredit.setType(Operation.TypeOperation.CREDIT);
        operationCredit.setMontant(virementDTO.getMontant());
        operationCredit.setDateOperation(now);
        operationCredit.setCompte(compteDestinataire);
        
        // Sauvegarder les opérations explicitement
        operationRepository.save(operationDebit);
        operationRepository.save(operationCredit);
        
        // Sauvegarder les comptes avec les soldes mis à jour
        compteBancaireRepository.save(compteSource);
        compteBancaireRepository.save(compteDestinataire);
        
        // Forcer le flush pour s'assurer que les changements sont persistés
        compteBancaireRepository.flush();
    }
}

