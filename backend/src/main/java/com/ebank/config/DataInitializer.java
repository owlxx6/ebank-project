package com.ebank.config;

import com.ebank.entity.*;
import com.ebank.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private ClientRepository clientRepository;
    
    @Autowired
    private CompteBancaireRepository compteBancaireRepository;
    
    @Autowired
    private OperationRepository operationRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Override
    @Transactional
    public void run(String... args) throws Exception {
        // Créer un utilisateur agent_guichet par défaut s'il n'existe pas
        if (!userRepository.existsByLogin("agent")) {
            User agent = new User();
            agent.setLogin("agent");
            agent.setPassword(passwordEncoder.encode("agent123"));
            agent.setRole(User.Role.AGENT_GUICHET);
            userRepository.save(agent);
            System.out.println("✅ Utilisateur agent créé - Login: agent, Password: agent123");
        }
        
        // Créer des données de test seulement si elles n'existent pas
        if (clientRepository.count() == 0) {
            System.out.println("📦 Création des données de test...");
            createTestData();
            System.out.println("✅ Données de test créées avec succès !");
        } else {
            System.out.println("ℹ️  Des données existent déjà. Les données de test ne seront pas créées.");
        }
    }
    
    private void createTestData() {
        // Client 1 : Ahmed Benali
        User user1 = createUser("ahmed.benali", "client123", User.Role.CLIENT);
        Client client1 = createClient("Benali", "Ahmed", "AB123456", 
            LocalDate.of(1985, 5, 15), "ahmed.benali@email.com", 
            "123 Rue Mohammed V, Casablanca", user1);
        
        CompteBancaire compte1 = createCompte("123456789012345678901234", client1, new BigDecimal("5000.00"));
        createOperations(compte1);
        
        // Client 2 : Fatima Alami
        User user2 = createUser("fatima.alami", "client123", User.Role.CLIENT);
        Client client2 = createClient("Alami", "Fatima", "FA789012", 
            LocalDate.of(1990, 8, 22), "fatima.alami@email.com", 
            "45 Avenue Hassan II, Rabat", user2);
        
        CompteBancaire compte2 = createCompte("987654321098765432109876", client2, new BigDecimal("12000.50"));
        createOperations(compte2);
        
        // Client 3 : Youssef Idrissi (avec 2 comptes)
        User user3 = createUser("youssef.idrissi", "client123", User.Role.CLIENT);
        Client client3 = createClient("Idrissi", "Youssef", "YI345678", 
            LocalDate.of(1988, 3, 10), "youssef.idrissi@email.com", 
            "78 Boulevard Zerktouni, Marrakech", user3);
        
        CompteBancaire compte3a = createCompte("111122223333444455556666", client3, new BigDecimal("7500.00"));
        CompteBancaire compte3b = createCompte("222233334444555566667777", client3, new BigDecimal("3000.00"));
        createOperations(compte3a);
        createOperations(compte3b);
        
        // Effectuer un virement de test entre compte1 et compte2
        effectuerVirementTest(compte1, compte2, new BigDecimal("500.00"));
        
        System.out.println("\n📋 Données de test créées :");
        System.out.println("   👤 Client 1: ahmed.benali / client123");
        System.out.println("   👤 Client 2: fatima.alami / client123");
        System.out.println("   👤 Client 3: youssef.idrissi / client123 (2 comptes)");
        System.out.println("   💰 Comptes avec soldes et opérations");
    }
    
    private User createUser(String login, String password, User.Role role) {
        User user = new User();
        user.setLogin(login);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(role);
        return userRepository.save(user);
    }
    
    private Client createClient(String nom, String prenom, String numeroIdentite, 
                                LocalDate dateAnniversaire, String email, String adressePostale, User user) {
        Client client = new Client();
        client.setNom(nom);
        client.setPrenom(prenom);
        client.setNumeroIdentite(numeroIdentite);
        client.setDateAnniversaire(dateAnniversaire);
        client.setEmail(email);
        client.setAdressePostale(adressePostale);
        client.setUser(user);
        return clientRepository.save(client);
    }
    
    private CompteBancaire createCompte(String rib, Client client, BigDecimal soldeInitial) {
        CompteBancaire compte = new CompteBancaire();
        compte.setRib(rib);
        compte.setSolde(soldeInitial);
        compte.setStatut(CompteBancaire.StatutCompte.OUVERT);
        compte.setClient(client);
        compte = compteBancaireRepository.save(compte);
        
        // Créer une opération de crédit initial
        Operation operationInitiale = new Operation();
        operationInitiale.setIntitule("Ouverture de compte");
        operationInitiale.setType(Operation.TypeOperation.CREDIT);
        operationInitiale.setMontant(soldeInitial);
        operationInitiale.setDateOperation(LocalDateTime.now().minusDays(30));
        operationInitiale.setCompte(compte);
        operationRepository.save(operationInitiale);
        
        return compte;
    }
    
    private void createOperations(CompteBancaire compte) {
        LocalDateTime now = LocalDateTime.now();
        List<Operation> operations = new ArrayList<>();
        
        // Opération 1 : Virement reçu
        Operation op1 = new Operation();
        op1.setIntitule("Virement en votre faveur de " + compte.getRib().substring(0, 8) + "...");
        op1.setType(Operation.TypeOperation.CREDIT);
        op1.setMontant(new BigDecimal("1000.00"));
        op1.setDateOperation(now.minusDays(5));
        op1.setCompte(compte);
        operations.add(op1);
        
        // Opération 2 : Retrait
        Operation op2 = new Operation();
        op2.setIntitule("Retrait DAB");
        op2.setType(Operation.TypeOperation.DEBIT);
        op2.setMontant(new BigDecimal("200.00"));
        op2.setDateOperation(now.minusDays(3));
        op2.setCompte(compte);
        operations.add(op2);
        
        // Opération 3 : Virement envoyé
        Operation op3 = new Operation();
        op3.setIntitule("Virement vers 999988887777666655554444 - Paiement facture");
        op3.setType(Operation.TypeOperation.DEBIT);
        op3.setMontant(new BigDecimal("350.50"));
        op3.setDateOperation(now.minusDays(1));
        op3.setCompte(compte);
        operations.add(op3);
        
        // Opération 4 : Salaire
        Operation op4 = new Operation();
        op4.setIntitule("Virement en votre faveur - Salaire");
        op4.setType(Operation.TypeOperation.CREDIT);
        op4.setMontant(new BigDecimal("5000.00"));
        op4.setDateOperation(now.minusDays(10));
        op4.setCompte(compte);
        operations.add(op4);
        
        // Opération 5 : Paiement carte
        Operation op5 = new Operation();
        op5.setIntitule("Paiement carte - Supermarché");
        op5.setType(Operation.TypeOperation.DEBIT);
        op5.setMontant(new BigDecimal("125.75"));
        op5.setDateOperation(now.minusHours(2));
        op5.setCompte(compte);
        operations.add(op5);
        
        // Sauvegarder toutes les opérations
        for (Operation op : operations) {
            operationRepository.save(op);
        }
        
        // Mettre à jour le solde du compte
        BigDecimal nouveauSolde = compte.getSolde();
        for (Operation op : operations) {
            if (op.getType() == Operation.TypeOperation.CREDIT) {
                nouveauSolde = nouveauSolde.add(op.getMontant());
            } else {
                nouveauSolde = nouveauSolde.subtract(op.getMontant());
            }
        }
        compte.setSolde(nouveauSolde);
        compteBancaireRepository.save(compte);
    }
    
    private void effectuerVirementTest(CompteBancaire compteSource, CompteBancaire compteDest, BigDecimal montant) {
        LocalDateTime now = LocalDateTime.now();
        
        // Débit sur le compte source
        Operation opDebit = new Operation();
        opDebit.setIntitule("Virement vers " + compteDest.getRib() + " - Test");
        opDebit.setType(Operation.TypeOperation.DEBIT);
        opDebit.setMontant(montant);
        opDebit.setDateOperation(now.minusHours(1));
        opDebit.setCompte(compteSource);
        operationRepository.save(opDebit);
        
        // Crédit sur le compte destinataire
        Operation opCredit = new Operation();
        opCredit.setIntitule("Virement en votre faveur de " + compteSource.getRib() + " - Test");
        opCredit.setType(Operation.TypeOperation.CREDIT);
        opCredit.setMontant(montant);
        opCredit.setDateOperation(now.minusHours(1));
        opCredit.setCompte(compteDest);
        operationRepository.save(opCredit);
        
        // Mettre à jour les soldes
        compteSource.setSolde(compteSource.getSolde().subtract(montant));
        compteDest.setSolde(compteDest.getSolde().add(montant));
        compteBancaireRepository.save(compteSource);
        compteBancaireRepository.save(compteDest);
    }
}

