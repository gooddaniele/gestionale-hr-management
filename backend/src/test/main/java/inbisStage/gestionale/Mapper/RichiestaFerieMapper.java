package inbisStage.gestionale.Mapper;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import inbisStage.gestionale.DTO.ApprovazioneFerieDto;
import inbisStage.gestionale.DTO.RichiestaFerieDto;
import inbisStage.gestionale.model.RichiestaFerie;
import inbisStage.gestionale.model.StatoFerie;
import inbisStage.gestionale.model.Utente;

@Component 
public class RichiestaFerieMapper {

    public RichiestaFerie toEntity(RichiestaFerieDto dto, int ore, Utente utente, StatoFerie stato){
        RichiestaFerie ferie = new RichiestaFerie(); 
        ferie.setGiorni(dto.getGiorni());
        ferie.setOre(ore);
        ferie.setDipendente(utente);
        ferie.setStato(stato);
        return ferie; 
    }
    public RichiestaFerieDto toDto(RichiestaFerie f){
        RichiestaFerieDto dto = new RichiestaFerieDto();
        dto.setGiorni(f.getGiorni());
        dto.setStato(f.getStato().name());
        dto.setId(f.getId());
        dto.setNomeRichiedente(f.getDipendente().getNome());
        dto.setCognomeRichiedente(f.getDipendente().getCognome());
        dto.setUtenteId(f.getDipendente().getId());
        return dto; 
    }
    public ApprovazioneFerieDto toApprovazioneDTO(RichiestaFerie ferie){
      ApprovazioneFerieDto dto = new ApprovazioneFerieDto(); 
      dto.setId(ferie.getId());  
      dto.setStato(ferie.getStato().name());
      return dto; 
    }
    public List<RichiestaFerieDto> toDtoList(List<RichiestaFerie> ferie){
        List<RichiestaFerieDto> dtoList = ferie.stream().map(f -> toDto(f)).collect(Collectors.toList());
        // List<FerieDto> dtoList = new ArrayList<>();
        // for(Ferie f : ferie){
        //     for(Utente u : utenti){
        //         if(f.getDipendente().equals(u)){
        //            FerieDto dto = toDto(f, u);
        //            dtoList.add(dto);
        //         }
        //     }
        // }
        return dtoList; 
    }
} 
