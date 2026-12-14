package tn.univ.gestionvente.controller;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.univ.gestionvente.model.LigneVente;
import tn.univ.gestionvente.model.Vente;
import tn.univ.gestionvente.service.VenteService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/ventes")
public class VenteController {
    private final VenteService venteService;

    public VenteController(VenteService venteService) {
        this.venteService = venteService;
    }

    @GetMapping
    public ResponseEntity<?> lister(@RequestParam(required = false) Long clientId) {
        try {
            return ResponseEntity.ok(venteService.lister(clientId));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Vente> consulter(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(venteService.consulter(id));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{id}/lignes")
    public ResponseEntity<List<LigneVente>> listerLignes(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(venteService.listerLignes(id));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{id}/total")
    public ResponseEntity<BigDecimal> calculerTotal(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(venteService.calculerTotal(id));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping
    public ResponseEntity<?> ajouter(@RequestBody Vente donnees, @RequestParam Long clientId) {
        try {
            Vente ressource = venteService.ajouter(donnees, clientId);
            return ResponseEntity.status(HttpStatus.CREATED).body(ressource);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message", "Une ressource associée a été modifiée ou supprimée."));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> modifier(@PathVariable Long id, @RequestBody Vente donnees, @RequestParam Long clientId) {
        try {
            return ResponseEntity.ok(venteService.modifier(id, donnees, clientId));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message", "Une ressource associée a été modifiée ou supprimée."));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> supprimer(@PathVariable Long id) {
        try {
            venteService.supprimer(id);
            return ResponseEntity.noContent().build();
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", e.getMessage()));
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message", "Cette ressource est utilisée par un autre enregistrement."));
        }
    }
}
