package com.ges.gestione_polizze.exception;

public class PolizzaGiaEsistenteException extends RuntimeException {

    public PolizzaGiaEsistenteException(String numero) {
        super("Esiste già una polizza con numero " + numero);
    }
}