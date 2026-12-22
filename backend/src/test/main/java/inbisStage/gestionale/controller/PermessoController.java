package inbisStage.gestionale.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import inbisStage.gestionale.DTO.ModificaPermessoDTO;
import inbisStage.gestionale.DTO.PermessoDTO;
import inbisStage.gestionale.service.PermessoService;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;

@SecurityScheme(
    name = "bearerAuth",
    type = SecuritySchemeType.HTTP,
    scheme = "bearer",
    bearerFormat = "JWT"
)
@SecurityRequirement(name = "bearerAuth")
@RestController 
@RequestMapping ("/api/permessi")
public class PermessoController {

private final PermessoService permessoService; 

public PermessoController(PermessoService permessoService){
       this.permessoService =permessoService;      
}

    //@PreAuthorize("hasAuthority('PERMESSI_LEGGI')")
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/byRuolo/{id}")
    public List<PermessoDTO> permessoByRuolo(@PathVariable Long id) {
    return permessoService.trovaByRuolo(id);
}

   //@PreAuthorize("hasAuthority('PERMESSI_LEGGI')")
   @PreAuthorize("hasRole('ADMIN')")
   @GetMapping("/list")
    public List<PermessoDTO> trovaTuttiPermessi() {
    return permessoService.getTuttiPermessi();
}

   //@PreAuthorize("hasAuthority('PERMESSI_LEGGI')")
   @PreAuthorize("hasRole('ADMIN')")
   @GetMapping("/{id}") 
   public PermessoDTO getPermesso(@PathVariable Long id){
    return permessoService.getPermesso(id);
   }

   //@PreAuthorize("hasAuthority('PERMESSI_GESTISCI')")
   @PreAuthorize("hasRole('ADMIN')")
   @PostMapping("/") 
   public PermessoDTO addPermesso(@RequestBody PermessoDTO dto){
    return permessoService.aggiungiPermesso(dto);
   }

   //@PreAuthorize("hasAuthority('PERMESSI_GESTISCI')")
   @PreAuthorize("hasRole('ADMIN')")
   @PatchMapping("/{id}") 
   public PermessoDTO updatePermesso(@PathVariable Long id, @RequestBody ModificaPermessoDTO dto){
    return permessoService.modificaPermesso(id, dto);
   }
   
   //@PreAuthorize("hasAuthority('PERMESSI_GESTISCI')")
   @PreAuthorize("hasRole('ADMIN')")
   @DeleteMapping("/rimuovi/{id}")
   public void removePermesso(@PathVariable Long id){
    permessoService.rimuoviPermesso(id);
   } 

   //@PreAuthorize("hasAuthority('PERMESSI_GESTISCI')")
   @PreAuthorize("hasRole('ADMIN')")
   @DeleteMapping("/{id}")
   public void deletePermesso(@PathVariable Long id){
    permessoService.eliminaPermesso(id);
   } 
   

}
