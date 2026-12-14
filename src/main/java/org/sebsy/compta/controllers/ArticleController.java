package org.sebsy.compta.controllers;

import jakarta.validation.Valid;
import org.sebsy.compta.service.ArticleDto;
import org.sebsy.compta.service.CatalogueService;
import org.sebsy.compta.service.NouvelArticle;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;
import org.springdoc.core.annotations.ParameterObject;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api")
public class ArticleController {
    private final CatalogueService catalogue;

    public ArticleController(CatalogueService catalogue) {
        this.catalogue = catalogue;
    }

    @GetMapping("/fournisseurs/{id}/articles")
    List<ArticleDto> parFournisseur(@PathVariable Long id) {
        return catalogue.parFournisseur(id);
    }

    @GetMapping("/articles/{id}")
    ArticleDto trouver(@PathVariable Long id) {
        return catalogue.trouver(id);
    }

    @GetMapping("/articles")
    Page<ArticleDto> page(@ParameterObject Pageable pageable) {
        return catalogue.page(pageable);
    }

    @PostMapping("/articles")
    ResponseEntity<ArticleDto> creer(@Valid @RequestBody NouvelArticle n) {
        ArticleDto cree = catalogue.creer(n);
        URI location = UriComponentsBuilder.fromPath("/api/articles/{id}").build(cree.id());
        return ResponseEntity.created(location).body(cree);
    }
}
