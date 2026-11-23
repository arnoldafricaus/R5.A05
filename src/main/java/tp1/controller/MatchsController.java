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
import tp1.entity.Matchs;
import tp1.repository.MatchsRepository;

@RestController
@RequestMapping("/matchs")
public class MatchsController {

    private final MatchsRepository matchsRepository;

    public MatchsController(MatchsRepository matchsRepository) {
        this.matchsRepository = matchsRepository;
    }

    @GetMapping("/all")
    public Iterable<Matchs> getAllMatchs() {
        return matchsRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Matchs> getMatchById(@PathVariable Integer id) {
        Optional<Matchs> match = matchsRepository.findById(id);
        return match.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/add")
    @PreAuthorize("hasRole('COACH')")
    public Matchs addMatch(@RequestBody Matchs match) {
        return matchsRepository.save(match);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('COACH')")
    public ResponseEntity<Matchs> updateMatch(@PathVariable Integer id, @RequestBody Matchs details) {
        Optional<Matchs> optionalMatch = matchsRepository.findById(id);
        if (optionalMatch.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Matchs match = optionalMatch.get();
        match.setDateHeure(details.getDateHeure());
        match.setNomEquipeAdverse(details.getNomEquipeAdverse());
        match.setLieu(details.getLieu());
        match.setAdresse(details.getAdresse());
        match.setResultat(details.getResultat());
        return ResponseEntity.ok(matchsRepository.save(match));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('COACH')")
    public ResponseEntity<Void> deleteMatch(@PathVariable Integer id) {
        if (!matchsRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        matchsRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }
}
