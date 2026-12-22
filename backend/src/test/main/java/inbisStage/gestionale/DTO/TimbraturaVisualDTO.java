package inbisStage.gestionale.DTO;

import java.time.LocalDate;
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
public class TimbraturaVisualDTO {
 private LocalDate data; 
 private LocalTime ora;
 private String tipo;
 private String nome; 
 private String cognome;

}
