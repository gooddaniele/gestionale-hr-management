package inbisStage.gestionale.DTO;

public class ApprovazioneFerieDto {
private Long id;      
private String stato;

public ApprovazioneFerieDto() {
}

public ApprovazioneFerieDto(Long id, String stato) {
    this.id = id;
    this.stato = stato;
}
public Long getId() {
    return id;
}

public void setId(Long id) {
    this.id = id;
}

public String getStato() {
    return stato;
}

public void setStato(String stato) {
    this.stato = stato;
} 
}
