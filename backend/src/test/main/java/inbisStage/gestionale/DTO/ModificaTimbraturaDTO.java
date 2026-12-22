package inbisStage.gestionale.DTO;

import java.time.LocalDate;
import java.time.LocalTime;
import inbisStage.gestionale.model.TipoTimbratura;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter 
@Builder 
@NoArgsConstructor 
@AllArgsConstructor 
public class ModificaTimbraturaDTO {
        private LocalDate data;
        private LocalTime ora;
        private TipoTimbratura tipo;
}
