package inbisStage.gestionale.DTO;

import java.time.LocalTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter 
@Builder 
@AllArgsConstructor 
@NoArgsConstructor 
public class PresenzaGiornalieraDTO {
    private Long idUtente;
    private String nome;
    private String cognome;
    private LocalTime primaEntrata;
    private LocalTime ultimaUscita;
    private Long minutiLavorati;
    private String oreLavorate;
}
