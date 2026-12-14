package org.sebsy.compta.service;

import org.sebsy.compta.domain.Article;
import org.sebsy.compta.domain.Bon;
import org.sebsy.compta.domain.Fournisseur;
import org.sebsy.compta.repo.ArticleRepository;
import org.sebsy.compta.repo.BonRepository;
import org.sebsy.compta.repo.FournisseurRepository;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@Service
@Transactional(readOnly = true)
public class BonService {
    private final BonRepository bons;
    private final FournisseurRepository fournisseurs;
    private final ArticleRepository articles;

    public BonService(BonRepository bons, FournisseurRepository fournisseurs, ArticleRepository articles) {
        this.bons = bons;
        this.fournisseurs = fournisseurs;
        this.articles = articles;
    }

    public Page<BonDto> parFournisseur(Long fournisseurId, Pageable pageable) {
        if (!fournisseurs.existsById(fournisseurId)) {
            throw new Introuvable("Fournisseur " + fournisseurId + " introuvable");
        }
        return bons.findByFournisseurId(fournisseurId, pageable).map(BonDto::of);
    }

    public BonDto findByNumero(int numero) {
        return bons.findByNumero(numero).map(BonDto::of)
                .orElseThrow(() -> new Introuvable("Bon " + numero + " introuvable"));
    }

    @Transactional
    public BonDto creerbon(NouveauBon n) {
        Fournisseur fournisseur = fournisseurs.findById(n.fournisseurId())
                .orElseThrow(() -> new Introuvable("Fournisseur " + n.fournisseurId() + " introuvable"));

        // Le numéro est attribué par l'API, jamais envoyé par le client
        Bon bon = new Bon(bons.maxNumero() + 1, LocalDateTime.now(), fournisseur);

        for (NouveauBon.NouvelleLigne l : n.lignes()) {
            Article article = articles.findById(l.articleId())
                    .orElseThrow(() -> new Introuvable("Article " + l.articleId() + " introuvable"));
            if (!article.getFournisseur().equals(fournisseur)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "L'article " + article.getRef() + " n'est pas vendu par " + fournisseur.getNom());
            }
            try {
                bon.ajouterLigne(article, l.quantite());
            } catch (IllegalStateException e) {
                // Deux lignes du même article
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "L'article " + article.getRef() + " figure deux fois dans le bon");
            }
        }
        // cascade PERSIST : les lignes sont enregistrées avec le bon
        return BonDto.of(bons.save(bon));
    }
}
