# compta-api — notes de TP

Une section par TP, dans l'ordre : `## TP 01`, `## TP 02`… puis `## Projet`.

Une prédiction s'écrit **avant** d'exécuter, et ne se corrige pas après : on écrit l'écart en dessous.
Une sortie se copie telle que le terminal l'affiche.


#TP : 

2 - Copie de la ligne Stated... : `2026-11-24T14:51:12.334+01:00  INFO 25994 --- [compta-api] [           main] org.sebsy.compta.ComptaApiApplication    : Started ComptaApiApplication in 1.305 seconds (process running for 1.428)
` Voici le résultat après avaoir lancé l'application.

3 - Intérrogation de l'état de santé de l'application : `{"groups":["liveness","readiness"],"status":"UP"}%` : Le `UP` signifie que l'application est opérationnel 

4 - La base est stoppée et quand je test `curl -i localhost:8081/actuator/health` j'ai : 
`
HTTP/1.1 503
Content-Type: application/vnd.spring-boot.actuator.v3+json
Transfer-Encoding: chunked
Date: Tue, 24 Nov 2026 13:59:35 GMT
Connection: close

```json
{"groups":["liveness","readiness"],"status":"DOWN"}
```

Et le status code 503 : Service indisponible

on vois bien le statut `DOWN` et Connection closed, ce qui veut dire que le /health permet de vérifier aussi l'état de la base ded$ donnée.

Et éffectivement après avoir rallumé la BDD le /health renvoie bien un status `UP`

5 - Le méssage renvoyé quabnd la BDD est éteinte et que la l'application est relancé : 

Connection imposible a la base de donnée.

```shell
HHH000247: ErrorCode: 0, SQLState: 08000
2026-11-24T15:05:11.696+01:00  WARN 26852 --- [compta-api] [           main] org.hibernate.orm.jdbc.error             : Socket fail to connect to localhost. Connection refused (connect failed)
2026-11-24T15:05:11.698+01:00  WARN 26852 --- [compta-api] [           main] org.hibernate.orm.jdbc                   : HHH100046: Could not obtain connection to query JDBC database metadata
```

6 - Commit

7 - Le lancement de l'application n'a pas marché car le schéma de la base de donée n'est pas correct, du au changement de dte_cmd a date_commande. 
Je vois aussi dans le terminal que ça me proposait de le générer.

C'est une bonne nouvelle en ce sens ou ça nous averti que le schéma de BDD n'est pas correcte, donc une possibilité de changement.
Par contre si c'étais un `upadate` a la place du validate ca aurais potentielement causé des dégats 😅

8 - Celui qui gagne est le fichier car c'est lui qui a été défini lors de la compilation.


---

#TP Devis injection routes

1 - Les test qui ont échoués : 

``` shell
[ERROR] Failed to execute goal org.apache.maven.plugins:maven-compiler-plugin:3.15.0:compile (default-compile) on project compta-api: Compilation failure: Compilation failure: 
[ERROR] /Users/hounkpe-sagbo/Downloads/tp-01-demarrer-compta-api/compta-api/src/main/java/org/sebsy/compta/controllers/DevisControllerTest.java:[3,29] package org.junit.jupiter.api does not exist
[ERROR] /Users/hounkpe-sagbo/Downloads/tp-01-demarrer-compta-api/compta-api/src/main/java/org/sebsy/compta/controllers/DevisControllerTest.java:[5,45] package org.springframework.boot.test.context does not exist
[ERROR] /Users/hounkpe-sagbo/Downloads/tp-01-demarrer-compta-api/compta-api/src/main/java/org/sebsy/compta/controllers/DevisControllerTest.java:[6,58] package org.springframework.boot.webmvc.test.autoconfigure does not exist
[ERROR] /Users/hounkpe-sagbo/Downloads/tp-01-demarrer-compta-api/compta-api/src/main/java/org/sebsy/compta/controllers/DevisControllerTest.java:[8,52] package org.springframework.test.web.servlet.assertj does not exist
[ERROR] /Users/hounkpe-sagbo/Downloads/tp-01-demarrer-compta-api/compta-api/src/main/java/org/sebsy/compta/controllers/DevisControllerTest.java:[10,35] package org.assertj.core.api does not exist
[ERROR] /Users/hounkpe-sagbo/Downloads/tp-01-demarrer-compta-api/compta-api/src/main/java/org/sebsy/compta/controllers/DevisControllerTest.java:[10,1] static import only from classes and interfaces
```

Les tests ont échouées parce que le controlleur n'étais pas dans le bon package et j'ai aussi relevé un probleme de dépendance

## Test de la premiere requeette : `curl "localhost:8081/api/devis?prixHt=2.25&quantite=10"`. La requette est erronée car le champ 'BigDecimal' n'est pas remplis

😹 Croorection la requette étais bonne c'est juste moi qui avais mis PrixHt au lieu de prixHt et voici le rendu : {"quantite":10,"ht":11.25,"ttc":12.94}

## Test de la deuxieme requette : `curl "localhost:8081/api/devis/3?prixHt=74.99"`. Le résultat {"quantite":3,"ht":224.97,"ttc":258.72}

## Test de la 3 eme requette : `curl "localhost:8081/api/devis?quantite=3"` . 


6 - `Reprendre cette requette :` Resulat : {"quantite":10,"ht":11.25,"ttc":13.50}

# TP 03 - Des repositories sur compta

5 - Prédiction : 

Resultats de show-sql : 

```shell
Hibernate: select a1_0.id,a1_0.actif,a1_0.designation,a1_0.id_fou,a1_0.prix,a1_0.ref from article a1_0 order by a1_0.ref
Hibernate: select f1_0.id,f1_0.rue,f1_0.code_postal,f1_0.ville,f1_0.nom from fournisseur f1_0 where f1_0.id=?
Hibernate: select f1_0.id,f1_0.rue,f1_0.code_postal,f1_0.ville,f1_0.nom from fournisseur f1_0 where f1_0.id=?
Hibernate: select f1_0.id,f1_0.rue,f1_0.code_postal,f1_0.ville,f1_0.nom from fournisseur f1_0 where f1_0.id=?
```
# TP 04 

 - J'ai fais le controlleur pour article
 - Les services et repos
 - J'ai rajouté ArticleControllerTest du stater qui a été donné.
   - J'ai rajouté @ParametreObjet au niveau du Pageable qui est une annotation de springDoc£. SpringDoc est la
   bibliothèque qui génère swagger. ParametreObjet sert a dire a sping de na pas traiter cet objet comme un seul objet. Car j'avais une erreur 500.
   - Et la ça marche
   - ![img.png](img.png)

 ## Approfondissement
 - Qaund je post deux fois le meme arcticle, j'ai bien cette erreur : 
 - `"trace": "org.springframework.dao.DataIntegrityViolationException: could not execute statement [(conn=182) Duplicate entry 'E01' for key 'uq_article_ref'] [insert into article (actif,designation,id_fou,prix,ref) values (?,?,?,?,?)]; SQL [insert into article (actif,designation,id_fou,prix,ref) values (?,?,?,?,?)]; constraint [uq_article_ref]\n\tat org.springframework.orm.jpa.hibernate.HibernateExceptionTranslator.`
 - J'ai rajouté le levé d'exepetion dans le service. Et j'ai bien : 
 - 
 - `"status": 409,
  "error": "Conflict",
  "trace": "org.springframework.web.server.ResponseStatusException: 409 CONFLICT \"Cet Aarticle existe déja\"\n\tat org.sebsy.compta.service.CatalogueService.creer(CatalogueService.java:51)\n\tat java.base/jdk.internal.reflect.DirectMethodHandleAccessor.`
 - Je crée la branch `data-rest`

 - J'ai rajouter le api.http : et voici les prédictions de chaque requettes :
 - ### Première requette : Obtenu : 200
 - ### Deuxième requette : Obtenu : 404
 - ### Troisième requette : Obtenu : 200
 - ### Quatrieme requette : Obtenu : 200
 - ### Cinquième requette : 201, Location: /api/articles/{id}
 - ### Sixième requette : Obtenu : 400


# TP final bon de commande
 - Le mvn test passe

 ## Jalon 1 : lire un bon
 - J'ai fait `BonDto` (numero, fournisseur, statut, totalHt, lignes) pour ne jamais sortir l'entité `Bon`
 - `BonService.findByNumero` et la route `GET /api/bons/{numero}`, 404 si le bon n'existe pas

 ## Jalon 2 : créer un bon
 - `NouveauBon` pour ce que le client envoie (fournisseurId + lignes), avec les contraintes de validation
 - `BonService.creerbon` : le numéro est donné par l'API (`maxNumero() + 1`), les lignes sont enregistrées avec le bon grâce au cascade
 - `POST /api/bons` rend 201 et un `Location: /api/bons/{numero}`

 ## Jalon 3 :
 - J'ai fait un `@RestControllerAdvice` (`GestionErreurs`) qui renvoie des `ProblemDetail` :
   - 400 de la validation avec le champ `champs`
   - `Introuvable` en 404, `Conflit` en 409
 - J'ai retiré les `@ResponseStatus` des exceptions
 - Un article sur deux lignes : c'est `Bon.ajouterLigne` qui le refuse avec une `IllegalStateException`, je la traduis en 409

 ## Jalon 4 : 
 - La route `GET /api/fournisseurs/{id}/bons`
 - J'ai mis `serialization-mode: via_dto` dans le yaml mais ça ne marchait pas car Spring Data REST crée son propre `pageableResolver`, donc `DataWebAutoConfiguration` se désactive
   - J'ai fait `PaginationConfig` qui lit la propriété du yaml et crée le bean `SpringDataWebSettings`
 - Un tri inconnu (`?sort=inconnu`) donnait une 500. L'exception dans le journal : `org.springframework.data.core.PropertyReferenceException`, je la traduis en 400

