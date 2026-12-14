package tn.univ.gestionvente.controller;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.univ.gestionvente.model.LigneVente;
import tn.univ.gestionvente.service.LigneVenteService;

import java.util.Map;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/lignes-vente")
public class LigneVenteController {
    private final LigneVenteService ligneVenteService;

    public LigneVenteController(LigneVenteService ligneVenteService) {
        this.ligneVenteService = ligneVenteService;
    }

    @GetMapping
    public ResponseEntity<?> lister(@RequestParam(required = false) Long venteId) {
        try {
            return ResponseEntity.ok(ligneVenteService.lister(venteId));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<LigneVente> consulter(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(ligneVenteService.consulter(id));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping
    public ResponseEntity<?> ajouter(@RequestParam Long venteId, @RequestParam Long produitId, @RequestParam int quantite) {
        try {
            LigneVente ressource = ligneVenteService.ajouter(venteId, produitId, quantite);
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
    public ResponseEntity<?> modifier(@PathVariable Long id,
                                       @RequestParam Long venteId,
                                       @RequestParam Long produitId,
                                       @RequestParam int quantite) {
        try {
            return ResponseEntity.ok(ligneVenteService.modifier(id, venteId, produitId, quantite));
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
            ligneVenteService.supprimer(id);
            return ResponseEntity.noContent().build();
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
