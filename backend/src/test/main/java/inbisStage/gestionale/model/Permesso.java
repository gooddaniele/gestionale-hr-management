package inbisStage.gestionale.model;

import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;

@Entity 
@Table(name = "permessi")
public class Permesso extends Audit {
    
      @NotBlank
      @Column (nullable = false, unique = true) 
      private String nome;
      private boolean attivo;
      @NotBlank
      private String descrizione;

      //lato inverso
      @ManyToMany(mappedBy = "permessi", fetch = FetchType.LAZY)
      private Set<Ruolo> ruoli = new HashSet<>();

   

      public Permesso(String nome, boolean attivo, String descrizione, Set<Ruolo> ruoli) {
        this.nome = nome;
        this.attivo = attivo;
        this.descrizione = descrizione;
        this.ruoli = ruoli;
    }

      public Permesso() {
      }

      public String getNome() {
          return nome;
      }

      public void setNome(String nome) {
          this.nome = nome;
      }

      public boolean isAttivo() {
          return attivo;
      }

      public void setAttivo(boolean attivo) {
          this.attivo = attivo;
      }

      public String getDescrzione() {
          return descrizione;
      }

      public void setDescrzione(String descrizione) {
          this.descrizione = descrizione;
      }

      public Set<Ruolo> getRuoli() {
          return ruoli;
      }

      public void setRuoli(Set<Ruolo> ruoli) {
          this.ruoli = ruoli;
      }

      @Override
      public String toString() {
        return "Permesso [ nome=" + nome + ", attivo=" + attivo + ", descrizione=" + descrizione
                + "]";
      }

  

      
}
