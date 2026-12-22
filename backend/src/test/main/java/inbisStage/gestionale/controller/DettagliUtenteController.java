package inbisStage.gestionale.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import inbisStage.gestionale.DTO.DettagliUtenteDTO;
import inbisStage.gestionale.DTO.UtenteDTO;
import inbisStage.gestionale.service.DettagliUtenteService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import inbisStage.gestionale.DTO.FotoProfiloDTO;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;

@SecurityScheme(
    name = "bearerAuth",
    type = SecuritySchemeType.HTTP,
    scheme = "bearer",
    bearerFormat = "JWT"
)
@SecurityRequirement(name = "bearerAuth")
@RestController 
@RequestMapping ("/api/dettagliUtente")
public class DettagliUtenteController {
    private final DettagliUtenteService dettagliUtenteService; 
    public DettagliUtenteController(DettagliUtenteService dettagliUtenteService){
    this.dettagliUtenteService = dettagliUtenteService; 
    }
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')") 
    @GetMapping("/dettagliutente/{id}")
    public DettagliUtenteDTO getDettagliUtenteByUtente(@PathVariable Long id) {
        System.out.println("id dal controller: "+ id);
        return dettagliUtenteService.getDettagliUtenteByUtente(id);
    }
    
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')") 
    @GetMapping("/dipendentiinferie")
    public List<UtenteDTO> getDipendentiInFerieList() {
        return dettagliUtenteService.mostraDipendentiInFerie();
    }
    

    @GetMapping("/miei-dettagli")
    public DettagliUtenteDTO getMieiDettagli() {
    return dettagliUtenteService.getMieiDettagli();
    }

    @PostMapping("/mia-foto")
    public FotoProfiloDTO salvaMiaFoto(@RequestBody FotoProfiloDTO fotoDTO) {
    return dettagliUtenteService.salvaMiaFoto(fotoDTO.getFotoProfilo());
    }

    @GetMapping("/mia-foto")
    public FotoProfiloDTO getMiaFoto() {
    return dettagliUtenteService.getMiaFoto();
    }

}