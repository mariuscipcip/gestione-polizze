package com.ges.gestione_polizze.entity;


public enum StatoPolizza {
    IN_ATTESA_PAGAMENTO,   // T1 eseguito, in attesa del pagamento
    ATTIVA,                // Saga completata con successo
    ANNULLATA              // compensazione: la Saga non è andata a buon fine
}