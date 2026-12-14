package tn.univ.gestionvente.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.univ.gestionvente.model.Categorie;

import java.util.List;

public interface CategorieRepository extends JpaRepository<Categorie, Long> {
    List<Categorie> findByNomContainingIgnoreCase(String nom);
}
    