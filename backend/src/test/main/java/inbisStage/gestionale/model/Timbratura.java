package inbisStage.gestionale.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.EnumType;


@Entity
@Table(name = "timbrature")
public class Timbratura extends Audit{
    @Column(nullable = false)
    private LocalDate data;
    @Column(nullable = false)
    private LocalTime ora; 
    @Enumerated(EnumType.STRING) @Column (nullable = false)
    private TipoTimbratura tipo;
    @ManyToOne (fetch = FetchType.LAZY)
    @JoinColumn(name = "utente_id")
    private Utente utente;

     public Timbratura(LocalDate data, LocalTime ora, TipoTimbratura tipo, Utente utente) {
        this.data = data;
        this.ora= ora;
        this.tipo = tipo;
        this.utente = utente;
     }
     @PrePersist 
     public void assegnadataOra(){
        LocalDateTime adesso = LocalDateTime.now();
        this.data = adesso.toLocalDate();
        this.ora= adesso.toLocalTime();        
     }

     public Timbratura() {
     }


     public LocalDate getData() {
         return data;
     }

     public void setData(LocalDate data){
        this.data = data;
     }

     public LocalTime getOra(){
         return ora; 
     }

     public void setOra(LocalTime ora){
        this.ora = ora;
     }

     public TipoTimbratura getTipo() {
         return tipo;
     }

     public void setTipo(TipoTimbratura tipo) {
         this.tipo = tipo;
     }

     public Utente getUtente() {
         return utente;
     }

     public void setUtente(Utente utente) {
         this.utente = utente;
     }

}