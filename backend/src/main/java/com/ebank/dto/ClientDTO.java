package com.ebank.dto;

import lombok.Data;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

@Data
public class ClientDTO {
    @NotBlank(message = "Le nom est obligatoire")
    private String nom;
    
    @NotBlank(message = "Le prénom est obligatoire")
    private String prenom;
    
    @NotBlank(message = "Le numéro d'identité est obligatoire")
    private String numeroIdentite;
    
    @NotNull(message = "La date d'anniversaire est obligatoire")
    private LocalDate dateAnniversaire;
    
    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "L'email doit être valide")
    private String email;
    
    @NotBlank(message = "L'adresse postale est obligatoire")
    private String adressePostale;
}

