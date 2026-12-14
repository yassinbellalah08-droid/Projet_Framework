package tn.univ.gestionvente.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.univ.gestionvente.model.Client;
import tn.univ.gestionvente.repository.ClientRepository;
import tn.univ.gestionvente.repository.VenteRepository;

import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;

@Service
public class ClientService {
    private final ClientRepository clientRepository;
    private final VenteRepository venteRepository;

    public ClientService(ClientRepository clientRepository, VenteRepository venteRepository) {
        this.clientRepository = clientRepository;
        this.venteRepository = venteRepository;
    }

    public List<Client> lister(String nom) {
        if (nom == null) {
            return clientRepository.findAll();
        }
        if (nom.isBlank()) {
            throw new IllegalArgumentException("Le filtre nom ne doit pas être vide.");
        }
        return clientRepository.findByNomContainingIgnoreCase(nom.strip());
    }

    public Client consulter(Long id) {
        return clientRepository.findById(id).orElseThrow(NoSuchElementException::new);
    }

    public Client ajouter(Client donnees) {
        Client client = new Client();
        renseigner(client, donnees);
        return clientRepository.save(client);
    }

    @Transactional
    public Client modifier(Long id, Client donnees) {
        Client client = consulter(id);
        renseigner(client, donnees);
        return clientRepository.save(client);
    }

    @Transactional
    public void supprimer(Long id) {
        Client client = consulter(id);
        if (venteRepository.existsByClientId(id)) {
            throw new IllegalStateException("Ce client est associé à une vente.");
        }
        clientRepository.delete(client);
    }

    private void renseigner(Client client, Client donnees) {
        String nom = donnees.getNom();
        if (nom == null || nom.isBlank() || nom.strip().length() > 100) {
            throw new IllegalArgumentException("Le nom doit contenir de 1 à 100 caractères.");
        }

        String email = donnees.getEmail();
        if (email == null || email.strip().length() > 150
                || !email.strip().matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
            throw new IllegalArgumentException("Une adresse email valide est obligatoire (150 caractères maximum).");
        }
        email = email.strip().toLowerCase(Locale.ROOT);

        Client autreClient = clientRepository.findByEmailIgnoreCase(email).orElse(null);
        if (autreClient != null && !autreClient.getId().equals(client.getId())) {
            throw new IllegalStateException("Cette adresse email est déjà utilisée.");
        }

        client.setNom(nom.strip());
        client.setEmail(email);
    }
}
