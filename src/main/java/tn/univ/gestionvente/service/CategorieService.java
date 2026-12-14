package tn.univ.gestionvente.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.univ.gestionvente.model.Categorie;
import tn.univ.gestionvente.repository.CategorieRepository;
import tn.univ.gestionvente.repository.ProduitRepository;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class CategorieService {
    private final CategorieRepository categorieRepository;
    private final ProduitRepository produitRepository;

    public CategorieService(CategorieRepository categorieRepository, ProduitRepository produitRepository) {
        this.categorieRepository = categorieRepository;
        this.produitRepository = produitRepository;
    }

    public List<Categorie> lister(String nom) {
        if (nom == null) {
            return categorieRepository.findAll();
        }
        if (nom.isBlank()) {
            throw new IllegalArgumentException("Le filtre nom ne doit pas être vide.");
        }
        return categorieRepository.findByNomContainingIgnoreCase(nom.strip());
    }

    public Categorie consulter(Long id) {
        return categorieRepository.findById(id).orElseThrow(NoSuchElementException::new);
    }

    public Categorie ajouter(Categorie donnees) {
        Categorie categorie = new Categorie();
        renseigner(categorie, donnees);
        return categorieRepository.save(categorie);
    }

    @Transactional
    public Categorie modifier(Long id, Categorie donnees) {
        Categorie categorie = consulter(id);
        renseigner(categorie, donnees);
        return categorieRepository.save(categorie);
    }

    @Transactional
    public void supprimer(Long id) {
        Categorie categorie = consulter(id);
        if (produitRepository.existsByCategorieId(id)) {
            throw new IllegalStateException("Cette catégorie contient des produits.");
        }
        categorieRepository.delete(categorie);
    }

    private void renseigner(Categorie categorie, Categorie donnees) {
        String nom = donnees.getNom();
        if (nom == null || nom.isBlank() || nom.strip().length() > 100) {
            throw new IllegalArgumentException("Le nom doit contenir de 1 à 100 caractères.");
        }
        categorie.setNom(nom.strip());
    }
}
