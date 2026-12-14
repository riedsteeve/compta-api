package org.sebsy.compta;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/** TP 04. MockMvc runs in the test's thread: @Transactional rolls the created article back. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ArticleControllerTest {

    @Autowired
    MockMvcTester mvc;

    @Test
    void lesArticlesDunFournisseurEnDto() {
        assertThat(mvc.get().uri("/api/fournisseurs/3/articles"))
                .hasStatus(HttpStatus.OK)
                .bodyJson()
                .hasPathSatisfying("$[0].fournisseur", f -> f.assertThat().isEqualTo("Dubois & Fils"))
                // A DTO, not the entity: no nested supplier, no list of its articles.
                .doesNotHavePath("$[0].fournisseur.articles");
    }

    @Test
    void unFournisseurInconnu() {
        assertThat(mvc.get().uri("/api/fournisseurs/99/articles")).hasStatus(HttpStatus.NOT_FOUND);
    }

    @Test
    void unArticle() {
        assertThat(mvc.get().uri("/api/articles/1"))
                .hasStatus(HttpStatus.OK)
                .bodyJson().isLenientlyEqualTo("""
                        {"id":1,"ref":"A01","designation":"Perceuse P1","prix":74.99,"fournisseur":"Française d'Imports"}""");
    }

    @Test
    void unArticleInconnu() {
        assertThat(mvc.get().uri("/api/articles/9999")).hasStatus(HttpStatus.NOT_FOUND);
    }

    @Test
    void unePage() throws Exception {
        var reponse = mvc.get().uri("/api/articles?page=0&size=3&sort=prix,desc").exchange();
        assertThat(reponse).hasStatus(HttpStatus.OK)
                .bodyJson().hasPathSatisfying("$.content.length()", n -> n.assertThat().isEqualTo(3));
        // The most expensive article of the starting data, or one added by hand that costs more.
        String json = reponse.getResponse().getContentAsString();
        BigDecimal premier = new BigDecimal(JsonPath.read(json, "$.content[0].prix").toString());
        BigDecimal second = new BigDecimal(JsonPath.read(json, "$.content[1].prix").toString());
        assertThat(premier).isGreaterThanOrEqualTo(new BigDecimal("185.25")).isGreaterThanOrEqualTo(second);
    }

    @Test
    void creerRend201EtUnLocationQuiSeRelit() {
        var cree = mvc.post().uri("/api/articles").contentType(MediaType.APPLICATION_JSON).content("""
                {"ref":"ZZ-TEST-01","designation":"Article de test","prix":1.50,"fournisseurId":3}""").exchange();
        assertThat(cree).hasStatus(HttpStatus.CREATED).bodyJson().extractingPath("$.ref").isEqualTo("ZZ-TEST-01");
        String location = cree.getResponse().getHeader("Location");
        assertThat(location).matches("/api/articles/\\d+");
        assertThat(mvc.get().uri(location)).hasStatus(HttpStatus.OK)
                .bodyJson().extractingPath("$.ref").isEqualTo("ZZ-TEST-01");
    }

    @Test
    void creerChezUnFournisseurInconnu() {
        assertThat(poster("""
                {"ref":"ZZ-TEST-02","designation":"Article de test","prix":1.50,"fournisseurId":99}"""))
                .hasStatus(HttpStatus.NOT_FOUND);
    }

    // One violation per request: each constraint of NouvelArticle is checked on its own.
    @Test
    void chaqueContrainteEstPosee() {
        assertThat(poster("""
                {"ref":"","designation":"Niveau","prix":1,"fournisseurId":3}""")).hasStatus(HttpStatus.BAD_REQUEST);
        assertThat(poster("""
                {"ref":"REFERENCE-TROP-LONGUE","designation":"Niveau","prix":1,"fournisseurId":3}""")).hasStatus(HttpStatus.BAD_REQUEST);
        assertThat(poster("""
                {"ref":"ZZ-TEST-03","designation":"","prix":1,"fournisseurId":3}""")).hasStatus(HttpStatus.BAD_REQUEST);
        assertThat(poster("""
                {"ref":"ZZ-TEST-03","designation":"Niveau","prix":-2,"fournisseurId":3}""")).hasStatus(HttpStatus.BAD_REQUEST);
        assertThat(poster("""
                {"ref":"ZZ-TEST-03","designation":"Niveau","fournisseurId":3}""")).hasStatus(HttpStatus.BAD_REQUEST);
        assertThat(poster("""
                {"ref":"ZZ-TEST-03","designation":"Niveau","prix":1}""")).hasStatus(HttpStatus.BAD_REQUEST);
    }

    private MockMvcTester.MockMvcRequestBuilder poster(String json) {
        return mvc.post().uri("/api/articles").contentType(MediaType.APPLICATION_JSON).content(json);
    }
}
