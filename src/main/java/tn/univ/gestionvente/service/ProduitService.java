package tn.univ.gestionvente.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.univ.gestionvente.model.Produit;
import tn.univ.gestionvente.repository.LigneVenteRepository;
import tn.univ.gestionvente.repository.ProduitRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class ProduitService {
    private static final BigDecimal PRIX_MAXIMUM = new BigDecimal("99999999.99");

    private final ProduitRepository produitRepository;
    private final LigneVenteRepository ligneVenteRepository;
    private final CategorieService categorieService;

    public ProduitService(ProduitRepository produitRepository, LigneVenteRepository ligneVenteRepository,
                          CategorieService categorieService) {
        this.produitRepository = produitRepository;
        this.ligneVenteRepository = ligneVenteRepository;
        this.categorieService = categorieService;
    }

    public List<Produit> lister(Long categorieId) {
        if (categorieId == null) {
            return produitRepository.findAll();
        }
        verifierCategorieId(categorieId);
        categorieService.consulter(categorieId);
        return produitRepository.findByCategorieId(categorieId);
    }

    public List<Produit> rechercher(String nom) {
        if (nom.isBlank()) {
            throw new IllegalArgumentException("Le nom recherché ne doit pas être vide.");
        }
        return produitRepository.findByNomContainingIgnoreCase(nom.strip());
    }

    public Produit consulter(Long id) {
        return produitRepository.findById(id).orElseThrow(NoSuchElementException::new);
    }

    public Produit ajouter(Produit donnees, Long categorieId) {
        Produit produit = new Produit();
        renseigner(produit, donnees, categorieId);
        return produitRepository.save(produit);
    }

    @Transactional
    public Produit modifier(Long id, Produit donnees, Long categorieId) {
        Produit produit = consulter(id);
        renseigner(produit, donnees, categorieId);
        return produitRepository.save(produit);
    }

    @Transactional
    public void supprimer(Long id) {
        Produit produit = consulter(id);
        if (ligneVenteRepository.existsByProduitId(id)) {
            throw new IllegalStateException("Ce produit figure sur une ligne de vente.");
        }
        produitRepository.delete(produit);
    }

    private void renseigner(Produit produit, Produit donnees, Long categorieId) {
        String nom = donnees.getNom();
        if (nom == null || nom.isBlank() || nom.strip().length() > 100) {
            throw new IllegalArgumentException("Le nom doit contenir de 1 à 100 caractères.");
        }
        BigDecimal prix = donnees.getPrix();
        if (prix == null || prix.signum() <= 0 || prix.compareTo(PRIX_MAXIMUM) > 0
                || prix.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("Le prix doit être compris entre 0,01 et 99 999 999,99.");
        }
        verifierCategorieId(categorieId);

        produit.setCategorie(categorieService.consulter(categorieId));
        produit.setNom(nom.strip());
        produit.setPrix(prix.setScale(2));
    }

    private void verifierCategorieId(Long categorieId) {
        if (categorieId <= 0) {
            throw new IllegalArgumentException("L'identifiant de catégorie doit être positif.");
        }
    }
}
