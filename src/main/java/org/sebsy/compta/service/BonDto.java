package org.sebsy.compta.service;

import org.sebsy.compta.domain.Bon;
import org.sebsy.compta.domain.Ligne;
import org.sebsy.compta.domain.Statut;

import java.math.BigDecimal;
import java.util.List;

public record BonDto(Long id, int numero, String fournisseur, Statut statut, BigDecimal totalHt, List<LigneDto> lignes) {

    public record LigneDto(String ref, int quantite, BigDecimal montant) {
        static LigneDto of(Ligne l) {
            return new LigneDto(l.getArticle().getRef(), l.getQuantite(), l.getMontant());
        }
    }

    static BonDto of(Bon b) {
        return new BonDto(b.getId(), b.getNumero(), b.getFournisseur().getNom(), b.getStatut(), b.getMontant(),
                b.getLignes().stream().map(LigneDto::of).toList());
    }
}
