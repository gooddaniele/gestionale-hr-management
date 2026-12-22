package inbisStage.gestionale.Mapper;

import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

import inbisStage.gestionale.DTO.ModificaRuoloDTO;
import inbisStage.gestionale.DTO.ModificaRuoloUscitaDTO;
import inbisStage.gestionale.DTO.RuoloDTO;
import inbisStage.gestionale.model.Ruolo;
import inbisStage.gestionale.model.Permesso;
import inbisStage.gestionale.model.Utente;

@Component 
public class RuoloMapper {

    public RuoloDTO toDTO(Ruolo ruolo){
        List<Long> utentiId = new ArrayList<>();
        for(Utente utente : ruolo.getUtenti()){
          utentiId.add(utente.getId());
        } 
        List<String> permessi = new ArrayList<>();
        for (Permesso permesso : ruolo.getPermessi()){
            permessi.add(permesso.getNome());
        }
        RuoloDTO dto = RuoloDTO.builder().id(ruolo.getId()).nome(ruolo.getNome()).attivo(ruolo.isAttivo())
        .descrizione(ruolo.getDescrizione()).utenti(utentiId).permessi(permessi).build();
    return dto;    
    } 
    public List<RuoloDTO> toDTOList(List<Ruolo> ruoli){
        List<RuoloDTO> dtoList = new ArrayList<>();
        for(Ruolo ruolo : ruoli){
           dtoList.add(toDTO(ruolo));
        }
        return dtoList; 
    }
    public ModificaRuoloUscitaDTO toUscitaDTO(Ruolo ruolo){
        ModificaRuoloUscitaDTO dto = new ModificaRuoloUscitaDTO();
        dto.setNome(ruolo.getNome());
        dto.setId(ruolo.getId());
        return dto;
    }
    public List<ModificaRuoloUscitaDTO> toUscitaDTOList(List<Ruolo> ruoli){
         List<ModificaRuoloUscitaDTO> dtoList = new ArrayList<>();
         for(Ruolo r : ruoli){
            dtoList.add(toUscitaDTO(r));
         }
         return dtoList;
    }
    public ModificaRuoloDTO toModificaDTO(Ruolo ruolo) {
    ModificaRuoloDTO dto = new ModificaRuoloDTO(); 
    dto.setId(ruolo.getId());
    return dto; 
    } 
}
