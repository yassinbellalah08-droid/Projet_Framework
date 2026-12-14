package tn.univ.gestionvente.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.univ.gestionvente.model.Produit;

import java.util.List;

public interface ProduitRepository extends JpaRepository<Produit, Long> {
    List<Produit> findByNomContainingIgnoreCase(String nom);

    List<Produit> findByCategorieId(Long categorieId);

    boolean existsByCategorieId(Long categorieId);
}
