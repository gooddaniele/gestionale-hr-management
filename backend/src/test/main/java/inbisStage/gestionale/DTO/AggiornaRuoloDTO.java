package inbisStage.gestionale.DTO;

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
public class AggiornaRuoloDTO {
       private String nome;
       private String descrizione;
       private Boolean attivo;
}
