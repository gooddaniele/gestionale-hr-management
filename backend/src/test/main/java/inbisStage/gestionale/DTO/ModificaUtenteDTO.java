package inbisStage.gestionale.DTO;

import jakarta.validation.constraints.Email;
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
public class ModificaUtenteDTO {
       private long id; 
       private String nome;
       private String cognome;
       @Email 
       private String email;
       
}
