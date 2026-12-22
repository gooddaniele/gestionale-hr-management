package inbisStage.gestionale.model;

import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;

// Con Ruolo qui in specifico si intende il ruolo di accesso 
@Entity 
@Table(name = "ruoli")
public class Ruolo extends Audit {
   @NotBlank 
   @Column (nullable = false, unique = true)
   private String nome;
   @NotBlank 
   @Column (nullable = false)
   private String descrizione;
   private boolean attivo;

   //lato inverso: un ruolo pero puo essere assegnato a tanti utenti
   @OneToMany (mappedBy = "ruolo") 
   private Set<Utente> utenti = new HashSet<>();
   
   //lato proprietario: Ruolo
   @ManyToMany (fetch = FetchType.LAZY)
   @JoinTable(name = "ruolo_permesso", 
    joinColumns = @JoinColumn(name = "ruolo_id"),
    inverseJoinColumns = @JoinColumn(name = "permessi_id"))
   private Set<Permesso> permessi = new HashSet<>();

    public Ruolo(String nome, String descrizione, boolean attivo, Set<Utente> utenti, Set<Permesso> permessi) {
    this.nome = nome;
    this.descrizione = descrizione;
    this.attivo = attivo;
    this.utenti = utenti;
    this.permessi = permessi;
}

   public Ruolo() {
   }

   public String getNome() {
    return nome;
   }

   public void setNome(String nome) {
    this.nome = nome;
   }

   public String getDescrizione() {
    return descrizione;
   }

   public void setDescrizione(String descrizione) {
    this.descrizione = descrizione;
   }

   public boolean isAttivo() {
    return attivo;
   }

   public void setAttivo(boolean attivo) {
    this.attivo = attivo;
   }


   public Set<Permesso> getPermessi() {
    return permessi;
   }

   public void setPermessi(Set<Permesso> permessi) {
    this.permessi = permessi;
   }

   public Set<Utente> getUtenti() {
    return utenti;
   }

   public void setUtenti(Set<Utente> utenti) {
    this.utenti = utenti;
   }

   @Override
   public String toString() {
    return "Ruolo [nome=" + nome + ", descrizione=" + descrizione + ", attivo=" + attivo + "]";
   }



}
