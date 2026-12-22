package inbisStage.gestionale.DTO;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter 
@Setter 
@AllArgsConstructor 
@Builder 
@NoArgsConstructor 
public class CreaRuoloDTO {
        @NotBlank 
        private String nome;
        @NotBlank 
        private String descrizione;
        private boolean attivo;
}
