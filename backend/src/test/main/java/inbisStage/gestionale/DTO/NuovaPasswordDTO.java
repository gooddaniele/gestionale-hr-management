package inbisStage.gestionale.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@NoArgsConstructor 
@AllArgsConstructor 
public class NuovaPasswordDTO {

@NotBlank
private String passwordAttuale;
 
@NotBlank
@Size(min = 8)
private String nuovaPassword;

}
