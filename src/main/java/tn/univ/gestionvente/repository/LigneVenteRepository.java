package tn.univ.gestionvente.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.univ.gestionvente.model.LigneVente;

import java.util.List;

public interface LigneVenteRepository extends JpaRepository<LigneVente, Long> {
    List<LigneVente> findByVenteId(Long venteId);

    boolean existsByVenteId(Long venteId);

    boolean existsByProduitId(Long produitId);
}
