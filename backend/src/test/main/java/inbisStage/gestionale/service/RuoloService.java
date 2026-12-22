package inbisStage.gestionale.service;

import java.util.List;
import org.springframework.stereotype.Service;

import inbisStage.gestionale.DTO.AggiornaRuoloDTO;
import inbisStage.gestionale.DTO.CreaRuoloDTO;
import inbisStage.gestionale.DTO.ModificaRuoloDTO;
import inbisStage.gestionale.DTO.ModificaRuoloUscitaDTO;
import inbisStage.gestionale.DTO.RuoloDTO;
import inbisStage.gestionale.Mapper.RuoloMapper;
import inbisStage.gestionale.eccezioni.BadRequest;
import inbisStage.gestionale.eccezioni.UserNotFoundException;
import inbisStage.gestionale.model.Ruolo;
import inbisStage.gestionale.model.Utente;
import inbisStage.gestionale.repository.RuoloRepository;
import inbisStage.gestionale.repository.UtenteRepository;
import jakarta.transaction.Transactional;

@Service 
public class RuoloService {
      
    private final RuoloRepository ruoloRepository;
    private final RuoloMapper ruoloMapper;
    private final UtenteRepository utenteRepository;

    public RuoloService(UtenteRepository utenteRepository, RuoloRepository ruoloRepository, RuoloMapper ruoloMapper) {
        this.ruoloRepository = ruoloRepository;
        this.ruoloMapper = ruoloMapper;
        this.utenteRepository =utenteRepository; 
    }

    public List<ModificaRuoloUscitaDTO> mostraTuttiRuoli() {
        List<Ruolo> ruoli = ruoloRepository.findAll();
        if(ruoli.isEmpty()){
            throw new RuntimeException("Nessun Ruolo trovato");
        }
        return ruoloMapper.toUscitaDTOList(ruoli);
    }

    public RuoloDTO visualizzaRuolo(Long id){
        return ruoloMapper.toDTO(ruoloRepository.findById(id)
        .orElseThrow(()-> new UserNotFoundException("ruolo con id "+id+" non trovato")));
    }

    @Transactional 
    public ModificaRuoloDTO modificaRuoloUtente(Long id, ModificaRuoloDTO dto){
        Utente utente = utenteRepository.findById(id)
        .orElseThrow(()-> new UserNotFoundException("utente con id "+id+" non trovato"));
    if(dto == null || dto.getId() ==null){
        throw new BadRequest("iD Ruolo non presente nel dto");
    }
        Ruolo ruolo = ruoloRepository.findById(dto.getId())
        .orElseThrow(()-> new UserNotFoundException("ruolo con id "+dto.getId()+" non trovato"));
        utente.setRuolo(ruolo);
    utenteRepository.save(utente);
    return ruoloMapper.toModificaDTO(ruolo);
    }
    public boolean isAdmin(Ruolo ruolo){
     return ruolo != null && "ADMIN".equalsIgnoreCase(ruolo.getNome());
    }
  
    public RuoloDTO aggiungiRuolo(CreaRuoloDTO dto){
        //controlla se Ruolo esiste gia con Nome
      if(ruoloRepository.findByNome(dto.getNome()).isPresent()){
         throw new BadRequest("Ruolo esiste gia!");
    }
    //Creo il nuovo Ruolo
    Ruolo ruolo = new Ruolo();
    ruolo.setNome(dto.getNome());
    ruolo.setDescrizione(dto.getDescrizione());
    ruolo.setAttivo(dto.isAttivo());
    Ruolo ruoloSalvato = ruoloRepository.save(ruolo);
    return ruoloMapper.toDTO(ruoloSalvato);
}

    //SoftDelete
    public void rimuoviRuolo(Long id){
        Ruolo ruolo = ruoloRepository.findById(id).orElseThrow(() -> new UserNotFoundException("Ruolo con uesto ID non trovato!"));
        ruolo.setDeleted(true);
        ruoloRepository.save(ruolo);
    }

    //Eliminazione fisica
    @Transactional 
    public void eliminaRuolo(Long id){
        //cerca ruolo tramite id se non si trova throw Exception
      Ruolo ruolo = ruoloRepository.findById(id).orElseThrow(() -> new UserNotFoundException("Ruolo con" + id + "non trovato"));
      //Impedisco di eliminare il Ruolo "EMPLOYEE"
      if("EMPLOYEE".equalsIgnoreCase(ruolo.getNome())){
        throw new BadRequest("Ruolo EMPLOYEE non puo essere eliminato!");
      }
      //Recupero il Ruolo predefinito Employee
      Ruolo ruoloEmployee = ruoloRepository.findByNome("EMPLOYEE").orElseThrow(() -> new BadRequest("Il Ruolo EMPLOYEE non esiste!"));
      //Controllo che EMPLOYEE sia attivo
      if(!ruoloEmployee.isAttivo()){
        throw new BadRequest("Ruolo EMPLOYEE non attivo!");
      }
      //scollego Utente dal Ruolo attuale e riassegno al Ruolo predefinito EMPLOYEE
      for(Utente utenti: ruolo.getUtenti()){
        utenti.setRuolo(ruoloEmployee);
      }
      //Salvo ma anche qui non è necessario
    utenteRepository.saveAll(ruolo.getUtenti());
      //scollega Ruolo dai Permessi
      ruolo.getPermessi().clear();
    //Elimino il Ruolo vecchio
    ruoloRepository.delete(ruolo);
    }

    @Transactional 
    public RuoloDTO modificaRuolo(Long id, AggiornaRuoloDTO dto){
        //Verifichiamo il DTO 
        if(dto == null){
            throw new BadRequest("Dati di modifica mancanti!");
        }
        //Troviamo il Ruolo tramite ID
        Ruolo ruolo = ruoloRepository.findById(id).orElseThrow(() -> new UserNotFoundException("Ruolo con questo ID non trovato!"));
        //Modifico i campi presenti
        if(dto.getNome() != null){
            if(ruoloRepository.findByNome(dto.getNome()).isPresent()){
                throw new BadRequest("Ruolo con questo Nome esiste già!");
            }
            ruolo.setNome(dto.getNome());
        }
        if(dto.getDescrizione() != null){
            ruolo.setDescrizione(dto.getDescrizione());
        }
        if(dto.getAttivo() != null){
            ruolo.setAttivo(dto.getAttivo());
        }
        //salvo e restituisco DTO aggiornato
        Ruolo ruoloAggiornato = ruoloRepository.save(ruolo);
        return ruoloMapper.toDTO(ruoloAggiornato);
    }

    public List<RuoloDTO> getRuoliAttivi(){
        List<Ruolo> ruoli = ruoloRepository.findByAttivoTrueAndDeletedFalse();
        return ruoloMapper.toDTOList(ruoli);
    }


}
