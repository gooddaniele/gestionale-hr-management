package inbisStage.gestionale.service;

import inbisStage.gestionale.Mapper.PermessoMapper;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import inbisStage.gestionale.DTO.ModificaPermessoDTO;
import inbisStage.gestionale.DTO.PermessoDTO;
import inbisStage.gestionale.eccezioni.BadRequest;
import inbisStage.gestionale.eccezioni.UserNotFoundException;
import inbisStage.gestionale.model.Permesso;
import inbisStage.gestionale.model.Ruolo;
import inbisStage.gestionale.repository.PermessoRepository;
import inbisStage.gestionale.repository.RuoloRepository;
import jakarta.transaction.Transactional;
@Service 
public class PermessoService {

    private final PermessoMapper permessoMapper;
    private final PermessoRepository permessoRepository; 
    private final RuoloRepository ruoloRepository;

    public PermessoService(PermessoRepository permessoRepository, PermessoMapper permessoMapper, RuoloRepository ruoloRepository){
        this.permessoRepository =permessoRepository;
        this.permessoMapper = permessoMapper; 
        this.ruoloRepository = ruoloRepository;
    }

    @Transactional 
    public List<PermessoDTO> trovaByRuolo(Long id){
        List<Permesso> p = permessoRepository.findByRuoli_id(id).orElseThrow(()-> new UserNotFoundException("nessun permesso trovato per il ruolo con id "+id));
    return permessoMapper.toDTOList(p);
    }
    public List<PermessoDTO> getTuttiPermessi(){
        List<Permesso> p = permessoRepository.findAll(); 
        return permessoMapper.toDTOList(p);
    }
    public PermessoDTO getPermesso(Long id){
        Permesso p = permessoRepository.findById(id).orElseThrow(() -> new UserNotFoundException("Permesso con id" + id + "non trovato"));
        return permessoMapper.toDTO(p);
    }

    public PermessoDTO aggiungiPermesso(PermessoDTO dto){
      //controlla se Permesso esiste gia con Nome
      if(permessoRepository.findByNome(dto.getNome()).isPresent()){
        throw new BadRequest("Permesso esiste già!");
      }
      Permesso p = new Permesso();
      p.setNome(dto.getNome());
      p.setDescrzione(dto.getDescrizione());
      p.setAttivo(dto.isAttivo());
      Permesso nuovPermesso = permessoRepository.save(p);
      return permessoMapper.toDTO(nuovPermesso);
    }
    
    //Patch!! Nel DTO i Tipi sono Wrapper perche quelli primitivi non possono essere null
    @Transactional 
    public PermessoDTO modificaPermesso(Long id, ModificaPermessoDTO dto){
        //Controllo DTO
        if(dto == null){
            throw new BadRequest("Dati di modifica mancanti!");
        }
        //controllo se esiste e recupero con id
        Permesso p = permessoRepository.findById(id).orElseThrow(() -> new UserNotFoundException("Permesso con questo ID non trovato!"));
        //modifichiamo i dati el permesso trovato e solo se sono stati inviati:
        if(dto.getNome() != null){
            //controllo se Nome esiste gia
            if(permessoRepository.findByNome(dto.getNome()).isPresent()){
                throw new BadRequest("Permesso con questo Nome esiste già!");
            }
        p.setNome(dto.getNome());
    }
        if(dto.getDescrizione() != null){
        p.setDescrzione(dto.getDescrizione());
    }
        if(dto.getAttivo() != null){
        p.setAttivo(dto.getAttivo());
    }
        //Visto che Permesso e Ruolo hanno una Relazione ManyToMany va trattata in questo modo
        //prima controlliamo se il frontend ha mandato la Lista
        if(dto.getRuoli() != null) {
            //Controllo che non ci siano ID == null
            if(dto.getRuoli().contains(null)){
                throw new BadRequest("La Lista contiene un ID Ruolo non valido!");
            }
        //poi recupero la Lista dei nuovi Ruoli da collegare e modificare al Permesso tramite gli ID ricevuti
        List<Ruolo> nuoviRuoli = ruoloRepository.findAllById(dto.getRuoli());
        //Controllo che gli ID siano validi tramite lunghezza della Lista
        if(nuoviRuoli.size() != new HashSet<>(dto.getRuoli()).size()){
            throw new BadRequest("Uno o piu Ruoli non esistono!");
        }
        //Copiamo i vecchi Ruoli associati al Permesso
        Set<Ruolo> vecchiRuoli = new HashSet<>(p.getRuoli());
        //Scolleghiamo i vecchi Ruoli dai Permessi associati con un for e remove()
        for(Ruolo r: vecchiRuoli){
            r.getPermessi().remove(p);
        }
        //Svuotiamo anche dal latio inverso la Relazione
        p.getRuoli().clear();
        //Colleghiamo i nuovi Ruoli al/ai Permesso/i con un for e add()
        for(Ruolo ruolo: nuoviRuoli){
            ruolo.getPermessi().add(p);
            p.getRuoli().add(ruolo);
        }
    }
    //Salviamo le modifiche 
    Permesso permessoAggiornato = permessoRepository.save(p);
    //Restituiamo il dto aggiornato
    return permessoMapper.toDTO(permessoAggiornato);
    }

    //SoftDelete
    public void rimuoviPermesso(Long id){
        Permesso p = permessoRepository.findById(id).orElseThrow(() -> new UserNotFoundException("Permesso con questo ID non trovato"));
        p.setDeleted(true);
        permessoRepository.save(p);
    }

    //Eliminazione fisica
    @Transactional 
    public void eliminaPermesso(Long id){
        //Cerco Permesso tramite ID
       Permesso p = permessoRepository.findById(id).orElseThrow(() -> new UserNotFoundException("Permesso con questo ID non trovato!"));
       //Recupero i Ruoli associati
       Set<Ruolo> ruoli = new HashSet<>(p.getRuoli());
       //Scollego i Ruoli dai Permessi
       for(Ruolo r: ruoli){
        r.getPermessi().remove(p);
       }
       //svuoto anche dal lato inverso
       p.getRuoli().clear();
       //Elimino il Permesso
       permessoRepository.delete(p);
    }

    public List<PermessoDTO> getPermessiAttivi(){
        List<Permesso> permessi = permessoRepository.findByAttivoTrueAndDeletedFalse();
        return permessoMapper.toDTOList(permessi);
    }



}
