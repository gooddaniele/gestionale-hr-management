package inbisStage.gestionale.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import inbisStage.gestionale.DTO.ModificaUtenteDTO;
import inbisStage.gestionale.DTO.NuovaPasswordDTO;
import inbisStage.gestionale.DTO.UtenteDTO;
import inbisStage.gestionale.security.UtentePrincipal;
import inbisStage.gestionale.service.UtenteService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.RequestMapping;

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
@RequestMapping("/api/utenti") 
public class UtenteController {
     
    private final UtenteService utenteService;

    public UtenteController(UtenteService utenteService) {
        this.utenteService = utenteService;
    }

  @PreAuthorize("isAuthenticated()")
  @PatchMapping("/cambia-password")
    public String cambiaPassword(
    @RequestBody @Valid NuovaPasswordDTO password,
    Authentication authentication) {
    UtentePrincipal autenticato =
        (UtentePrincipal) authentication.getPrincipal();
    return utenteService.cambiaPassword(
        autenticato.getIdUtente(),password);
}

    //@PreAuthorize("hasAuthority('UTENTI_GESTISCI')")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/rimuovi/{id}") 
    public void removeUtente(@PathVariable Long id){
        utenteService.rimuoviUtente(id);
    }
    
    //@PreAuthorize("hasAuthority('UTENTI_GESTISCI')")
    @PreAuthorize("hasRole('ADMIN')") 
    @DeleteMapping("/{id}")
    public void deleteUtente(@PathVariable Long id){
        utenteService.rimuoviUtente(id);
    }

    //@PreAuthorize("hasAuthority('DIPENDENTI_LEGGI')") 
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')") 
    @GetMapping("/list")
    public List<UtenteDTO> getDipendenti(){
    return utenteService.mostraAllDipendenti();
}

    //@PreAuthorize("hasAuthority('DIPENDENTI_LEGGI')") 
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')") 
    @GetMapping("/mostraDipendentiXRuolo/{RuoloID}")
    public List<UtenteDTO> mostraDipendenteByRuolo(@PathVariable Long RuoloID) {
    return utenteService.mostraDipendentiByRuolo(RuoloID);
}

    //@PreAuthorize("hasAuthority('UTENTI_GESTISCI')") 
    @PreAuthorize("hasRole('ADMIN')") 
    @PatchMapping("/cambiaAttivitaUtente/{id}")
    public boolean modificaAttivitaUtente(@PathVariable Long id, @RequestBody boolean isAttivo) {
    return utenteService.cambiaAttivitaUtente(id, isAttivo);
}

   //@PreAuthorize("hasAuthority('DIPENDENTI_LEGGI')") 
   @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')") 
   @GetMapping("/{id}")
    public UtenteDTO getDipendente(@PathVariable Long id) {
    return utenteService.mostraSingoloDipendente(id);
}

   //@PreAuthorize("hasAuthority('DIPENDENTI_GESTISCI')")
   @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')") 
   @PatchMapping("/modificautente")
   public String updateUtente(@RequestBody @Valid ModificaUtenteDTO dto){
    return utenteService.modificaUtente(dto);
   } 

   //@PreAuthorize("hasAuthority('UTENTI_LEGGI')") 
   @PreAuthorize("hasRole('ADMIN')") 
   @GetMapping("/list/attivi") 
   public List<UtenteDTO> getUtentiAttivi(){
    return utenteService.getUtentiAttivi();
   }
   
   
/*@PatchMapping("/cambiaRuolo/{idUtente}")
public String cambiaRuolo(
        @PathVariable Long idUtente,
        @RequestBody(required = false) byte[] body,
        jakarta.servlet.http.HttpServletRequest request) {

    System.out.println("CONTENT LENGTH: " + request.getContentLengthLong());
    System.out.println("BODY NULL: " + (body == null));
    System.out.println("BODY LENGTH: " + (body == null ? -1 : body.length));

    return "OK";
}*/
}
