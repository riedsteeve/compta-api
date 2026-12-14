package org.sebsy.compta.repo;

import org.sebsy.compta.domain.Bon;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface BonRepository extends JpaRepository <Bon, Long>{
    //Get bon par numéro
    Optional<Bon> findByNumero(int numero);

    // Les bons d'un fournisseur
    Page<Bon> findByFournisseurId(Long fournisseurId, Pageable pageable);

    // Le plus grand numéro attribué, 0 s'il n'y a aucun bon
    @Query("select coalesce(max(b.numero), 0) from Bon b")
    int maxNumero();
}
