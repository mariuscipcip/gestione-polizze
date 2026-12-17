package com.ges.gestione_polizze.exception;

public class PolizzaNonTrovataException extends RuntimeException {

    public PolizzaNonTrovataException(Long id) {
        super("Polizza con id " + id + " non trovata");
    }
}