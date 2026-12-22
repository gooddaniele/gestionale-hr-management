package inbisStage.gestionale.DTO;

import java.time.LocalDate;

public class DettagliUtenteDTO {
 private int giorniFerieMassimi;
 private int giorniFerieRimanenti; 
 private String ruoloAziendale; 
 private LocalDate dataAssunzione; 
 private LocalDate cessazioneRapporto;
 private Long utenteId;
 
 public DettagliUtenteDTO(int giorniFerieMassimi, int giorniFerieRimanenti, String ruoloAziendale,
        LocalDate dataAssunzione, LocalDate cessazioneRapporto, Long utenteId) {
    this.giorniFerieMassimi = giorniFerieMassimi;
    this.giorniFerieRimanenti = giorniFerieRimanenti;
    this.ruoloAziendale = ruoloAziendale;
    this.dataAssunzione = dataAssunzione;
    this.cessazioneRapporto = cessazioneRapporto;
    this.utenteId = utenteId;
 }
 public int getGiorniFerieMassimi() {
    return giorniFerieMassimi;
 }
 public void setGiorniFerieMassimi(int giorniFerieMassimi) {
    this.giorniFerieMassimi = giorniFerieMassimi;
 }
 public int getGiorniFerieRimanenti() {
    return giorniFerieRimanenti;
 }
 public void setGiorniFerieRimanenti(int giorniFerieRimanenti) {
    this.giorniFerieRimanenti = giorniFerieRimanenti;
 }
 public String getRuoloAziendale() {
    return ruoloAziendale;
 }
 public void setRuoloAziendale(String ruoloAziendale) {
    this.ruoloAziendale = ruoloAziendale;
 }
 public LocalDate getDataAssunzione() {
    return dataAssunzione;
 }
 public void setDataAssunzione(LocalDate dataAssunzione) {
    this.dataAssunzione = dataAssunzione;
 }
 public LocalDate getCessazioneRapporto() {
    return cessazioneRapporto;
 }
 public void setCessazioneRapporto(LocalDate cessazioneRapporto) {
    this.cessazioneRapporto = cessazioneRapporto;
 }
 public Long getUtenteId() {
    return utenteId;
 }
 public void setUtenteId(Long utenteId) {
    this.utenteId = utenteId;
 } 
 
}
