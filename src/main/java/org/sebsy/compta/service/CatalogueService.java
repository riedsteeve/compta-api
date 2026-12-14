package org.sebsy.compta.service;

import org.sebsy.compta.domain.Article;
import org.sebsy.compta.domain.Fournisseur;
import org.sebsy.compta.repo.ArticleRepository;
import org.sebsy.compta.repo.FournisseurRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CatalogueService {
    private final ArticleRepository articles;
    private final FournisseurRepository fournisseurs;

    public CatalogueService(ArticleRepository articleRepository, FournisseurRepository fournisseurRepository) {
        this.articles = articleRepository;
        this.fournisseurs = fournisseurRepository;
    }

    public List <ArticleDto> parFournisseur(Long id){
        if (!fournisseurs.existsById(id)) throw new Introuvable("Fournisseur " + id + " introuvable");
        return articles.findByFournisseurIdOrderByPrix(id).stream().map(ArticleDto::of).toList();
    }

    public List <ArticleDto> tous(){
        return articles.findAllWithFournisseur().stream().map(ArticleDto::of).toList();
    }

    public ArticleDto trouver(Long id) {
        return articles.findById(id).map(ArticleDto::of)
                .orElseThrow(() -> new Introuvable("Article " + id + " introuvable"));
    }

    public Page<ArticleDto> page(Pageable pageable) {
        return articles.findAll(pageable).map(ArticleDto::of);
    }

    @Transactional
    public ArticleDto creer(NouvelArticle n) {
        Fournisseur f = fournisseurs.findById(n.fournisseurId())
                .orElseThrow(() -> new Introuvable("Fournisseur " + n.fournisseurId() + " introuvable"));
        //Je vérifie si l'article n'existe pas encore en base
        if (articles.existsByRef(n.ref())){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cet Aarticle existe déja");
        }
        Article a = new Article(n.ref(), n.designation(), n.prix());
        f.ajouterArticle(a);

        return ArticleDto.of(articles.save(a));
    }
}
