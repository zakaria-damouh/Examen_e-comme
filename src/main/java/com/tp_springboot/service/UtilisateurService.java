package com.tp_springboot.service;

import com.tp_springboot.dto.UtilisateurRequest;
import com.tp_springboot.dto.UtilisateurResponse;
import com.tp_springboot.entity.Utilisateur;
import com.tp_springboot.repository.UtilisateurRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class UtilisateurService {

    private final UtilisateurRepository utilisateurRepository;

    @Transactional(readOnly = true)
    public List<UtilisateurResponse> findAll() {
        return utilisateurRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public UtilisateurResponse findById(Long id) {
        return toResponse(utilisateurRepository
                .findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND)));
    }

    @Transactional
    public UtilisateurResponse create(UtilisateurRequest request) {
        utilisateurRepository.findByEmail(request.email()).ifPresent(u -> {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        });
        Utilisateur u = new Utilisateur();
        apply(u, request);
        return toResponse(utilisateurRepository.save(u));
    }

    @Transactional
    public UtilisateurResponse update(Long id, UtilisateurRequest request) {
        Utilisateur u = utilisateurRepository
                .findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        utilisateurRepository
                .findByEmail(request.email())
                .filter(other -> !other.getId().equals(id))
                .ifPresent(x -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT);
                });
        apply(u, request);
        return toResponse(utilisateurRepository.save(u));
    }

    @Transactional
    public void delete(Long id) {
        if (!utilisateurRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        utilisateurRepository.deleteById(id);
    }

    private void apply(Utilisateur u, UtilisateurRequest r) {
        u.setNom(r.nom());
        u.setEmail(r.email());
        u.setAdresse(r.adresse());
    }

    private UtilisateurResponse toResponse(Utilisateur u) {
        return new UtilisateurResponse(u.getId(), u.getNom(), u.getEmail(), u.getAdresse());
    }
}
