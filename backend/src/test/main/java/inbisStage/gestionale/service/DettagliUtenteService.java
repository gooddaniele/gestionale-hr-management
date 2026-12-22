package inbisStage.gestionale.service;
import inbisStage.gestionale.DTO.FotoProfiloDTO;

import java.util.List;

import org.springframework.stereotype.Service;
import inbisStage.gestionale.model.Utente;
import inbisStage.gestionale.DTO.DettagliUtenteDTO;
import inbisStage.gestionale.DTO.UtenteDTO;
import inbisStage.gestionale.Mapper.DettagliUtenteMapper;
import inbisStage.gestionale.Mapper.UtenteMapper;
import inbisStage.gestionale.eccezioni.UserNotFoundException;
import inbisStage.gestionale.model.DettagliUtente;
import inbisStage.gestionale.repository.DettagliUtenteRepository;
import java.util.Base64;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import javax.imageio.ImageIO;

@Service 
public class DettagliUtenteService {
    private final DettagliUtenteRepository dettagliUtenteRepository;
    private final DettagliUtenteMapper dettagliUtenteMapper;
    private final UtenteMapper utenteMapper; 
    private final AuthService authService;
    private static final int MAX_FOTO_BASE64_LENGTH = 273068;

public DettagliUtenteService(UtenteMapper utenteMapper, DettagliUtenteRepository dettagliUtenteRepository, DettagliUtenteMapper dettagliUtenteMapper, AuthService authService){
        this.dettagliUtenteRepository = dettagliUtenteRepository; 
        this.dettagliUtenteMapper = dettagliUtenteMapper;
        this.authService = authService; 
        this.utenteMapper = utenteMapper;  
    }

    public DettagliUtenteDTO getDettagliUtenteByUtente(Long utenteId){
    DettagliUtente det =  dettagliUtenteRepository.findByUtenteId(utenteId).orElseThrow(()-> new UserNotFoundException("utente con id "+utenteId+" non trovato")); 
    return dettagliUtenteMapper.toDto(det); 
    }

    public DettagliUtenteDTO getMieiDettagli() {
        Utente utente = authService.getUtenteAutenticato();
        return getDettagliUtenteByUtente(utente.getId());
    }
    /**
 * Salva la foto profilo dell'utente attualmente autenticato.
 * La foto viene ricevuta in formato Base64 e memorizzata
 * nell'entità DettagliUtente.
 *
 * @param fotoProfilo stringa Base64 che rappresenta la foto
 * @return DTO contenente la foto appena salvata
 */
public FotoProfiloDTO salvaMiaFoto(String fotoProfilo) {
    // Verifica che la foto sia presente e non sia vuota
    if (fotoProfilo == null || fotoProfilo.isBlank()) {
        throw new IllegalArgumentException("La foto non può essere vuota");
    }
    //usiamo il metodo che controlla la validaditita della grandezza nel controllo in questo metodo
    validaFotoProfilo(fotoProfilo);
    // Recupera l'utente attualmente autenticato tramite il JWT
    Utente utente = authService.getUtenteAutenticato();
    // Cerca i dettagli associati all'utente autenticato
    // Se non esistono, viene sollevata un'eccezione
    DettagliUtente dettagli = dettagliUtenteRepository
            .findByUtenteId(utente.getId())
            .orElseThrow(() -> new UserNotFoundException("Dettagli utente non trovati"));
    // Imposta la nuova foto nei dettagli dell'utente, salva e restuisce un dto
    dettagli.setFotoProfilo(fotoProfilo);
    dettagliUtenteRepository.save(dettagli);
    return new FotoProfiloDTO(fotoProfilo);
    }

    /**
 * Recupera la foto profilo dell'utente attualmente autenticato.
 *
 * @return DTO contenente la foto in formato Base64
 */
public FotoProfiloDTO getMiaFoto() {
   // Recupera l'utente attualmente autenticato tramite il JWT
    Utente utente = authService.getUtenteAutenticato();
    // Cerca i dettagli associati all'utente autenticato
    // Se non esistono, viene sollevata un'eccezione
    DettagliUtente dettagli = dettagliUtenteRepository
            .findByUtenteId(utente.getId())
            .orElseThrow(() -> new UserNotFoundException("Dettagli utente non trovati"));
    // Restituisce la foto attraverso il DTO
    return new FotoProfiloDTO(dettagli.getFotoProfilo());
    }
/**
 * Verifica che la stringa Base64 rappresenti un'immagine JPEG valida
 * e che non superi la dimensione massima consentita.
 *
 * @param fotoProfilo stringa Base64 da verificare
 */
private void validaFotoProfilo(String fotoProfilo) {

    try {
        // Decodifica la stringa Base64 nei dati binari originali
        byte[] immagine = Base64.getDecoder().decode(fotoProfilo);

        // Verifica il peso effettivo dell'immagine: massimo 200 KB
        if (immagine.length > 200 * 1024) {
            throw new IllegalArgumentException("La foto supera il limite di 200 KB");
        }

        // Verifica che i dati inizino con la firma di un'immagine JPEG
        if (immagine.length < 3
                || (immagine[0] & 0xFF) != 0xFF
                || (immagine[1] & 0xFF) != 0xD8
                || (immagine[2] & 0xFF) != 0xFF) {
            throw new IllegalArgumentException("Il file deve essere un'immagine JPEG");
        }

        // Prova a decodificare l'immagine per verificarne l'effettiva validità
        try (ByteArrayInputStream input = new ByteArrayInputStream(immagine)) {

            if (ImageIO.read(input) == null) {
                throw new IllegalArgumentException("Immagine JPEG non valida");
            }
        }

    } catch (IllegalArgumentException e) {
        throw e;
    } catch (IOException e) {
        throw new IllegalArgumentException("Impossibile leggere l'immagine");
    }
}

public List<UtenteDTO> mostraDipendentiInFerie(){
    List<Utente> list = dettagliUtenteRepository.findAll().stream().filter(d -> d.isFerie() == true) .peek(d -> System.out.println(
            "====UTENTE: " + d.getUtente().getEmail() +
            "===== | FERIE: " + d.isFerie()
        )).map(d -> d.getUtente()).toList();
     System.out.println("=====LISTA FILTRATA:==== " + list.size());
    return utenteMapper.toDTOList(list);
}
}
