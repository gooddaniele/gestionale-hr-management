package inbisStage.gestionale.service;

import java.util.List;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import inbisStage.gestionale.DTO.ModificaRuoloDTO;
import inbisStage.gestionale.DTO.ModificaUtenteDTO;
import inbisStage.gestionale.DTO.NuovaPasswordDTO;
import inbisStage.gestionale.DTO.UtenteDTO;
import inbisStage.gestionale.Mapper.TimbraturaMapper;
import inbisStage.gestionale.Mapper.UtenteMapper;
import inbisStage.gestionale.eccezioni.BadRequest;
import inbisStage.gestionale.eccezioni.UserNotFoundException;
import inbisStage.gestionale.model.Ruolo;
import inbisStage.gestionale.model.Timbratura;
import inbisStage.gestionale.model.Utente;
import inbisStage.gestionale.repository.RuoloRepository;
import inbisStage.gestionale.repository.TimbraturaRepository;
import inbisStage.gestionale.repository.UtenteRepository;
import jakarta.transaction.Transactional;

@Service 
public class UtenteService {
    private final UtenteMapper utenteMapper; 
    private final PasswordEncoder passwordEncoder;
    private final UtenteRepository utenteRepository; 
    private final RuoloRepository ruoloRepository;
    private final TimbraturaRepository timbraturaRepository;
    private final TimbraturaMapper timbraturaMapper; 
    
     
    public UtenteService(PasswordEncoder passwordEncoder, TimbraturaMapper timbraturaMapper, TimbraturaRepository timbraturaRepository, RuoloRepository ruoloRepository, UtenteMapper utenteMapper, UtenteRepository utenteRepository){
        this.utenteMapper = utenteMapper; 
        this.utenteRepository = utenteRepository; 
        this.ruoloRepository = ruoloRepository;
        this.timbraturaRepository = timbraturaRepository; 
        this.timbraturaMapper = timbraturaMapper; 
        this.passwordEncoder = passwordEncoder; 
         
    }

    public List<UtenteDTO> mostraAllDipendenti(){
        List<Utente> utenti = utenteRepository.findAll(); 
        if (utenti.isEmpty()){
            throw new UserNotFoundException("dipendenti non presenti nel database");
        }
         return utenteMapper.toDTOList(utenti);  
    }
    
    public List<UtenteDTO> mostraDipendentiByRuolo(Long id){
        List<Utente> utentiByRuolo = utenteRepository.findUtenteByRuoloId(id)
        .orElseThrow(()-> new UserNotFoundException ("non ci sono dipendenti con il ruolo di " + ruoloRepository.findById(id)
        .orElseThrow(()-> new UserNotFoundException("ruolo con id "+ id+" non presente nel database"))));
        return utenteMapper.toDTOList(utentiByRuolo);  
    }

    public UtenteDTO mostraSingoloDipendente(Long id){
        Utente utente = utenteRepository.findById(id).orElseThrow(()-> new UserNotFoundException("utente con id "+id+" non trovato")); 
        return utenteMapper.toDto(utente);
    }

    public boolean cambiaAttivitaUtente(Long id, boolean isAttivo) {
    Utente utente = utenteRepository.findById(id)
        .orElseThrow(() -> new UserNotFoundException(
            "utente con id " + id + " non trovato"
        ));
        utente.setAttivo(isAttivo);
      utenteRepository.save(utente);
     return isAttivo;
    }

    public boolean modificaRuoloUtente(Long id, ModificaRuoloDTO dto){
        //Recuperiamo l'utente
        Utente utente = utenteRepository.findById(id)
        .orElseThrow(()-> new UserNotFoundException("utente con id "+id+" non trovato"));
    //Verifichiamo che DTO e i suo ID siano presenti
    if(dto == null || dto.getId()==null){
        throw new BadRequest("ID del Ruolo non presente!");
    }
    //Recuperiamo il Ruolo
    Ruolo ruolo = ruoloRepository.findById(dto.getId()).orElseThrow(() -> new BadRequest("Ruolo con questo ID non trovato!"));
    //Settiamo il nuovo Ruolo al Utente
    utente.setRuolo(ruolo);
    //Salviamo la Modifica e restituiamo la conferma
    utenteRepository.save(utente);
    return true;
}

  public String cambiaPassword(Long idUtente, NuovaPasswordDTO nuovaPassword) {

    Utente utente = utenteRepository.findById(idUtente)
        .orElseThrow(() -> new UserNotFoundException(
            "Utente con id " + idUtente + " non trovato"
        ));

    // Verifichiamo che il DTO sia presente
    if (nuovaPassword == null) {
        throw new BadRequest("Dati per il cambio password mancanti!");
    }

    // Verifichiamo la password attuale
    if (!passwordEncoder.matches(
        nuovaPassword.getPasswordAttuale(),
        utente.getPassword()
    )) {
        throw new BadRequest("La password attuale non è corretta!");
    }

    // Verifichiamo la nuova password
    if (nuovaPassword.getNuovaPassword() == null ||
        nuovaPassword.getNuovaPassword().isBlank()) {
        throw new BadRequest("La nuova password è obbligatoria!");
    }

    // Codifichiamo e salviamo la nuova password
    utente.setPassword(
        passwordEncoder.encode(nuovaPassword.getNuovaPassword())
    );

    utenteRepository.save(utente);

    return "Password modificata con successo!";
}
    
    
    //SoftDelete
       public void rimuoviUtente(Long id){
        Utente utente = utenteRepository.findById(id)
        .orElseThrow(() -> new UserNotFoundException("Utente non trovato!"));
        utente.setDeleted(true);
        utenteRepository.save(utente);
       }

       //Eliminazione fisica
       @Transactional
       public void eliminaUtente(Long id) {
     Utente utente = utenteRepository.findById(id)
        .orElseThrow(() -> new UserNotFoundException("Utente non trovato!"));
        //vedimo se l'utete ha timbrature associate 
     if (utente.getTimbrature() != null && !utente.getTimbrature().isEmpty()) {
        //cerchiamo e scolleghiamo le timbrature(lato propritario set == null)
      for(Timbratura timbrature : utente.getTimbrature()){
          timbrature.setUtente(null);
      }
      //questo passaggio non è necessario perche abbiamo @Transactional Hibernate Jpa che gestische salvataggi e modifiche in automatico e perche Timbratura è un Entità gestita per se
      timbraturaRepository.saveAll(utente.getTimbrature());
    }
    //scolleghiamo dal Ruolo(lato proprietario basta un set == null) 
    utente.setRuolo(null);
    utenteRepository.delete(utente);
    }
    private Utente modificaNome(Utente u, ModificaUtenteDTO dto){
    u.setNome(dto.getNome());
    return u; 
    } 
    private Utente modificaCognome(Utente u, ModificaUtenteDTO dto){
        u.setCognome(dto.getCognome());
        return u;
    }
    private Utente modificaEmail(Utente u, ModificaUtenteDTO dto){
        u.setEmail(dto.getEmail());
        return u; 
    }
    
    @Transactional 
    public String modificaUtente(ModificaUtenteDTO dto){
        //Controllo il DTO
        if(dto == null){
            throw new BadRequest("Dati di Modifica mancanti!");
        }
        //Cerco L'Utente tramite ID
        Utente utente = utenteRepository.findById(dto.getId()).orElseThrow(() -> new UserNotFoundException("Utente con questo ID non trovato!"));
        //Modifico i campi se presenti
        String risultatoModificaNome = "nome non modificato"; 
        if(dto.getNome() != null && !dto.getNome().equals(utente.getNome())){
           utente = modificaNome(utente, dto);
           risultatoModificaNome = "nome modificato con successo";
        }
        String risultatoModificaCognome = "cognome non modificato";
        if(dto.getCognome() != null && !dto.getCognome().equals(utente.getCognome())){
        utente = modificaCognome(utente, dto);
        risultatoModificaCognome = "cognome modificato con successo";
        }
        //Con l'email va fatto anche il controllo che non sia già in utilizzo
        String risultatoModificaEmail = "email non modificata"; 
        if(dto.getEmail() != null && !dto.getEmail().equals(utente.getEmail())){
            if(utenteRepository.existsByEmailAndIdNot(dto.getEmail(), dto.getId())){
                throw new BadRequest("Email già in utilizzo!");
            }
            utente = modificaEmail(utente, dto);
            risultatoModificaEmail = "email modificata con successo";
        }
        //salvo e restituisco DTO
        utenteRepository.save(utente);
        return risultatoModificaNome + ", "+risultatoModificaCognome+", "+risultatoModificaEmail;
    }
    

    public List<UtenteDTO> getUtentiAttivi(){
        List<Utente> utenti = utenteRepository.findByAttivoTrueAndDeletedFalse();
        return utenteMapper.toDTOList(utenti); 
    }

 public Utente getUtenteEntity(Long id){
    Utente u = utenteRepository.findWithRuoloAndPermessiById(id)
        .orElseThrow(() -> new UserNotFoundException("utente non trovato"));
    return u;
}
}
   

