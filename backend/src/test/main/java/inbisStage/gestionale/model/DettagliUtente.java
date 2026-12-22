package inbisStage.gestionale.model;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
@Entity 
@Table 
public class DettagliUtente extends Audit{
   
 private int giorniFerieMassimi;
 private int giorniFerieRimanenti; 
 private boolean ferie; 
 private String ruoloAziendale; 
 private LocalDate dataAssunzione; 
 private LocalDate cessazioneRapporto;
 @Column(columnDefinition = "MEDIUMTEXT")
 private String fotoProfilo;
 @OneToOne
 @JoinColumn(name = "utente_id") 
 private Utente utente;  

 public DettagliUtente(){

 }
 public DettagliUtente(boolean ferie, int giorniFerieMassimi, int giorniFerieRimanenti, String ruoloAziendale, LocalDate dataAssunzione, LocalDate cessazioneRapporto, Utente utente){
    this.giorniFerieMassimi = giorniFerieMassimi; 
    this.giorniFerieRimanenti = giorniFerieRimanenti; 
    this.ruoloAziendale = ruoloAziendale; 
    this.dataAssunzione = dataAssunzione; 
    this.cessazioneRapporto = cessazioneRapporto;
    this.utente = utente;  
    this.ferie = ferie; 
 }
 
 public Utente getUtente(){
    return utente; 
 }
 public void setUtente(Utente utente){
    this.utente = utente;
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
 public boolean isFerie() {
   return ferie;
 }
 public void setFerie(boolean ferie) {
   this.ferie = ferie;
 }
 public String getFotoProfilo() {
   return fotoProfilo;
 }
 public void setFotoProfilo(String fotoProfilo) {
   this.fotoProfilo = fotoProfilo;
 }
 

 
}
