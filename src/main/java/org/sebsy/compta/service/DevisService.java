package org.sebsy.compta.service;

import java.math.BigDecimal;
import org.sebsy.compta.service.DevisServices.Devis;


public interface DevisService {
    Devis calculer(BigDecimal prixHt, int quantite);
}
