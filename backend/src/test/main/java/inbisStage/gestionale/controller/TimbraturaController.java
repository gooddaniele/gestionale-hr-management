package inbisStage.gestionale.controller;

import inbisStage.gestionale.service.AuthService;
import inbisStage.gestionale.service.TimbraturaService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import inbisStage.gestionale.DTO.ModificaTimbraturaDTO;
import inbisStage.gestionale.DTO.OreGiornaliereDTO;
import inbisStage.gestionale.DTO.PresenzaGiornalieraDTO;
import inbisStage.gestionale.DTO.TimbraturaDTO;
import inbisStage.gestionale.DTO.TimbraturaVisualDTO;
import inbisStage.gestionale.DTO.UtenteDTO;
import inbisStage.gestionale.model.Utente;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import java.time.LocalDate;
import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;

@SecurityScheme(
    name = "bearerAuth",
    type = SecuritySchemeType.HTTP,
    scheme = "bearer",
    bearerFormat = "JWT"
)
@SecurityRequirement(name = "bearerAuth")
@RestController 
@RequestMapping ("/api/timbratura")
public class TimbraturaController {
private final TimbraturaService timbraturaService;
private final AuthService authService;

    TimbraturaController(TimbraturaService timbraturaService, AuthService authService) {
        this.timbraturaService = timbraturaService;
        this.authService = authService;
    }


@PostMapping("/timbra")
public String timbra(@RequestBody TimbraturaDTO dto) {
    return timbraturaService.doTimbratura(dto);
}

@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')") 
@GetMapping("/timbratureDelGiorno/{giorno}")
public List<TimbraturaVisualDTO> timbratureXgiorno(@PathVariable LocalDate giorno) {
    return timbraturaService.timbratureDelGiorno(giorno);
}

@GetMapping("/mostraTimbratureDipendente")
public List<TimbraturaVisualDTO> mostraTimbratureDipendente() {
    Utente autenticato = authService.getUtenteAutenticato();
    return timbraturaService.mostraTimbratureDipendente(autenticato.getId());
}

@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')") 
@GetMapping("/list")
public List<TimbraturaVisualDTO> getTimbrature(){
    return timbraturaService.getTutteTimbrature();
}

@GetMapping("/periodo/{id}")
public List<TimbraturaVisualDTO> getTimbraturePeriodo(
    @PathVariable Long id, 
    @RequestParam LocalDate dataInizio, 
    @RequestParam LocalDate dataFine){
        return timbraturaService.mostraTimbratureDipendentePeriodo(id, dataInizio, dataFine);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')") 
    @PatchMapping("/{id}")
    public TimbraturaVisualDTO updateTimbratura(@PathVariable Long id, @RequestBody ModificaTimbraturaDTO dto){
        return timbraturaService.modificaTimbratura(id, dto);
    } 

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')") 
    @DeleteMapping("/rimuovi/{id}")
    public void removeTimbratura(@PathVariable Long id){
        timbraturaService.rimuoviTimbratura(id);
    }

    @PreAuthorize("hasRole('ADMIN')") 
    @DeleteMapping("/{id}")
    public void deleteTimbratura(@PathVariable Long id){
        timbraturaService.eliminaTimbratura(id);
    } 
    
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')") 
    @GetMapping("/presenti") 
    public List<PresenzaGiornalieraDTO> presenti(){
        return timbraturaService.mostraPresenti();
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')") 
    @GetMapping("/assenti") 
    public List<UtenteDTO> assenti(){
        return timbraturaService.mostraAssenti();
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @GetMapping("/riepilogoPresenze")
    public List<PresenzaGiornalieraDTO> riepilogoPresenze(@RequestParam LocalDate data) {
    return timbraturaService.riepilogoPresenzeDelGiorno(data);
    }

    @GetMapping("/oreLavorate/{id}")
    public OreGiornaliereDTO getTotaleOreGiorno(@PathVariable Long id, @RequestParam LocalDate data){
        return timbraturaService.calcoloOreLavorate(id, data);
    } 
    
    @GetMapping("/periodoOreLavorate/{id}") 
    public List<OreGiornaliereDTO> getPeriodoOreLavorate(
        @PathVariable Long id, 
        @RequestParam LocalDate dataInizio,
        @RequestParam LocalDate dataFine){
            return timbraturaService.calcolaOreLavoratePeriodo(id, dataInizio, dataFine);
        }



}

