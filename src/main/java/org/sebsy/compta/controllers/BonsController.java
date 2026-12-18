package org.sebsy.compta.controllers;
import jakarta.validation.Valid;
import org.sebsy.compta.service.BonService;
import org.sebsy.compta.service.BonDto;
import org.sebsy.compta.service.Introuvable;
import org.sebsy.compta.service.NouveauBon;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.Map;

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


    @PostMapping("/bons")
    ResponseEntity<BonDto> creer(@Valid @RequestBody NouveauBon nb) {
        BonDto cree = bonService.creerbon(nb);
        URI location = UriComponentsBuilder.fromPath("/api/bons/{numero}").build(cree.numero());
        return ResponseEntity.created(location).body(cree);
    }


    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail validation(MethodArgumentNotValidException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Requête invalide");
        Map<String, String> champs = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(e -> champs.putIfAbsent(e.getField(), e.getDefaultMessage()));
        pd.setProperty("champs", champs);
        return pd;
    }

    @ExceptionHandler(Introuvable.class)
    ProblemDetail introuvable(Introuvable e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(ResponseStatusException.class)
    ProblemDetail statut(ResponseStatusException e) {
        return ProblemDetail.forStatusAndDetail(e.getStatusCode(), e.getReason());
    }

}
