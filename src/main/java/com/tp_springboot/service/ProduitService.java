package com.tp_springboot.service;

import com.tp_springboot.dto.ProduitRequest;
import com.tp_springboot.dto.ProduitResponse;
import com.tp_springboot.entity.Produit;
import com.tp_springboot.repository.ProduitRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class ProduitService {

    private final ProduitRepository produitRepository;

    @Transactional(readOnly = true)
    public List<ProduitResponse> findAll() {
        return produitRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ProduitResponse findById(Long id) {
        return toResponse(
                produitRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND)));
    }

    @Transactional
    public ProduitResponse create(ProduitRequest request) {
        Produit p = new Produit();
        apply(p, request);
        return toResponse(produitRepository.save(p));
    }

    @Transactional
    public ProduitResponse update(Long id, ProduitRequest request) {
        Produit p = produitRepository
                .findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        apply(p, request);
        return toResponse(produitRepository.save(p));
    }

    @Transactional
    public void delete(Long id) {
        if (!produitRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        produitRepository.deleteById(id);
    }

    private void apply(Produit p, ProduitRequest r) {
        p.setNom(r.nom());
        p.setDescription(r.description());
        p.setPrix(r.prix());
        p.setStock(r.stock());
    }

    private ProduitResponse toResponse(Produit p) {
        return new ProduitResponse(p.getId(), p.getNom(), p.getDescription(), p.getPrix(), p.getStock());
    }
}
