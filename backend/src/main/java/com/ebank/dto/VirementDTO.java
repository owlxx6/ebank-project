package com.ebank.dto;

import lombok.Data;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Data
public class VirementDTO {
    @NotBlank(message = "Le RIB source est obligatoire")
    private String ribSource;
    
    @NotBlank(message = "Le RIB destinataire est obligatoire")
    private String ribDestinataire;
    
    @NotNull(message = "Le montant est obligatoire")
    @DecimalMin(value = "0.01", message = "Le montant doit être supérieur à 0")
    private BigDecimal montant;
    
    private String motif;
}

