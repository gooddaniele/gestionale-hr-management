package inbisStage.gestionale.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import inbisStage.gestionale.DTO.ApprovazioneFerieDto;
import inbisStage.gestionale.DTO.RichiestaFerieDto;
import inbisStage.gestionale.Mapper.RichiestaFerieMapper;
import inbisStage.gestionale.eccezioni.UserNotFoundException;
import inbisStage.gestionale.model.DettagliUtente;
import inbisStage.gestionale.model.RichiestaFerie;
import inbisStage.gestionale.model.StatoFerie;
import inbisStage.gestionale.model.Utente;
import inbisStage.gestionale.repository.DettagliUtenteRepository;
import inbisStage.gestionale.repository.RichiestaFerieRepository;
import inbisStage.gestionale.repository.UtenteRepository;
import jakarta.transaction.Transactional;

@Service 
public class RichiestaFerieService {
    private final RichiestaFerieRepository richiestaFerieRepository;
    private final DettagliUtenteRepository dettagliUtenteRepository; 
    private final UtenteRepository utenteRepository; 
    private final RichiestaFerieMapper ferieMapper; 

    public RichiestaFerieService( UtenteRepository utenteRepository, RichiestaFerieMapper ferieMapper, RichiestaFerieRepository ferieRepository, DettagliUtenteRepository DettagliUtenteRepository){ 
        this.utenteRepository = utenteRepository; 
        this.ferieMapper = ferieMapper; 
        this.richiestaFerieRepository = ferieRepository;
        this.dettagliUtenteRepository = DettagliUtenteRepository;   
    }
    public int calcolaOre(List<LocalDate> giorni){
        if(giorni == null || giorni.isEmpty())
            return 0;
        int ore = giorni.size()*8;
        return ore; 
    } 
    public void calcolaGiorniRimasti(DettagliUtente u){
        int anno = LocalDate.now().getYear();
    int giorniUsati = u.getUtente().getRichiestaFerie().stream().filter(f -> f.getStato() == StatoFerie.APPROVATA).flatMap(f-> f.getGiorni().stream()).filter(g -> g.getYear() == anno).mapToInt(g-> 1).sum();    
        u.setGiorniFerieRimanenti(u.getGiorniFerieMassimi() - giorniUsati);         
        dettagliUtenteRepository.save(u);
    }
    public boolean controlloFerie(DettagliUtente u, RichiestaFerieDto dto){
        if(dto.getGiorni() == null || dto.getGiorni().isEmpty()){
            return false;
        }else
        return u.getGiorniFerieRimanenti()>= dto.getGiorni().size();
    }
    
    public String richiestaFerie(RichiestaFerieDto dto){
        int ore = calcolaOre(dto.getGiorni());
        if (ore == 0) return "giorni non presenti nella richiesta"; 
        Utente utente = utenteRepository.findById(dto.getUtenteId()).orElseThrow(()-> new UserNotFoundException("utente non trovato"));
        StatoFerie stato = StatoFerie.DA_APPROVARE; 
        RichiestaFerie ferie = ferieMapper.toEntity(dto, ore, utente, stato);
        if(controlloFerie(utente.getDettagliUtente(), dto)== false){ 
        ferie.setStato(StatoFerie.RIFIUTATA);     
        richiestaFerieRepository.save(ferie);
        return "richiesta di ferie non approvata";
        } else {
        richiestaFerieRepository.save(ferie);
        return "richiesta di ferie inviata"; 
    }
}   
    @Transactional 
    public String modificaStato(ApprovazioneFerieDto dto){
        System.out.println("====DTO=====:"+dto.getStato()+", "+dto.getId());
    RichiestaFerie ferie = richiestaFerieRepository.findById(dto.getId()).orElseThrow(()-> new UserNotFoundException("richiesta di ferie non presente nel database"));
    System.out.println("===FERIEEE===:"+ferie.getId());
    Utente utente = utenteRepository.findById(ferie.getDipendente().getId()).orElseThrow(()-> new UserNotFoundException("utente non trovato")); 
    System.out.println("=====UTENTEEE====:"+utente.getNome());
    if(ferie.getStato() != StatoFerie.DA_APPROVARE){
        return "richiesta di ferie già gestita";
}    
    if(!dto.getStato().equalsIgnoreCase(StatoFerie.APPROVATA.name()) && !dto.getStato().equalsIgnoreCase(StatoFerie.RIFIUTATA.name()))
        return "nuovo stato non valido";
    RichiestaFerieDto controllo = ferieMapper.toDto(ferie);
    if(controlloFerie(ferie.getDipendente().getDettagliUtente(), controllo)== false) {
        ferie.setStato(StatoFerie.RIFIUTATA);
        richiestaFerieRepository.save(ferie);
        return "giorni di ferie terminati";
    } 
    ferie.setStato(StatoFerie.valueOf(dto.getStato().trim().toUpperCase()));
    richiestaFerieRepository.save(ferie);   
    if("APPROVATA".equalsIgnoreCase(dto.getStato().trim().toUpperCase())){
        calcolaGiorniRimasti(ferie.getDipendente().getDettagliUtente());
        utente.getDettagliUtente().setFerie(true);
        dettagliUtenteRepository.save(utente.getDettagliUtente());
        return "ferie approvate con successo";
    } else
        return "ferie rifiutate"; 
} 
    public List<RichiestaFerieDto> visualizzaFerieList(){
    List<RichiestaFerie> f = richiestaFerieRepository.findAll(); 
    return ferieMapper.toDtoList(f);     
    }
    
    public List<RichiestaFerieDto> visualizzaFerieListByUtente(Long id){
     List<RichiestaFerieDto> ferieUtente = visualizzaFerieList().stream().filter(f -> f.getUtenteId().equals(id)).toList();
     return ferieUtente;
    }
    public List<RichiestaFerieDto> visualizzaFerieByStato(String stato){
        List<RichiestaFerieDto> ferieByStato = visualizzaFerieList().stream().filter(f -> f.getStato().equalsIgnoreCase(stato)).toList();
        return ferieByStato;
    }
}
