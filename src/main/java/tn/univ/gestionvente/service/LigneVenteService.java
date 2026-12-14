package tn.univ.gestionvente.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.univ.gestionvente.model.LigneVente;
import tn.univ.gestionvente.model.Produit;
import tn.univ.gestionvente.model.Vente;
import tn.univ.gestionvente.repository.LigneVenteRepository;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class LigneVenteService {
    private final LigneVenteRepository ligneVenteRepository;
    private final VenteService venteService;
    private final ProduitService produitService;

    public LigneVenteService(LigneVenteRepository ligneVenteRepository, VenteService venteService,
                             ProduitService produitService) {
        this.ligneVenteRepository = ligneVenteRepository;
        this.venteService = venteService;
        this.produitService = produitService;
    }

    public List<LigneVente> lister(Long venteId) {
        if (venteId == null) {
            return ligneVenteRepository.findAll();
        }
        if (venteId <= 0) {
            throw new IllegalArgumentException("L'identifiant de vente doit être positif.");
        }
        return venteService.listerLignes(venteId);
    }

    public LigneVente consulter(Long id) {
        return ligneVenteRepository.findById(id).orElseThrow(NoSuchElementException::new);
    }

    public LigneVente ajouter(Long venteId, Long produitId, int quantite) {
        LigneVente ligne = new LigneVente();
        renseigner(ligne, venteId, produitId, quantite);
        return ligneVenteRepository.save(ligne);
    }

    @Transactional
    public LigneVente modifier(Long id, Long venteId, Long produitId, int quantite) {
        LigneVente ligne = consulter(id);
        renseigner(ligne, venteId, produitId, quantite);
        return ligneVenteRepository.save(ligne);
    }

    @Transactional
    public void supprimer(Long id) {
        LigneVente ligne = consulter(id);
        ligneVenteRepository.delete(ligne);
    }

    private void renseigner(LigneVente ligne, Long venteId, Long produitId, int quantite) {
        if (venteId <= 0 || produitId <= 0) {
            throw new IllegalArgumentException("Les identifiants de vente et de produit doivent être positifs.");
        }
        if (quantite <= 0) {
            throw new IllegalArgumentException("La quantité doit être strictement positive.");
        }
        Vente vente = venteService.consulter(venteId);
        Produit produit = produitService.consulter(produitId);

        // Une modification de quantité conserve le prix enregistré pour ce produit.
        if (ligne.getProduit() == null || !ligne.getProduit().getId().equals(produitId)) {
            ligne.setPrixUnitaire(produit.getPrix());
        }
        ligne.setVente(vente);
        ligne.setProduit(produit);
        ligne.setQuantite(quantite);
    }
}
