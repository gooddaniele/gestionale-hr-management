package inbisStage.gestionale.controller;

import java.util.List;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import inbisStage.gestionale.DTO.ApprovazioneFerieDto;
import inbisStage.gestionale.DTO.RichiestaFerieDto;
import inbisStage.gestionale.service.RichiestaFerieService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PostMapping;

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
@RequestMapping ("/api/ferie")
public class FerieController {
    private final RichiestaFerieService ferieService; 
    public FerieController(RichiestaFerieService ferieService){
    this.ferieService=ferieService; 
    }
@GetMapping("/tutte")
public List<RichiestaFerieDto> tutteFerie() {
    return ferieService.visualizzaFerieList();
}
@GetMapping("/ferieutente/{id}")
public List<RichiestaFerieDto> ferieByUtente(@PathVariable Long id) {
    return ferieService.visualizzaFerieListByUtente(id);
}
@PostMapping("/richiestaFerie")
public String doRichiestaFerie(@RequestBody RichiestaFerieDto dto) {
    return ferieService.richiestaFerie(dto);
}
@PatchMapping("/modificaStato")
public String aggiornaStato(@RequestBody ApprovazioneFerieDto dto){
return ferieService.modificaStato(dto); 
}
//    public List<FerieDto> visualizzaFerieListByUtente(Long id){ 
@GetMapping("/ferieperstato/{stato}")
public List<RichiestaFerieDto> getFerieByStato(@PathVariable String stato) {
    return ferieService.visualizzaFerieByStato(stato);
}

}
