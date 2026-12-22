package inbisStage.gestionale.eccezioni;

public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(String messaggio){
        super(messaggio);

    }


}
