package inbisStage.gestionale.DTO;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter 
@Setter 
@NoArgsConstructor 
@AllArgsConstructor 
@Builder 
public class ModificaPermessoDTO {
       private String nome;
       private String descrizione;
       private Boolean attivo;
       private List<Long> ruoli;
}
