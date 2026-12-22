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
public class PermessoDTO {
      private Long id;
      private String nome;
      private boolean attivo;
      private String descrizione;
}
