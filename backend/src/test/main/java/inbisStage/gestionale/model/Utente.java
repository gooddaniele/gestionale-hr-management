package inbisStage.gestionale.model;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity 
@Table(name = "utenti")
 public class Utente extends Audit {
     @NotBlank @Size(max = 30) @Column (nullable = false)
     private String nome;
     @NotBlank @Size(max = 30) @Column (nullable = false)
     private String cognome;
     @NotBlank @Size(min = 8) @Column (nullable = false)
     private String password;
     @NotBlank @Email 
     @Column (unique = true, nullable = false)
     private String email;
     private boolean attivo;
     
     //lato proprietario: un utente ha un ruolo di accesso assegnato 
     @ManyToOne (fetch = FetchType.LAZY)
     @JoinColumn(name = "ruolo_id")  
     private Ruolo ruolo;

     @OneToMany(mappedBy = "utente", fetch = FetchType.LAZY) 
     private Set<Timbratura> timbrature = new HashSet<>();

     @OneToMany(mappedBy = "dipendente", fetch = FetchType.LAZY)
     private List<RichiestaFerie> richiesta = new ArrayList<>();
     
     @OneToOne (mappedBy = "utente")
     private DettagliUtente dettagliUtente; 
 

     public Utente( String nome, String cognome, String email, boolean attivo, Ruolo ruolo, Set<Timbratura> timbrature, List<RichiestaFerie> richiesta, DettagliUtente dettagliUtente) {
        this.nome = nome;
        this.cognome = cognome;
        this.email = email;
        this.attivo = attivo;
        this.ruolo = ruolo;
        this.timbrature = timbrature;
        this.richiesta = richiesta; 
        this.dettagliUtente = dettagliUtente; 
    }
     public Utente() {
     }
     public DettagliUtente getDettagliUtente(){
        return dettagliUtente; 
     }
     public  void setDettagliUtente(DettagliUtente dettagliUtente){
        this.dettagliUtente = dettagliUtente; 
     }
     public List<RichiestaFerie> getRichiestaFerie(){
        return richiesta; 
     }
     public void setFerie(List<RichiestaFerie> richiesta){
        this.richiesta = richiesta; 
     }
     public String getPassword() {
         return password;
     }

     public void setPassword(String password) {
         this.password = password;
     }

     public String getEmail() {
         return email;
     }

     public void setEmail(String email) {
         this.email = email;
     }

     public boolean isAttivo() {
         return attivo;
     }

     public String getNome() {
        return nome;
    }

     public void setNome(String nome) {
         this.nome = nome;
     }

     public String getCognome() {
         return cognome;
     }

     public void setCognome(String cognome) {
         this.cognome = cognome;
     }

     public void setAttivo(boolean attivo) {
         this.attivo = attivo;
     }

     public Ruolo getRuolo() {
         return ruolo;
     }

     public void setRuolo(Ruolo ruolo) {
         this.ruolo = ruolo;
     }

     public Set<Timbratura> getTimbrature() {
         return timbrature;
     }

     public void setTimbrature(Set<Timbratura> timbrature) {
         this.timbrature = timbrature;
     }

     @Override
    public String toString() {
        return "Utente [nome=" + nome + ", cognome=" + cognome + ", password=" + password + ", email=" + email
                + ", attivo=" + attivo + ", ruolo=" + ruolo + ", timbrature=" + timbrature + ", richiesta=" + richiesta
                + ", dettagliUtente=" + dettagliUtente + "]";
    }
     
     
}
