package org.sebsy.compta.service;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record NouveauBon(
        @NotNull Long fournisseurId,
        @NotEmpty List<@Valid NouvelleLigne> lignes) {

    public record NouvelleLigne(@NotNull Long articleId, @Positive int quantite) {
    }
}
