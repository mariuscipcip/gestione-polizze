package com.ges.gestione_polizze.exception;


public class ServizioPagamentiNonDisponibileException extends RuntimeException {
    public ServizioPagamentiNonDisponibileException(String messaggio, Throwable causa) {
        super(messaggio, causa);
    }
}