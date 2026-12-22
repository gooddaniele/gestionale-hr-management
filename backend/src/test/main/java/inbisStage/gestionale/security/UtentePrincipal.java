package inbisStage.gestionale.security;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
@Setter
@Getter 
@RequiredArgsConstructor
public class UtentePrincipal {
private final Long idUtente; 
private final String emailUtente; 
private final Long ruoloId; 
}
