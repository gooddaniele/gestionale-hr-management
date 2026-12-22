package inbisStage.gestionale.eccezioni;

import java.time.Instant;

import org.springframework.http.HttpStatus;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import jakarta.servlet.http.HttpServletRequest;


@RestControllerAdvice 
public class GestioneCentralizzataErrori {
    @ExceptionHandler (UserNotFoundException.class) 
public ResponseEntity<ErroreLanciato> gestioneUtenteNonTrovato (UserNotFoundException eccezione, HttpServletRequest richiesta){
ErroreLanciato error = ErroreLanciato.builder() 
 .dataOraErrore(Instant.now())
 .status(HttpStatus.NOT_FOUND.value())
 .error(HttpStatus.NOT_FOUND.getReasonPhrase())
 .code("USER_NOT_FOUND").message(eccezione.getMessage())
 .path(richiesta.getRequestURI())
 .build();
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
} 
@ExceptionHandler (BadRequest.class)
public ResponseEntity<ErroreLanciato> gestioneBadRequest(BadRequest eccezione, HttpServletRequest richiesta){
 ErroreLanciato error = ErroreLanciato.builder()
 .dataOraErrore(Instant.now())
 .status(HttpStatus.BAD_REQUEST.value())
 .error(HttpStatus.BAD_REQUEST.getReasonPhrase())
 .code("BAD_REQUEST")
 .message(eccezione.getMessage())
 .path(richiesta.getRequestURI())
 .build();   
return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
}
@ExceptionHandler (UtenteNonAutenticatoException.class)
public ResponseEntity<ErroreLanciato> gestioneUtenteNonAutenticato(UtenteNonAutenticatoException eccezzione, HttpServletRequest richiesta){
    ErroreLanciato error = ErroreLanciato.builder()
    .dataOraErrore(Instant.now())
    .status(HttpStatus.UNAUTHORIZED.value())
    .error(HttpStatus.UNAUTHORIZED.getReasonPhrase())
    .code("UNAUTHORIZED")
    .message(eccezzione.getMessage())
    .path(richiesta.getRequestURI())
    .build();
    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
}
}
