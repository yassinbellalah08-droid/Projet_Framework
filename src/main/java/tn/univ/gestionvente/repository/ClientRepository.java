package tn.univ.gestionvente.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.univ.gestionvente.model.Client;

import java.util.List;
import java.util.Optional;

public interface ClientRepository extends JpaRepository<Client, Long> {
    Optional<Client> findByEmailIgnoreCase(String email);

    List<Client> findByNomContainingIgnoreCase(String nom);
}
