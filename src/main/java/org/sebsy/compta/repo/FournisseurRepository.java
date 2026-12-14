package org.sebsy.compta.repo;

import org.sebsy.compta.domain.Fournisseur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import java.util.List;

@RepositoryRestResource(path = "fournisseurs")
public interface FournisseurRepository extends JpaRepository <Fournisseur,Long>{
    List<Fournisseur> findAllById(Long id);
}
