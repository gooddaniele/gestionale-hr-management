package inbisStage.gestionale.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import inbisStage.gestionale.DTO.LoginDTO;
import inbisStage.gestionale.DTO.RegistrazioneDTO;
import inbisStage.gestionale.DTO.TokenResponse;
import inbisStage.gestionale.DTO.UtenteDTO;
import inbisStage.gestionale.Mapper.UtenteMapper;
import inbisStage.gestionale.model.Utente;
import inbisStage.gestionale.service.AuthService;
import jakarta.validation.Valid;


@RestController 
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final UtenteMapper utenteMapper; 

    public AuthController(AuthService authService, UtenteMapper utenteMapper) {
        this.authService = authService;
        this.utenteMapper = utenteMapper;
    }
    @PostMapping("/login") 
    public TokenResponse login(@RequestBody LoginDTO loginDTO) {
        return authService.login(loginDTO);
    }
      @PostMapping("/registrazione")
    public UtenteDTO creaUtente(@RequestBody @Valid RegistrazioneDTO dto) {
        return authService.creaUtente(dto);
    }
    
    @GetMapping("/me")
    public UtenteDTO getUtenteAutenticato() {
    Utente utente = authService.getUtenteAutenticato();
    return utenteMapper.toDto(utente);
}
}
