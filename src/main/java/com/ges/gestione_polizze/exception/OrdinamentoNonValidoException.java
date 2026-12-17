package com.ges.gestione_polizze.exception;

import java.util.Set;

public class OrdinamentoNonValidoException extends RuntimeException {

    public OrdinamentoNonValidoException(String campo, Set<String> campiAmmessi) {
        super("Ordinamento non consentito sul campo '" + campo
                + "'. Campi ammessi: " + campiAmmessi);
    }
}