package inbisStage.gestionale.Mapper;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;
import inbisStage.gestionale.DTO.TimbraturaDTO;
import inbisStage.gestionale.DTO.TimbraturaVisualDTO;
import inbisStage.gestionale.model.Timbratura;
import inbisStage.gestionale.model.TipoTimbratura;
import inbisStage.gestionale.model.Utente;
@Component
public class TimbraturaMapper {
    //trans
public TimbraturaVisualDTO toVisualDTO(Timbratura timbratura){
    TimbraturaVisualDTO tDTO = new TimbraturaVisualDTO();    
        tDTO.setData(timbratura.getData());
        tDTO.setOra(timbratura.getOra());
        tDTO.setTipo(timbratura.getTipo().toString());
        //Controllo in caso di un Utente eliminato fisicamente
        if(timbratura.getUtente() != null){
        tDTO.setNome(timbratura.getUtente().getNome());
        tDTO.setCognome(timbratura.getUtente().getCognome());   
        }
        return tDTO; 
}
    
public Timbratura toEntity(TimbraturaDTO dto, Utente utente){
    Timbratura t = new Timbratura();
    t.setUtente(utente);
    t.setTipo(TipoTimbratura.valueOf(dto.getTipo().trim().toUpperCase()));
    return t; 
}
//trans
public List<TimbraturaVisualDTO> toVisualListDTO(List<Timbratura> t) {
    List<TimbraturaVisualDTO> dto = new ArrayList<>();
    for (Timbratura ti : t){
        dto.add(toVisualDTO(ti));
    }
    return dto;    
}

}
