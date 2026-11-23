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
import tp1.entity.Matchs;
import tp1.entity.Participation;
import tp1.repository.JoueurRepository;
import tp1.repository.MatchsRepository;
import tp1.repository.ParticipationRepository;

@RestController
@RequestMapping("/participations")
public class ParticipationController {

    private final ParticipationRepository participationRepository;
    private final JoueurRepository joueurRepository;
    private final MatchsRepository matchsRepository;

    public ParticipationController(
            ParticipationRepository participationRepository,
            JoueurRepository joueurRepository,
            MatchsRepository matchsRepository) {
        this.participationRepository = participationRepository;
        this.joueurRepository = joueurRepository;
        this.matchsRepository = matchsRepository;
    }

    @GetMapping("/all")
    public Iterable<Participation> getAllParticipations() {
        return participationRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Participation> getParticipationById(@PathVariable Integer id) {
        Optional<Participation> participation = participationRepository.findById(id);
        return participation.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/match/{matchId}")
    public Iterable<Participation> getByMatch(@PathVariable Integer matchId) {
        return participationRepository.findByMatchId(matchId);
    }

    @GetMapping("/joueur/{joueurId}")
    public Iterable<Participation> getByJoueur(@PathVariable Integer joueurId) {
        return participationRepository.findByJoueurId(joueurId);
    }

    @PostMapping("/add")
    @PreAuthorize("hasRole('COACH')")
    public ResponseEntity<Participation> addParticipation(@RequestBody Participation participation) {
        if (!resolveRelations(participation, participation)) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(participationRepository.save(participation));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('COACH')")
    public ResponseEntity<Participation> updateParticipation(
            @PathVariable Integer id, @RequestBody Participation details) {
        Optional<Participation> optionalParticipation = participationRepository.findById(id);
        if (optionalParticipation.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Participation participation = optionalParticipation.get();
        if (!resolveRelations(details, participation)) {
            return ResponseEntity.badRequest().build();
        }
        participation.setFeuilleMatch(details.getFeuilleMatch());
        participation.setPoste(details.getPoste());
        participation.setEstCapitaine(details.isEstCapitaine());
        participation.setEvaluation(details.getEvaluation());
        participation.setCommentaire(details.getCommentaire());
        return ResponseEntity.ok(participationRepository.save(participation));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('COACH')")
    public ResponseEntity<Void> deleteParticipation(@PathVariable Integer id) {
        if (!participationRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        participationRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }

    private boolean resolveRelations(Participation source, Participation target) {
        if (source.getJoueur() != null && source.getJoueur().getId() != null) {
            Optional<Joueur> joueur = joueurRepository.findById(source.getJoueur().getId());
            if (joueur.isEmpty()) {
                return false;
            }
            target.setJoueur(joueur.get());
        }
        if (source.getMatch() != null && source.getMatch().getId() != null) {
            Optional<Matchs> match = matchsRepository.findById(source.getMatch().getId());
            if (match.isEmpty()) {
                return false;
            }
            target.setMatch(match.get());
        }
        return true;
    }
}
