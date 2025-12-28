package com.ebank.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AgentDashboardDTO {
    private long nombreClients;
    private long nombreComptes;
    private long nombreComptesOuverts;
    private long nombreComptesBloques;
    private long nombreComptesClotures;
    private java.math.BigDecimal totalSoldes;
    private java.util.List<ClientListDTO> derniersClients;
    private java.util.List<CompteListDTO> derniersComptes;
}


