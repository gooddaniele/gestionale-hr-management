package com.gestionale.eccezioni;

public class UtenteNonAutenticatoException extends RuntimeException {
       
    public UtenteNonAutenticatoException(String message) {
        super(message);
    }
}
