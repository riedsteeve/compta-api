package org.sebsy.compta.controllers;
import jakarta.validation.Valid;
import org.sebsy.compta.service.ArticleDto;
import org.sebsy.compta.service.BonService;
import org.sebsy.compta.service.BonDto;
import org.sebsy.compta.service.NouvelArticle;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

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

    /*
    @PostMapping("/articles")
    ResponseEntity<ArticleDto> creer(@Valid @RequestBody NouvelArticle n) {
        BonDto cree = bonService.
        URI location = UriComponentsBuilder.fromPath("/api/articles/{id}").build(cree.id());
        return ResponseEntity.created(location).body(cree);
    }
     */


}
