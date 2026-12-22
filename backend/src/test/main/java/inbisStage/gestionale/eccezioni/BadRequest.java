package inbisStage.gestionale.eccezioni;

public class BadRequest extends RuntimeException{
    public BadRequest(String messaggio){
    super(messaggio);
    }

}
