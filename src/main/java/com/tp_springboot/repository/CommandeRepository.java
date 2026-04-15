package com.tp_springboot.repository;

import com.tp_springboot.entity.Commande;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CommandeRepository extends JpaRepository<Commande, Long> {

    List<Commande> findByUtilisateurId(Long utilisateurId);

    @EntityGraph(attributePaths = {"utilisateur", "lignes", "lignes.produit"})
    @Query("SELECT c FROM Commande c WHERE c.id = :id")
    Optional<Commande> findWithGraphById(@Param("id") Long id);
}
