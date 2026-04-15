package com.tp_springboot.web;

import com.tp_springboot.dto.ProduitRequest;
import com.tp_springboot.dto.ProduitResponse;
import com.tp_springboot.service.ProduitService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/produits")
@RequiredArgsConstructor
public class ProduitController {

    private final ProduitService produitService;

    @GetMapping
    public List<ProduitResponse> list() {
        return produitService.findAll();
    }

    @GetMapping("/{id}")
    public ProduitResponse get(@PathVariable Long id) {
        return produitService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProduitResponse create(@RequestBody ProduitRequest request) {
        return produitService.create(request);
    }

    @PutMapping("/{id}")
    public ProduitResponse update(@PathVariable Long id, @RequestBody ProduitRequest request) {
        return produitService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        produitService.delete(id);
    }
}
