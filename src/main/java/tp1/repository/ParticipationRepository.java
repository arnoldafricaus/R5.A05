package tp1.repository;

import org.springframework.data.repository.CrudRepository;
import tp1.entity.Participation;

public interface ParticipationRepository extends CrudRepository<Participation, Integer> {

    Iterable<Participation> findByMatchId(Integer matchId);

    Iterable<Participation> findByJoueurId(Integer joueurId);
}
