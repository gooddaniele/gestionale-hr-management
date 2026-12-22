package inbisStage.gestionale.service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import inbisStage.gestionale.DTO.ModificaTimbraturaDTO;
import inbisStage.gestionale.DTO.OreGiornaliereDTO;
import inbisStage.gestionale.DTO.PresenzaGiornalieraDTO;
import inbisStage.gestionale.DTO.TimbraturaDTO;
import inbisStage.gestionale.DTO.TimbraturaVisualDTO;
import inbisStage.gestionale.DTO.UtenteDTO;
import inbisStage.gestionale.Mapper.TimbraturaMapper;
import inbisStage.gestionale.Mapper.UtenteMapper;
import inbisStage.gestionale.eccezioni.BadRequest;
import inbisStage.gestionale.eccezioni.UserNotFoundException;
import inbisStage.gestionale.model.Timbratura;
import inbisStage.gestionale.model.TipoTimbratura;
import inbisStage.gestionale.model.Utente;
import inbisStage.gestionale.repository.TimbraturaRepository;
import inbisStage.gestionale.repository.UtenteRepository;
import jakarta.transaction.Transactional;
@Service 
public class TimbraturaService {

    private final TimbraturaRepository timbraturaRepository; 
    private final UtenteRepository utenteRepository;
    private final TimbraturaMapper timbraturaMapper; 
    private final UtenteMapper utenteMapper;
    private final AuthService authService;
    
    public TimbraturaService(TimbraturaMapper timbraturaMapper, UtenteRepository utenteRepository, TimbraturaRepository timbraturaRepository, UtenteMapper utenteMapper, AuthService authService){
        this.timbraturaRepository = timbraturaRepository;
        this.utenteRepository = utenteRepository;
        this.timbraturaMapper = timbraturaMapper;
        this.utenteMapper = utenteMapper;
        this.authService = authService;
    } 

    @Transactional 
    public String doTimbratura(TimbraturaDTO dto){
        //ricuperiamo l'id dell'utente gia autenticato
        Utente utente = authService.getUtenteAutenticato();
        // Convertiamo il tipo ricevuto dal DTO da String a TipoTimbratura.
        // toUpperCase() permette di gestire anche valori scritti in minuscolo.
        TipoTimbratura tipoRichiesto = TipoTimbratura.valueOf(dto.getTipo().trim().toUpperCase());
        //recuperiamo la data di oggi
        LocalDate oggi = LocalDate.now();
        //recuperiamo le timbrature effetuate in giornata dal utente usando filter
        Optional<List<Timbratura>> risultato = timbraturaRepository.findByUtenteId(utente.getId());
        List<Timbratura> timbratureOptional = risultato.orElse(Collections.emptyList());
        List<Timbratura> timbrature = timbratureOptional.stream()
                        .filter(t -> t.getData().equals(oggi))
                        .toList();
        //Poi contiamo quant timbrature sono state effetuate oggi
        int numeroTimbrature = timbrature.size();
        //Blocchiamo il massimo di 4 timbrature al giorno 2 entrata ue uscita
        if(numeroTimbrature >= 4){
            throw new BadRequest("Hai gia raggiunto il massimo di 4 Timbrature al Giorno!");
        } 
        //Se non esistono Timbrature ancora quel Giorno la prima dve essere un Entrata               
        if(numeroTimbrature == 0){
            //Controllo che la prima Timbratura sia un ENTRATA
            if(tipoRichiesto != TipoTimbratura.ENTRATA){
                throw new BadRequest("La prima Timbratura eve essere un'ENTRATA!");
            }
        } else {
            //Recupera ultima Timbratura effetuata e il tipo
            Optional<Timbratura> ultimaTimbratura = timbraturaRepository.findFirstByUtenteIdAndDataOrderByOraDesc(utente.getId(), oggi);  
            TipoTimbratura ultimoTipo = ultimaTimbratura.get().getTipo();
            //Se l'ultima Timbratura è un entrata quella dopo deve essere un uscita
            if(ultimoTipo == TipoTimbratura.ENTRATA && tipoRichiesto != TipoTimbratura.USCITA){
                throw new BadRequest("Devi effetuare un USCITA!");
            }
            if(ultimoTipo == TipoTimbratura.USCITA && tipoRichiesto != TipoTimbratura.ENTRATA){
                throw new BadRequest("Devi effetuare un ENTRATA!");
            }
         }
         //Convertiamo il DTO in entità e associamo l'utente che sta timbrando
        Timbratura t = timbraturaMapper.toEntity(dto, utente); 
        //salviamo restituiamo il messaggio
    timbraturaRepository.save(t);
    return "timbratura effettuata!";
 }

 //metodo per vedere le timbrature del giorno
    @Transactional 
    public List<TimbraturaVisualDTO> timbratureDelGiorno(LocalDate g){
    List<Timbratura> t = timbraturaRepository.findByData(g)
    .orElseThrow(()-> new UserNotFoundException("timbrature del giorno "+g+" non trovate"));     
    return timbraturaMapper.toVisualListDTO(t);
}  

    @Transactional 
    public List<TimbraturaVisualDTO> mostraTimbratureDipendente(Long id){ 
      List<Timbratura> t = timbraturaRepository.findByUtenteId(id)
        .orElseThrow(()-> new UserNotFoundException("timbrature non trovate"));
    return timbraturaMapper.toVisualListDTO(t);
}

    public List<TimbraturaVisualDTO> getTutteTimbrature(){
        List<Timbratura> timbrature = timbraturaRepository.findAll();
        return timbraturaMapper.toVisualListDTO(timbrature);
    }

    @Transactional 
    public List<TimbraturaVisualDTO> mostraTimbratureDipendentePeriodo(Long id, LocalDate dataInizio, LocalDate dataFine){
      //Recupera Utente autenticato
      Utente autenticato = authService.getUtenteAutenticato();
      //Se l'utente risuta essere employee utilizziamo il suo id, altrimenti manteniamo l'id del frontend richiesto
      Long idUtente = autenticato.getRuolo().getNome().equals("EMPLOYEE") ? autenticato.getId() : id;
      //Verifichiamo che l'utente esiste
      utenteRepository.findById(idUtente).orElseThrow(() -> new UserNotFoundException("Utente con questo ID non trovato"));
      //Controllo delle data: che la iniziale non sia dopo la data finale
      if(dataInizio.isAfter(dataFine)){
        throw new BadRequest("La Data iniziale non può superare quella finale!");
      }
      //Recupero delle timbrature nel intervallo indicato
      List<Timbratura> timbrature = timbraturaRepository.findByUtenteIdAndDataBetween(idUtente, dataInizio, dataFine);
      //Restituiamo convertiti in DTO
      return timbraturaMapper.toVisualListDTO(timbrature);
    }

    @Transactional 
    public TimbraturaVisualDTO modificaTimbratura(Long id, ModificaTimbraturaDTO dto){
        //Recuperiamo la timbratura tramite Id ed è gia associata al dipendente
        Timbratura t = timbraturaRepository.findById(id).orElseThrow(() -> new BadRequest("Timbratura non trovata!"));
        //Controllo del DTO
        if(dto == null){
            throw new BadRequest("Dati della modifica mancanti!");
        }
        //aggiorniamo la data della timbratura se diversa se no manteniamo la data precedente
        if(dto.getData() != null){
            t.setData(dto.getData());
        }
        //aggiorna l'ora se diversa se no mantieni quella precedente
        if(dto.getOra() != null){
            t.setOra(dto.getOra());
        }
        //aggiorna il Tipo se diverso se no mantieni quello precedente
        if(dto.getTipo() != null){
            t.setTipo(dto.getTipo());
        }
        //salva e restituisci DTO
        Timbratura newTimbratura = timbraturaRepository.save(t);
        return timbraturaMapper.toVisualDTO(newTimbratura);
    }
    
    //SoftDelete
    public void rimuoviTimbratura(Long id){
        Timbratura t = timbraturaRepository.findById(id).orElseThrow(() -> new UserNotFoundException("Timbratura con questo ID non trovata!"));
        t.setDeleted(true);
        timbraturaRepository.save(t);
    }

    //Eliminazione fisica
    public void eliminaTimbratura(Long id){
        Timbratura t = timbraturaRepository.findById(id).orElseThrow(() -> new UserNotFoundException("Timbratura con questo ID non trovata!"));
        timbraturaRepository.delete(t);
    }

    // Recupera i dipendenti attualmente presenti con l'orario della prima entrata
    @Transactional
    public List<PresenzaGiornalieraDTO> mostraPresenti() {
    return riepilogoPresenzeDelGiorno(LocalDate.now());
    }

    public List<UtenteDTO> mostraAssenti(){
       List<Utente> utenti = utenteRepository.findByAttivoTrueAndDeletedFalse();
       LocalDate oggi = LocalDate.now();
       List<UtenteDTO> assenti = new ArrayList<>();
       for(Utente utente: utenti){
        Optional<Timbratura> ultimaTimbratura = timbraturaRepository.findFirstByUtenteIdAndDataOrderByOraDesc(utente.getId(), oggi);
        //Qui facciamo l'inverso del metodo presenti()
        if(ultimaTimbratura.isEmpty() || ultimaTimbratura.get().getTipo() == TipoTimbratura.USCITA){
            assenti.add(utenteMapper.toDto(utente));
        }
       }
       return assenti;
    }

    @Transactional 
    public List<PresenzaGiornalieraDTO> riepilogoPresenzeDelGiorno(LocalDate data){
    //controllo della data
    if(data == null){
        throw new BadRequest("La Data è obbligatoria");
    }
    //Recuperiamo tutti gli utenti attivi
    List<Utente> utenti = utenteRepository.findByAttivoTrueAndDeletedFalse();
    //creiamo una lista che che conterrà il ripilogo delle presenze
    List<PresenzaGiornalieraDTO> riepilogo = new ArrayList<>();
    //scorriamo la lista dei dipendenti presenti
    for(Utente u: utenti){
        //recuperiamo le timbrature del dipendente
        List<Timbratura> timbrature = timbraturaRepository.findByUtenteId(u.getId()).orElse(Collections.emptyList());
        //creiamo una lista solo delle timbrature della data selezionata
        List<Timbratura> timbratureGiornaliere = new ArrayList<>();
        //scorriamo la lista con tutte le timbrature aggingendo le timbrature del giorno nella nuova lista
        for(Timbratura t: timbrature){
            //soltanto le timbrature della data indicata e non eliminate logicamente
            if(t.getData().equals(data) && !t.isDeleted()){
                timbratureGiornaliere.add(t);
            }
        }
        //se non ci sono timbrature passiamo al prossimo dipendente
        if(timbratureGiornaliere.isEmpty()){
            continue;
        }
        //ordiniamo le timbrature dalla piu vecchia alla piu recente
        timbratureGiornaliere.sort(Comparator.comparing((Timbratura t)->t.getOra()));
        //recuperiamo l'ultima timbratura della giornata
        Timbratura ultimaTimbratura = timbratureGiornaliere.get(timbratureGiornaliere.size() - 1);
        //consideriamo solo i dipendenti con l'ultima timbratura di tipo entrata
        if(ultimaTimbratura.getTipo() != TipoTimbratura.ENTRATA){
            continue;
        }
        //inizzializiamo le varibili per l'orario
        LocalTime primaEntrata = null;
        LocalTime ultimaUscita = null;
        //recuperiamo la prima entrata e l'ultim uscita registrata dalla lista delle timbrature del giorno
        for(Timbratura t: timbratureGiornaliere){
        if (t.getTipo() == TipoTimbratura.ENTRATA && primaEntrata == null) {
                primaEntrata = t.getOra();
            }
        if (t.getTipo() == TipoTimbratura.USCITA) {
                ultimaUscita = t.getOra();
            }    
        }
        //calcoliamo le ore lavorate con il metodo gia esistente
        OreGiornaliereDTO ore = calcoloOreLavorate(u.getId(), data);
        //creiamo il PresenzeGiornaliereDTO da mostrare al client
        PresenzaGiornalieraDTO presenza = new PresenzaGiornalieraDTO(
                u.getId(),
                u.getNome(),
                u.getCognome(),
                primaEntrata,
                ultimaUscita,
                ore.getMinutiTotali(),
                ore.getOreFormattate());
        //Aggiungiamo il risultato alla lista riepilogo e restituiamo la lista
        riepilogo.add(presenza);       
    }
    return riepilogo;
    }
    
    @Transactional 
    public OreGiornaliereDTO calcoloOreLavorate(Long id, LocalDate data){
        //Recuperiamo utente autenticato, stessa logica del metodo mostraTimbraturePeroodo()
        Utente autenticato = authService.getUtenteAutenticato();
        Long idUtente = autenticato.getRuolo().getNome().equals("EMPLOYEE") ? autenticato.getId() : id;
        utenteRepository.findById(idUtente).orElseThrow(() -> new UserNotFoundException("Utente con questo ID non trovato"));
        //Recuperiamo tutte le timbrature effetuate dal dipendenete
        List<Timbratura> timbrature = timbraturaRepository.findByUtenteId(idUtente)
                         //questo serve perche è un metoo optional
                        .orElse(Collections.emptyList());
        //ordiniamo le timbrature prima di fare il calcolo
        timbrature.sort(Comparator.comparing((Timbratura t)->t.getOra()));                
        //creiamo variabile che memorizza l'orario di entrata e all'inizio non contiene nessuna ora cieè null
        LocalTime entrata = null;
        //creiamo anche un contatore che aumenta contando i minutiLavorati
        long minutiLavorati = 0;
        //Poi scorriamo tutte le timbrature del dipendente trovate
        for(Timbratura t: timbrature){
            //consieriamo solo le timbrature della data richiesta e se non sono registrate come deleted
            if(t.getData().equals(data) && !t.isDeleted()){
               //se è un Entrata memorizziamo l'orario
               if(t.getTipo() == TipoTimbratura.ENTRATA){
                entrata = t.getOra();
            //se è un Uscita e abbiamo già memorizzato un entrata calcoliamo i minuti trascorsi tra le due
               } else if (t.getTipo() == TipoTimbratura.USCITA && entrata != null){
                //aggiungi i minuti lavorati al totale
                minutiLavorati += Duration.between(entrata, t.getOra()).toMinutes();
                //poi azzeriamo l'entrata per poter calcolare la prossima sessione
                entrata = null;
               }
             }
         }
         //Se esiste un entrata senza uscita della ata di oggi
         if(entrata != null && data.equals(LocalDate.now())){
            minutiLavorati += Duration.between(entrata, LocalTime.now()).toMinutes();
         }
         //Convertiamo i minuti totali in ore intere
         long ore = minutiLavorati / 60;
         //calcoliamo i minuti rimanenti dopo aver tolto le ore intere
         long minuti = minutiLavorati % 60;
         //Creiamo una Stringa in formato HH:mm (esempio=> 8:30)
         String formato = String.format("%02d:%02d", ore, minuti);
         //Restituiamo sia il totale in minutiTotali che in Format
         return new OreGiornaliereDTO(data, minutiLavorati, formato);
    }

    @Transactional 
    public List<OreGiornaliereDTO> calcolaOreLavoratePeriodo(Long id, LocalDate dataInizio, LocalDate dataFine){
        //Recuperiamo Utente autenticato stessa logica di sopra
        Utente autenticato = authService.getUtenteAutenticato();
        Long idUtente = autenticato.getRuolo().getNome().equals("EMPLOYEE") ? autenticato.getId() : id;
        utenteRepository.findById(idUtente).orElseThrow(() -> new UserNotFoundException("Utente con questo ID non trovato!"));
        //Controlliamo che la data di inizio non supera quella finale
        if(dataInizio.isAfter(dataFine)){
            throw new BadRequest("La Data iniziale non puo essere successiva a quella finale!");
        }
        //Recuperiamo le timbrature
        List<Timbratura> timbrature = timbraturaRepository.findByUtenteIdAndDataBetween(idUtente, dataInizio, dataFine);
        //Ordiniamo le Timbrature per Data successivamente per ora
        timbrature.sort(Comparator.comparing((Timbratura t)-> t.getData()).thenComparing((Timbratura t)-> t.getOra()));
        //Creiamo una lista per contenere il riepilogo delle singole giornate
        List <OreGiornaliereDTO> dettaglioGiornaliero = new ArrayList<>();
        //Scorriamo tutti i giorno compresi dalla data iniziale alla fine
        for(LocalDate giorno = dataInizio;
            !giorno.isAfter(dataFine);
            giorno = giorno.plusDays(1)){
            //Calcola i minuti lavorati nella giornata corrente salvando in una variabile
            long minutiGiornalieri = calcolaMinutiGiornata(timbrature, giorno);
            //Converti i minuti giornalieri in ore intere
            long ore = minutiGiornalieri / 60;
            //Calcola i minuti rimanenti
            long minuti = minutiGiornalieri % 60;
            //Creiamo il formato leggibile
            String formato = String.format("%02d:%02d", ore, minuti);
            //Convertiamo a creiamo un DTO in formato leggibile
            OreGiornaliereDTO dettaglio = new OreGiornaliereDTO(giorno, minutiGiornalieri, formato);
            //Aggiungiamo il ettaglio ella giornata alla lista
            dettaglioGiornaliero.add(dettaglio);
            }
            //Restituiamo la lista con tutti i dettagli delle giornate lavorative
            return dettaglioGiornaliero;
    }

    //Metodo di supporto per il metodo calcolaPeridod
    @Transactional 
    public long calcolaMinutiGiornata(List<Timbratura> timbrature, LocalDate data){
        //Memorizziamo orario di entrata in una variabile
        LocalTime entrata = null;
        //Contatore che contiene i minuti accumulati 
        long minutiLavorati = 0;
        //ordiniamo la lista
        timbrature.sort(Comparator
            .comparing((Timbratura t)->t.getData())
            .thenComparing((Timbratura t)->t.getOra()));
        //Scorriamo la lista i timbrature
        for(Timbratura t: timbrature){
            //prendiamo soltanto timbrature richieste e non cancellate logicamente
            if(t.getData().equals(data) && !t.isDeleted()){
               //memorizziamo l'orario dell'entrata se la troviamo
               if(t.getTipo() == TipoTimbratura.ENTRATA){
                entrata = t.getOra();
              //se troviamo un uscita dopo un entrata calcoliamo la durata
              } else if(t.getTipo() == TipoTimbratura.USCITA && entrata != null){
                //aggiungiamo i minuti totali al contatore
                minutiLavorati += Duration.between(entrata, t.getOra()).toMinutes(); 
                //Azzeriamo l'entrata per la prossima sessione
                entrata = null;
              }
            }
        }
        //restituiamo il totale minuti
        return minutiLavorati;
    }

}

