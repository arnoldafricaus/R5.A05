package tp1.controller;

import java.util.Optional;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tp1.entity.Joueur;
import tp1.repository.JoueurRepository;

@RestController
@RequestMapping("/demo")
public class JoueurController {

    private final JoueurRepository joueurRepository;

    public JoueurController(JoueurRepository joueurRepository) {
        this.joueurRepository = joueurRepository;
    }

    @GetMapping("/all")
    public Iterable<Joueur> getAllJoueurs() {
        return joueurRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Joueur> getJoueurById(@PathVariable Integer id) {
        Optional<Joueur> joueur = joueurRepository.findById(id);
        return joueur.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/add")
    @PreAuthorize("hasRole('COACH')")
    public Joueur addJoueur(@RequestBody Joueur joueur) {
        return joueurRepository.save(joueur);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('COACH')")
    public ResponseEntity<Joueur> updateJoueur(@PathVariable Integer id, @RequestBody Joueur details) {
        Optional<Joueur> optionalJoueur = joueurRepository.findById(id);
        if (optionalJoueur.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Joueur joueur = optionalJoueur.get();
        joueur.setNom(details.getNom());
        joueur.setPrenom(details.getPrenom());
        joueur.setNumeroLicence(details.getNumeroLicence());
        joueur.setStatut(details.getStatut());
        joueur.setDateNaissance(details.getDateNaissance());
        joueur.setTaille(details.getTaille());
        joueur.setPoids(details.getPoids());
        return ResponseEntity.ok(joueurRepository.save(joueur));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('COACH')")
    public ResponseEntity<Void> deleteJoueur(@PathVariable Integer id) {
        if (!joueurRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        joueurRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }
}
