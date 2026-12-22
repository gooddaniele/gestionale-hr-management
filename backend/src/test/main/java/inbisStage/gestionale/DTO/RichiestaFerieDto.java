package inbisStage.gestionale.DTO;

import java.time.LocalDate;
import java.util.List;

public class RichiestaFerieDto {
private Long id;    
private String nomeRichiedente;
private String cognomeRichiedente;      
private List<LocalDate> giorni; 
private Long utenteId; 
private String stato; 

public RichiestaFerieDto(){

}
public RichiestaFerieDto(Long utenteId, String nomeRichiedente, String cognomeRichiedente, List<LocalDate> giorni, Long id, String stato){
    this.nomeRichiedente= nomeRichiedente;
    this.cognomeRichiedente= cognomeRichiedente; 
    this.giorni = giorni; 
    this.id = id; 
    this.stato = stato; 
    this.utenteId = utenteId;
}
// public int getGiorniRimasti(){
//     return giorniRimasti;
// }
// public void setGiorniRimasti(int giorniRimasti){
//     this.giorniRimasti = giorniRimasti; 
// }

public List<LocalDate> getGiorni() {
    return giorni;
}
public String getNomeRichiedente() {
    return nomeRichiedente;
}
public void setNomeRichiedente(String nomeRichiedente) {
    this.nomeRichiedente = nomeRichiedente;
}
public String getCognomeRichiedente() {
    return cognomeRichiedente;
}
public void setCognomeRichiedente(String cognomeRichiedente) {
    this.cognomeRichiedente = cognomeRichiedente;
}
public void setGiorni(List<LocalDate> giorni) {
    this.giorni = giorni;
}
public Long getId() {
    return id;
}
public void setId(Long Id) {
    this.id = Id;
}
public String getStato() {
    return stato;
}
public void setStato(String stato) {
    this.stato = stato;
}
public Long getUtenteId() {
    return utenteId;
}
public void setUtenteId(Long utenteId) {
    this.utenteId = utenteId;
}

}