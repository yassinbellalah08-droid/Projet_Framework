package tn.univ.gestionvente.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.univ.gestionvente.model.LigneVente;
import tn.univ.gestionvente.model.Vente;
import tn.univ.gestionvente.repository.LigneVenteRepository;
import tn.univ.gestionvente.repository.VenteRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class VenteService {
    private final VenteRepository venteRepository;
    private final LigneVenteRepository ligneVenteRepository;
    private final ClientService clientService;

    public VenteService(VenteRepository venteRepository, LigneVenteRepository ligneVenteRepository,
                        ClientService clientService) {
        this.venteRepository = venteRepository;
        this.ligneVenteRepository = ligneVenteRepository;
        this.clientService = clientService;
    }

    public List<Vente> lister(Long clientId) {
        if (clientId == null) {
            return venteRepository.findAll();
        }
        verifierClientId(clientId);
        clientService.consulter(clientId);
        return venteRepository.findByClientId(clientId);
    }

    public Vente consulter(Long id) {
        return venteRepository.findById(id).orElseThrow(NoSuchElementException::new);
    }

    public List<LigneVente> listerLignes(Long id) {
        consulter(id);
        return ligneVenteRepository.findByVenteId(id);
    }

    public BigDecimal calculerTotal(Long id) {
        BigDecimal total = new BigDecimal("0.00");
        for (LigneVente ligne : listerLignes(id)) {
            BigDecimal sousTotal = ligne.getPrixUnitaire().multiply(BigDecimal.valueOf(ligne.getQuantite()));
            total = total.add(sousTotal);
        }
        return total;
    }

    public Vente ajouter(Vente donnees, Long clientId) {
        Vente vente = new Vente();
        renseigner(vente, donnees, clientId);
        return venteRepository.save(vente);
    }

    @Transactional
    public Vente modifier(Long id, Vente donnees, Long clientId) {
        Vente vente = consulter(id);
        renseigner(vente, donnees, clientId);
        return venteRepository.save(vente);
    }

    @Transactional
    public void supprimer(Long id) {
        Vente vente = consulter(id);
        if (ligneVenteRepository.existsByVenteId(id)) {
            throw new IllegalStateException("Cette vente contient des lignes.");
        }
        venteRepository.delete(vente);
    }

    private void renseigner(Vente vente, Vente donnees, Long clientId) {
        LocalDate dateVente = donnees.getDateVente();
        if (dateVente == null || dateVente.getYear() < 1000 || dateVente.getYear() > 9999) {
            throw new IllegalArgumentException("La date de vente est obligatoire (année de 1000 à 9999).");
        }
        verifierClientId(clientId);

        vente.setClient(clientService.consulter(clientId));
        vente.setDateVente(dateVente);
    }

    private void verifierClientId(Long clientId) {
        if (clientId <= 0) {
            throw new IllegalArgumentException("L'identifiant de client doit être positif.");
        }
    }
}
