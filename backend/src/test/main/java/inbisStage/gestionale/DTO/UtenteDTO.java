package inbisStage.gestionale.DTO;

public class UtenteDTO {
   private Long id;
   private String nome;
   private String cognome;
   private String email;
   private boolean attivo;
   private Long ruoloId;
   private int giorniFerie; 

   
   public UtenteDTO(Long id, String nome, String cognome, String email, boolean attivo, Long ruoloId, int giorniFerie) {
    this.id = id;
    this.nome = nome;
    this.cognome = cognome;
    this.email = email;
    this.attivo = attivo;
    this.ruoloId = ruoloId;
    this.giorniFerie = giorniFerie; 
   }


   public UtenteDTO() {
   }
   
   public Long getId() {
    return id;
   }
   public void setId(Long id){
      this.id = id;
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


   public boolean isAttivo() {
    return attivo;
   }


   public void setAttivo(boolean attivo) {
    this.attivo = attivo;
   }


   public Long getRuoloId() {
    return ruoloId;
   }


   public void setRuoloId(Long ruoloId) {
    this.ruoloId = ruoloId;
   }


   @Override
   public String toString() {
    return "UtenteDTO [id=" + id + ", nome=" + nome + ", cognome=" + cognome + ", email=" + email + ", attivo=" + attivo
            + ", ruoloId=" + ruoloId + "]";
   }


   public int getGiorniFerie() {
      return giorniFerie;
   }


   public void setGiorniFerie(int giorniFerie) {
      this.giorniFerie = giorniFerie;
   }



   
}
