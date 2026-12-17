package com.ges.gestione_polizze.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.InvalidDataAccessApiUsageException;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

/*Invece di gestire gli errori con try/catch in ogni controller,
si scrive una sola classe annotata con @RestControllerAdvice,
che intercetta le eccezioni lanciate da tutti i controller e
le trasforma in risposte HTTP corrette. Il formato standard per il corpo della risposta d'errore è ProblemDetail.
 */


@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // 400: il corpo della richiesta non è un JSON valido
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail gestisciJsonNonValido(HttpMessageNotReadableException ex) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "Il corpo della richiesta non è un JSON valido");
        problema.setTitle("Richiesta non leggibile");
        return problema;
    }



    // 404: la polizza non esiste
    @ExceptionHandler(PolizzaNonTrovataException.class)
    public ProblemDetail gestisciNonTrovata(PolizzaNonTrovataException ex) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problema.setTitle("Polizza non trovata");
        return problema;
    }

    // 409: numero di polizza già presente
    @ExceptionHandler(PolizzaGiaEsistenteException.class)
    public ProblemDetail gestisciDuplicata(PolizzaGiaEsistenteException ex) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problema.setTitle("Polizza già esistente");
        return problema;
    }

    // 409: vincolo violato sul database (es. UNIQUE), anche in caso di race condition
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail gestisciVincoloDatabase(DataIntegrityViolationException ex) {
        log.warn("Violazione di un vincolo del database", ex);
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "I dati inviati violano un vincolo di integrità");
        problema.setTitle("Conflitto sui dati");
        return problema;
    }

    // 400: validazione fallita, con l'elenco dei campi sbagliati
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail gestisciValidazione(MethodArgumentNotValidException ex) {
        Map<String, String> errori = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(errore -> errori.put(errore.getField(), errore.getDefaultMessage()));

        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "La richiesta contiene dati non validi");
        problema.setTitle("Dati non validi");
        problema.setProperty("errori", errori);
        return problema;
    }

    // 500: qualsiasi altro errore imprevisto
    @ExceptionHandler(Exception.class)
    public ProblemDetail gestisciGenerico(Exception ex) {
        log.error("Errore imprevisto", ex);
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR,
                "Si è verificato un errore interno. Riprova più tardi.");
        problema.setTitle("Errore interno");
        return problema;
    }

    // 400: ordinamento su un campo non ammesso (la nostra whitelist)
    @ExceptionHandler(OrdinamentoNonValidoException.class)
    public ProblemDetail gestisciOrdinamento(OrdinamentoNonValidoException ex) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        problema.setTitle("Ordinamento non valido");
        return problema;
    }

    // 400: rete di sicurezza per ordinamenti che Spring Data rifiuta
    @ExceptionHandler({ PropertyReferenceException.class, InvalidDataAccessApiUsageException.class })
    public ProblemDetail gestisciRichiestaDatiNonValida(RuntimeException ex) {
        log.warn("Richiesta di accesso ai dati non valida: {}", ex.getMessage());
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "Parametri di ricerca o ordinamento non validi");
        problema.setTitle("Richiesta non valida");
        return problema;
    }

    @ExceptionHandler(TransizioneNonValidaException.class)
    public ProblemDetail gestisciTransizione(TransizioneNonValidaException ex) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problema.setTitle("Operazione non consentita nello stato attuale");
        return problema;
    }



    @ExceptionHandler(ServizioPagamentiNonDisponibileException.class)
    public ProblemDetail gestisciPagamentiNonDisponibili(ServizioPagamentiNonDisponibileException ex) {
        log.warn("Servizio pagamenti non disponibile", ex);
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE,
                "Il servizio di pagamento non è al momento disponibile. La polizza non è stata emessa.");
        problema.setTitle("Servizio non disponibile");
        return problema;
    }
}