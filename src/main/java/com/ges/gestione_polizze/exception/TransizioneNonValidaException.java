package com.ges.gestione_polizze.exception;

public class TransizioneNonValidaException extends RuntimeException {
    public TransizioneNonValidaException(String messaggio) {
        super(messaggio);
    }
}