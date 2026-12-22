package inbisStage.gestionale.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import inbisStage.gestionale.DTO.AggiornaRuoloDTO;
import inbisStage.gestionale.DTO.CreaRuoloDTO;
import inbisStage.gestionale.DTO.ModificaRuoloDTO;
import inbisStage.gestionale.DTO.ModificaRuoloUscitaDTO;
import inbisStage.gestionale.DTO.RuoloDTO;
import inbisStage.gestionale.service.RuoloService;
import jakarta.validation.Valid;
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
@RequestMapping ("/api/ruolo")
public class RuoloController {

    private final RuoloService ruoloService;

public RuoloController(RuoloService ruoloService){
    this.ruoloService = ruoloService;
}

//@PreAuthorize("hasAuthority('RUOLI_LEGGI')")
@PreAuthorize("hasRole('ADMIN')")
@GetMapping("/list")
public List<ModificaRuoloUscitaDTO> getRuoli(){
    return ruoloService.mostraTuttiRuoli();
}

//@PreAuthorize("hasAuthority('RUOLO_LEGGI')")
@PreAuthorize("hasRole('ADMIN')")
@GetMapping("/{id}")
public RuoloDTO getRuolo(@PathVariable Long id) {
    return ruoloService.visualizzaRuolo(id);
}

//@PreAuthorize("hasAuthority('RUOLO_GESTISCI')")
@PreAuthorize("hasRole('ADMIN')")
@PatchMapping("/cambiaRuolo/{idUtente}")
public ModificaRuoloDTO cambiaRuolo(@PathVariable Long idUtente, @RequestBody ModificaRuoloDTO ruolo){
    System.out.println("ruolodto: "+ruolo);
System.out.println("ruoloid: "+ruolo);
    return ruoloService.modificaRuoloUtente(idUtente, ruolo); //adminService.modificaRuoloUtente(idUtente, ruolo);
}

//@GetMapping("/admin")
//public boolean isAdmin() {
  //  return ruoloService.isAdmin();
//}

//@PreAuthorize("hasAuthority('RUOLO_GESTISCI')")
@PreAuthorize("hasRole('ADMIN')")
@PostMapping("/") 
public RuoloDTO addRuolo(@RequestBody @Valid CreaRuoloDTO dto){
    return ruoloService.aggiungiRuolo(dto);
}

//@PreAuthorize("hasAuthority('RUOLO_GESTISCI')")
@PreAuthorize("hasRole('ADMIN')")
@DeleteMapping("/{id}") 
public void deleteRuolo(@PathVariable Long id){
    ruoloService.eliminaRuolo(id);
}

//@PreAuthorize("hasAuthority('RUOLO_GESTISCI')")
@PreAuthorize("hasRole('ADMIN')")
@DeleteMapping("/rimuovi/{id}") 
public void removeRuolo(@PathVariable Long id){
    ruoloService.rimuoviRuolo(id);
}

//@PreAuthorize("hasAuthority('RUOLO_GESTISCI')")
@PreAuthorize("hasRole('ADMIN')")
@PatchMapping("/{id}")
public RuoloDTO updateRuolo(@PathVariable Long id, @RequestBody AggiornaRuoloDTO dto){
    return ruoloService.modificaRuolo(id, dto);
} 

//@PreAuthorize("hasAuthority('RUOLO_LEGGI')")
@PreAuthorize("hasRole('ADMIN')")
@GetMapping("/list/attivi")
public List<RuoloDTO> getRuoliAttivi(){
    return ruoloService.getRuoliAttivi();
} 

}
