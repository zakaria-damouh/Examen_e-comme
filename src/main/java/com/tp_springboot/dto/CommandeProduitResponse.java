package com.tp_springboot.dto;

public record CommandeProduitResponse(Long id, ProduitResponse produit, Integer quantite) {
}
