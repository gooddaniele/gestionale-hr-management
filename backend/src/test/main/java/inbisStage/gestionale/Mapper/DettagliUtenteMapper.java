package inbisStage.gestionale.Mapper;

import org.springframework.stereotype.Component;

import inbisStage.gestionale.DTO.DettagliUtenteDTO;
import inbisStage.gestionale.model.DettagliUtente;

@Component 
public class DettagliUtenteMapper {

    public DettagliUtenteDTO toDto(DettagliUtente det){
         DettagliUtenteDTO dto = new DettagliUtenteDTO(
        det.getGiorniFerieMassimi(),
        det.getGiorniFerieRimanenti(),
        det.getRuoloAziendale(),
        det.getDataAssunzione(),
        det.getCessazioneRapporto(),
        det.getUtente().getId());
        return dto; 
    }
}
