package inbisStage.gestionale.Mapper;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import inbisStage.gestionale.DTO.PermessoDTO;
import inbisStage.gestionale.model.Permesso;

@Component 
public class PermessoMapper {
      
    public PermessoDTO toDTO(Permesso p){
        return PermessoDTO.builder().id(p.getId()).nome(p.getNome()).attivo(p.isAttivo()).descrizione(p.getDescrzione()).build();
    }
    public List<PermessoDTO> toDTOList(List<Permesso> p){
        List<PermessoDTO> dto = new ArrayList<>();
        for(Permesso pe : p){
           dto.add(toDTO(pe));
        }
    return dto; 
    }
}
