package inbisStage.gestionale.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import inbisStage.gestionale.model.Permesso;
import java.util.List;
import java.util.Optional;

public interface PermessoRepository extends JpaRepository<Permesso, Long>{
    Optional<List<Permesso>> findByRuoli_id(Long id);
    Optional<Permesso> findByNome(String nome);
    List<Permesso> findByAttivoTrueAndDeletedFalse();
}
