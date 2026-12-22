package inbisStage.gestionale.service;

import java.util.Optional;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import inbisStage.gestionale.DTO.LoginDTO;
import inbisStage.gestionale.DTO.RegistrazioneDTO;
import inbisStage.gestionale.DTO.TokenResponse;
import inbisStage.gestionale.DTO.UtenteDTO;
import inbisStage.gestionale.Mapper.UtenteMapper;
import inbisStage.gestionale.eccezioni.BadRequest;
import inbisStage.gestionale.eccezioni.UserNotFoundException;
import inbisStage.gestionale.eccezioni.UtenteNonAutenticatoException;
import inbisStage.gestionale.model.Ruolo;
import inbisStage.gestionale.model.Utente;
import inbisStage.gestionale.repository.RuoloRepository;
import inbisStage.gestionale.repository.UtenteRepository;
import inbisStage.gestionale.security.JwtService;
import inbisStage.gestionale.security.UtentePrincipal;


@Service 
public class AuthService {
    private final UtenteRepository utenteRepository;
    private final PasswordEncoder passwordEncoder;
    private final UtenteMapper utenteMapper;
    private final RuoloRepository ruoloRepository;
    private final JwtService jwtService;

    public AuthService(JwtService jwtService, UtenteRepository utenteRepository, PasswordEncoder passwordEncoder, UtenteMapper utenteMapper, RuoloRepository ruoloRepository) {
        this.utenteRepository = utenteRepository;
        this.passwordEncoder = passwordEncoder;
        this.utenteMapper = utenteMapper;
        this.ruoloRepository = ruoloRepository;
        this.jwtService = jwtService;  
    }
     @Transactional
    public TokenResponse login(LoginDTO loginDTO) {
        Optional<Utente> utente = utenteRepository.findByEmail(loginDTO.getEmail());
        if(utente.isEmpty()) {
           throw new UserNotFoundException(
            "Utente non trovato"
           );
         }
        Utente utenteTrovato = utente.get();
        if(!passwordEncoder.matches(loginDTO.getPassword(), utenteTrovato.getPassword())){
            throw new BadRequest(
                "Credenziali non valide"
            );
      
        }
        if(!utenteTrovato.isAttivo()){
            throw new BadRequest(
                "Utente non attivo"
            );
        }
          UtentePrincipal user = new UtentePrincipal(utenteTrovato.getId(),utenteTrovato.getEmail(), utenteTrovato.getRuolo().getId());
                 String token = jwtService.generateToken(user);
                 TokenResponse dto = new TokenResponse(token);
                 return dto;  
    }

     public UtenteDTO creaUtente(RegistrazioneDTO dto) {
        //controllo se l'email esiste gia
        if(utenteRepository.findByEmail(dto.getEmail()).isPresent()) {
               throw new BadRequest("Email già registrata");
        }
        //recupare il ruolo da ruoloRepository
        Ruolo ruolo = ruoloRepository.findByNome("EMPLOYEE")
        .orElseThrow(() -> new RuntimeException(
            "Ruolo non trovato"));
         //creo il nuovo utente
         Utente utente = new Utente();
         utente.setNome(dto.getNome());
         utente.setCognome(dto.getCognome());
         utente.setEmail(dto.getEmail());
         //Cifro la password con passwrodEncoder
         utente.setPassword(passwordEncoder.encode(dto.getPassword()));
         //Imposto il ruolo predefinito che abbiamo recuperato sopra e imposto l'attivazione del account
         utente.setRuolo(ruolo);
         utente.setAttivo(true); 
         //Salvo l'utente nel database
         Utente utenteSalvato = utenteRepository.save(utente);
         //Restituisco il DTO senza Password tramite mapper
        return utenteMapper.toDto(utenteSalvato);
    }

    public Utente getUtenteAutenticato() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if(authentication == null || !authentication.isAuthenticated() || !(authentication.getPrincipal() instanceof UtentePrincipal)){
            throw new UtenteNonAutenticatoException("Sessione scaduta o Utente non autenticato");
        }
        UtentePrincipal principal = (UtentePrincipal) authentication.getPrincipal();
        return utenteRepository.findById(principal.getIdUtente()).orElseThrow(() -> new UserNotFoundException("Utente non trovato"));
    }
}
