package com.tp_springboot.service;

import com.tp_springboot.dto.CommandeCreateRequest;
import com.tp_springboot.dto.CommandeLigneRequest;
import com.tp_springboot.dto.CommandeProduitResponse;
import com.tp_springboot.dto.CommandeResponse;
import com.tp_springboot.dto.ProduitResponse;
import com.tp_springboot.dto.UtilisateurResponse;
import com.tp_springboot.entity.Commande;
import com.tp_springboot.entity.CommandeProduit;
import com.tp_springboot.entity.Produit;
import com.tp_springboot.entity.Utilisateur;
import com.tp_springboot.repository.CommandeRepository;
import com.tp_springboot.repository.ProduitRepository;
import com.tp_springboot.repository.UtilisateurRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class CommandeService {

    private final CommandeRepository commandeRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final ProduitRepository produitRepository;

    @Transactional(readOnly = true)
    public List<CommandeResponse> findAll() {
        return commandeRepository.findAll().stream().map(this::toResponseShallow).toList();
    }

    @Transactional(readOnly = true)
    public CommandeResponse findById(Long id) {
        Commande c = commandeRepository
                .findWithGraphById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return toResponseFull(c);
    }

    @Transactional(readOnly = true)
    public List<CommandeResponse> findByUtilisateur(Long utilisateurId) {
        if (!utilisateurRepository.existsById(utilisateurId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return commandeRepository.findByUtilisateurId(utilisateurId).stream()
                .map(this::toResponseShallow)
                .toList();
    }

    @Transactional
    public CommandeResponse create(CommandeCreateRequest request) {
        if (request.lignes() == null || request.lignes().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        Utilisateur utilisateur = utilisateurRepository
                .findById(request.utilisateurId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        BigDecimal total = BigDecimal.ZERO;
        List<CommandeProduit> lignes = new ArrayList<>();
        List<Produit> produitsToSave = new ArrayList<>();
        for (CommandeLigneRequest ligne : request.lignes()) {
            if (ligne.quantite() == null || ligne.quantite() <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
            }
            Produit produit = produitRepository
                    .findById(ligne.produitId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
            if (produit.getStock() < ligne.quantite()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
            }
            BigDecimal ligneTotal = produit.getPrix().multiply(BigDecimal.valueOf(ligne.quantite()));
            total = total.add(ligneTotal);
            produit.setStock(produit.getStock() - ligne.quantite());
            produitsToSave.add(produit);
            CommandeProduit cp = new CommandeProduit();
            cp.setProduit(produit);
            cp.setQuantite(ligne.quantite());
            lignes.add(cp);
        }
        Commande commande = new Commande();
        commande.setUtilisateur(utilisateur);
        commande.setDate(Instant.now());
        commande.setTotal(total);
        for (CommandeProduit cp : lignes) {
            cp.setCommande(commande);
            commande.getLignes().add(cp);
        }
        produitRepository.saveAll(produitsToSave);
        Commande saved = commandeRepository.save(commande);
        return findById(saved.getId());
    }

    @Transactional
    public void delete(Long id) {
        if (!commandeRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        commandeRepository.deleteById(id);
    }

    private CommandeResponse toResponseShallow(Commande c) {
        UtilisateurResponse ur = new UtilisateurResponse(
                c.getUtilisateur().getId(),
                c.getUtilisateur().getNom(),
                c.getUtilisateur().getEmail(),
                c.getUtilisateur().getAdresse());
        return new CommandeResponse(c.getId(), ur, c.getDate(), c.getTotal(), List.of());
    }

    private CommandeResponse toResponseFull(Commande c) {
        UtilisateurResponse ur = new UtilisateurResponse(
                c.getUtilisateur().getId(),
                c.getUtilisateur().getNom(),
                c.getUtilisateur().getEmail(),
                c.getUtilisateur().getAdresse());
        List<CommandeProduitResponse> lignes = c.getLignes().stream()
                .map(this::toLigneResponse)
                .toList();
        return new CommandeResponse(c.getId(), ur, c.getDate(), c.getTotal(), lignes);
    }

    private CommandeProduitResponse toLigneResponse(CommandeProduit cp) {
        Produit p = cp.getProduit();
        ProduitResponse pr = new ProduitResponse(p.getId(), p.getNom(), p.getDescription(), p.getPrix(), p.getStock());
        return new CommandeProduitResponse(cp.getId(), pr, cp.getQuantite());
    }
}
