package com.ebank.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardDTO {
    private String rib;
    private BigDecimal solde;
    private List<OperationDTO> operations;
    private List<CompteInfoDTO> comptes;
}

