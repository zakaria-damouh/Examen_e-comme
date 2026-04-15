package com.tp_springboot.dto;
import java.util.List;

public record CommandeCreateRequest(Long utilisateurId, List<CommandeLigneRequest> lignes) {
}
