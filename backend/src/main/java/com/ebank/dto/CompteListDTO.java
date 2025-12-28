package com.ebank.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CompteListDTO {
    private Long id;
    private String rib;
    private BigDecimal solde;
    private String statut;
    private Long clientId;
    private String clientNom;
    private String clientPrenom;
    private String numeroIdentiteClient;
}


