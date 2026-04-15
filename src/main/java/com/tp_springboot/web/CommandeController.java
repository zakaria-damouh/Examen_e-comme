package com.tp_springboot.web;

import com.tp_springboot.dto.CommandeCreateRequest;
import com.tp_springboot.dto.CommandeResponse;
import com.tp_springboot.service.CommandeService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/commandes")
@RequiredArgsConstructor
public class CommandeController {

    private final CommandeService commandeService;

    @GetMapping
    public List<CommandeResponse> list(@RequestParam(required = false) Long utilisateurId) {
        if (utilisateurId != null) {
            return commandeService.findByUtilisateur(utilisateurId);
        }
        return commandeService.findAll();
    }

    @GetMapping("/{id}")
    public CommandeResponse get(@PathVariable Long id) {
        return commandeService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CommandeResponse create(@RequestBody CommandeCreateRequest request) {
        return commandeService.create(request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        commandeService.delete(id);
    }
}
