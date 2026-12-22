package inbisStage.gestionale.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import inbisStage.gestionale.model.DettagliUtente;
import java.util.Optional;


public interface DettagliUtenteRepository extends JpaRepository<DettagliUtente, Long>{
Optional<DettagliUtente> findByUtenteId(Long id);

}
