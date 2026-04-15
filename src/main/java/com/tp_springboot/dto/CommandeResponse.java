package com.tp_springboot.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record CommandeResponse(
        Long id,
        UtilisateurResponse utilisateur,
        Instant date,
        BigDecimal total,
        List<CommandeProduitResponse> lignes) {
}
