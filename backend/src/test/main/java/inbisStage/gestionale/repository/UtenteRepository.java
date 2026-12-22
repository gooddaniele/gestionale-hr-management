package inbisStage.gestionale.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import inbisStage.gestionale.model.Utente;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;

public interface UtenteRepository extends JpaRepository<Utente, Long> {
Optional<Utente> findByEmail(String email);
boolean existsByEmailAndIdNot(String email, Long id);
Optional<List<Utente>> findUtenteByRuoloId (Long id);
List<Utente> findByAttivoTrueAndDeletedFalse();
@EntityGraph(attributePaths = {"ruolo", "ruolo.permessi"})
Optional<Utente> findWithRuoloAndPermessiById(Long id);
}