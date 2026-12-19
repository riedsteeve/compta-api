package org.sebsy.compta.controllers;
import jakarta.validation.Valid;
import org.sebsy.compta.service.BonService;
import org.sebsy.compta.service.BonDto;
import org.sebsy.compta.service.NouveauBon;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.net.URI;

@RestController
@RequestMapping("/api")
public class BonsController {
    private final BonService bonService;

    public BonsController(BonService bonService) {
        this.bonService = bonService;
    }

    @GetMapping("/bons/{numero}")
    BonDto bonParNumero(@PathVariable int numero) {
        return bonService.findByNumero(numero);
    }

    @GetMapping("/fournisseurs/{id}/bons")
    Page<BonDto> page(@PathVariable Long id, @ParameterObject Pageable pageable){
        return bonService.parFournisseur(id, pageable);
    }

    @PostMapping("/bons")
    ResponseEntity<BonDto> creer(@Valid @RequestBody NouveauBon nb) {
        BonDto cree = bonService.creerbon(nb);
        URI location = UriComponentsBuilder.fromPath("/api/bons/{numero}").build(cree.numero());
        return ResponseEntity.created(location).body(cree);
    }
}
