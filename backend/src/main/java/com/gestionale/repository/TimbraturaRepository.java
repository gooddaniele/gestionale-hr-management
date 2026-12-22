package com.gestionale.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.gestionale.model.Timbratura;
import java.time.LocalDate;

public interface TimbraturaRepository extends JpaRepository<Timbratura, Long> {

Optional<List<Timbratura>> findByUtenteId(Long id);
Optional<List<Timbratura>> findByData(LocalDate data);
Optional<Timbratura> findFirstByUtenteIdAndDataOrderByOraDesc(Long id, LocalDate data);
List<Timbratura> findByUtenteIdAndDataBetween(Long id, LocalDate dataInizio, LocalDate dataFine);
}
