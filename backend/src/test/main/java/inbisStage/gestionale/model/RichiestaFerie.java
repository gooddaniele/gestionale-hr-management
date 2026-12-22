package inbisStage.gestionale.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotEmpty;

@Entity
@Table 
public class RichiestaFerie extends Audit {
   @NotEmpty 
   @ElementCollection
@CollectionTable(
    name = "ferie_giorni",
    joinColumns = @JoinColumn(name = "ferie_id")
)
@Column(name = "giorno")
   private List<LocalDate> giorni = new ArrayList<>(); 
   @Override
   public String toString() {
      return "RichiestaFerie [giorni=" + giorni + ", ore=" + ore + ", stato=" + stato + ", dipendente=" + dipendente
            + "]";
   }
   private int ore;
   @Enumerated @Column(nullable = false)
   private StatoFerie stato; 
   @ManyToOne  
   @JoinColumn(name = "utente_id")
   private Utente dipendente; 

   public RichiestaFerie(){

   }
   public RichiestaFerie(List<LocalDate> giorni, int ore,StatoFerie stato, Utente dipendente){
    this.giorni = giorni; 
    this.ore = ore; 
    this.stato = stato; 
    this.dipendente = dipendente; 
   }
   public StatoFerie getStato(){
    return stato;
   }
   public void setStato(StatoFerie stato){
   this.stato = stato; 
   }
   
   public List<LocalDate> getGiorni() {
    return giorni;
   }
   public void setGiorni(List<LocalDate> giorni) {
    this.giorni = giorni;
   }
   public int getOre() {
    return ore;
   }
   public void setOre(int ore) {
    this.ore = ore;
   }
   public Utente getDipendente() {
    return dipendente;
   }
   public void setDipendente(Utente dipendente) {
    this.dipendente = dipendente;
   }
   
}
