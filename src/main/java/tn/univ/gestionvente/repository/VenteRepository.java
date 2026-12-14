package tn.univ.gestionvente.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.univ.gestionvente.model.Vente;

import java.util.List;

public interface VenteRepository extends JpaRepository<Vente, Long> {
    List<Vente> findByClientId(Long clientId);

    boolean existsByClientId(Long clientId);
}
