package com.ebank.service;

import com.ebank.dto.ClientDTO;
import com.ebank.entity.Client;
import com.ebank.entity.User;
import com.ebank.repository.ClientRepository;
import com.ebank.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import java.util.UUID;

@Service
public class ClientService {
    
    @Autowired
    private ClientRepository clientRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired(required = false)
    private JavaMailSender mailSender;
    
    @Transactional
    public Client createClient(ClientDTO clientDTO) {
        // Vérifier unicité numéro d'identité
        if (clientRepository.existsByNumeroIdentite(clientDTO.getNumeroIdentite())) {
            throw new RuntimeException("Le numéro d'identité existe déjà");
        }
        
        // Vérifier unicité email
        if (clientRepository.existsByEmail(clientDTO.getEmail())) {
            throw new RuntimeException("L'email existe déjà");
        }
        
        // Créer l'utilisateur
        String login = generateLogin(clientDTO.getPrenom(), clientDTO.getNom());
        String password = generatePassword();
        
        User user = new User();
        user.setLogin(login);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(User.Role.CLIENT);
        user = userRepository.save(user);
        
        // Créer le client
        Client client = new Client();
        client.setNom(clientDTO.getNom());
        client.setPrenom(clientDTO.getPrenom());
        client.setNumeroIdentite(clientDTO.getNumeroIdentite());
        client.setDateAnniversaire(clientDTO.getDateAnniversaire());
        client.setEmail(clientDTO.getEmail());
        client.setAdressePostale(clientDTO.getAdressePostale());
        client.setUser(user);
        
        client = clientRepository.save(client);
        
        // Envoyer l'email
        sendCredentialsEmail(client.getEmail(), login, password);
        
        return client;
    }
    
    private String generateLogin(String prenom, String nom) {
        return (prenom + "." + nom).toLowerCase().replaceAll("\\s+", "") + 
               (System.currentTimeMillis() % 10000);
    }
    
    private String generatePassword() {
        return UUID.randomUUID().toString().substring(0, 12);
    }
    
    private void sendCredentialsEmail(String email, String login, String password) {
        if (mailSender == null) {
            System.out.println("⚠️  Email non configuré : mailSender est null. L'email ne sera pas envoyé.");
            System.out.println("   Pour activer l'envoi d'emails, configurez spring.mail.* dans application.properties");
            return;
        }
        
        try {
            System.out.println("📧 Tentative d'envoi d'email à: " + email);
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(email);
            message.setSubject("Vos identifiants Rajae&TahaYassine.bank");
            message.setText("Bonjour,\n\nVotre compte a été créé avec succès sur Rajae&TahaYassine.bank.\n\n" +
                           "Login: " + login + "\n" +
                           "Mot de passe: " + password + "\n\n" +
                           "Veuillez changer votre mot de passe lors de votre première connexion.");
            mailSender.send(message);
            System.out.println("✅ Email envoyé avec succès à: " + email);
        } catch (Exception e) {
            // Log l'erreur mais ne bloque pas la création du client
            System.err.println("❌ Erreur lors de l'envoi de l'email à " + email + ": " + e.getMessage());
            e.printStackTrace();
        }
    }
}

