package inbisStage.gestionale.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class RegistrazioneDTO {
   @NotBlank 
   private String nome;
   @NotBlank 
   private String cognome;
   @NotBlank 
   @Email 
   private String email;
   @NotBlank 
   private String password;

   
   public RegistrazioneDTO(String nome, String cognome, String email, String password) {
    this.nome = nome;
    this.cognome = cognome;
    this.email = email;
    this.password = password;
   }


   public RegistrazioneDTO() {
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


   public String getEmail() {
    return email;
   }


   public void setEmail(String email) {
    this.email = email;
   }


   public String getPassword() {
    return password;
   }


   public void setPassword(String password) {
    this.password = password;
   }


   @Override
   public String toString() {
    return "RegistrazioneDTO [nome=" + nome + ", cognome=" + cognome + ", email=" + email + "]";
   }

   
}
