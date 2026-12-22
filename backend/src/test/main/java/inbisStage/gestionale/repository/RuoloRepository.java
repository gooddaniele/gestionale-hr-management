package inbisStage.gestionale.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import inbisStage.gestionale.model.Ruolo;

public interface RuoloRepository extends JpaRepository<Ruolo, Long>{
  Optional<Ruolo> findByNome(String nome);
  List<Ruolo> findByAttivoTrueAndDeletedFalse();
}
