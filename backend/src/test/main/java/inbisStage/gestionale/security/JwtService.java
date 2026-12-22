package inbisStage.gestionale.security;

import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import inbisStage.gestionale.Mapper.UtenteAutorizzazioniMapper;
import inbisStage.gestionale.model.Utente;
import inbisStage.gestionale.service.UtenteService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {
    private final UtenteService utenteService; 
    private final UtenteAutorizzazioniMapper utenteAutorizzazioniMapper;
//chiave per creare e estrarre elementi dal token spostata fuori dall'app
    private final SecretKey chiave; 
public JwtService(UtenteService utenteService, UtenteAutorizzazioniMapper utenteAutorizzazioniMapper, @Value("${jwt.secret}") String jwtSecret){
    this.utenteService = utenteService; 
    this.utenteAutorizzazioniMapper = utenteAutorizzazioniMapper;
     this.chiave = Keys.hmacShaKeyFor(
                jwtSecret.getBytes(StandardCharsets.UTF_8));
}
//metodo per generare il token
public String generateToken(UtentePrincipal dati){
    return Jwts.builder()
    .subject(dati.getEmailUtente())
    .claim("id",dati.getIdUtente())
    .claim("ruoloId", dati.getRuoloId())
    .issuedAt(new Date()).expiration(new Date(System.currentTimeMillis()+36000000))
    .signWith(chiave).compact();
}
//metodo per estrarre dal token id e email dell'utente
public UtentePrincipal estraiUtente(String token){
    Claims claims= Jwts.parser().verifyWith(chiave).build().parseSignedClaims(token).getPayload();
String email =claims.getSubject();
Long id = claims.get("id", Long.class); 
Long ruoloId = claims.get("ruoloId", Long.class);
UtentePrincipal u = new UtentePrincipal(id, email, ruoloId);
return u; 
}
@Transactional(readOnly = true)
public Collection<GrantedAuthority> getAutorizzazioniUtente(UtentePrincipal uP){
    Utente u = utenteService.getUtenteEntity(uP.getIdUtente());
    Collection<GrantedAuthority> autorizzazioni = utenteAutorizzazioniMapper.autorizzazioniUtente(u);
    return autorizzazioni; 

} 
}
