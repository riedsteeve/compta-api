package org.sebsy.compta.repo;

import org.jspecify.annotations.NonNull;
import org.sebsy.compta.domain.Fournisseur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import java.util.List;
import java.util.Optional;

@RepositoryRestResource(path = "fournisseurs")
public interface FournisseurRepository extends JpaRepository <Fournisseur,Long>{
    List<Fournisseur> findAllById(Long id);
}

