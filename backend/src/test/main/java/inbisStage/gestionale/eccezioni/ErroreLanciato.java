package inbisStage.gestionale.eccezioni;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Builder;
import lombok.Getter;

@Getter 
@Builder 
@JsonInclude(JsonInclude.Include.NON_NULL) 
public class ErroreLanciato {
    private final Instant dataOraErrore; 
    private final int status; 
    private final String error; 
    private final String code; 
    private final String message; 
    private final String path; 


}
