package inbisStage.gestionale.Mapper;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import inbisStage.gestionale.DTO.UtenteDTO;
import inbisStage.gestionale.model.Utente;

@Component 
public class UtenteMapper {

    public UtenteDTO toDto(Utente utente){
        UtenteDTO dto = new UtenteDTO();
        dto.setNome(utente.getNome());
        dto.setCognome(utente.getCognome());
        dto.setEmail(utente.getEmail());
        dto.setId(utente.getId());
        dto.setAttivo(utente.isAttivo());
        dto.setRuoloId(utente.getRuolo() != null ? utente.getRuolo().getId() : null);
        return dto;
    }
    public List<UtenteDTO> toDTOList(List<Utente> utenti){
        List<UtenteDTO> utentiDTO = new ArrayList<>();
        for(Utente utente: utenti){
            UtenteDTO utenteDTO = toDto(utente); 
            utentiDTO.add(utenteDTO);  
        }
        return utentiDTO;
    }

}
