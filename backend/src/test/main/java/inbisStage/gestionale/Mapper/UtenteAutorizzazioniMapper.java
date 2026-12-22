package inbisStage.gestionale.Mapper;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;
import inbisStage.gestionale.model.Permesso;
import inbisStage.gestionale.model.Ruolo;
import inbisStage.gestionale.model.Utente;

@Component 
public class UtenteAutorizzazioniMapper {
 
   public Collection<GrantedAuthority> autorizzazioniUtente(Utente utente){
          Set<GrantedAuthority> autorizzazioni = new HashSet<>(); 
          Ruolo ruolo = utente.getRuolo();
          if(ruolo == null || !ruolo.isAttivo()){
            return autorizzazioni;
          }
          autorizzazioni.add(new SimpleGrantedAuthority("ROLE_"+ruolo.getNome()));
    
   // if(ruoloService.isAdmin(ruolo)){
     //   return autorizzazioni; 
    //}
    ruolo.getPermessi().stream().filter((Permesso p)->p.isAttivo())
    .map(permesso -> new SimpleGrantedAuthority(permesso.getNome()))
    .forEach(autorizzazioni::add);
    return autorizzazioni;
}}