package com.gestionale.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gestionale.DTO.LoginDTO;
import com.gestionale.DTO.RegistrazioneDTO;
import com.gestionale.DTO.TokenResponse;
import com.gestionale.DTO.UtenteDTO;
import com.gestionale.Mapper.UtenteMapper;
import com.gestionale.model.Utente;
import com.gestionale.service.AuthService;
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
