package com.ges.gestione_polizze.service;

import com.ges.gestione_polizze.client.PagamentiClient;
import com.ges.gestione_polizze.dto.EsitoEmissioneResponse;
import com.ges.gestione_polizze.dto.PagamentoDto;
import com.ges.gestione_polizze.dto.PolizzaRequest;
import com.ges.gestione_polizze.dto.PolizzaResponse;
import com.ges.gestione_polizze.entity.Polizza;
import com.ges.gestione_polizze.exception.ServizioPagamentiNonDisponibileException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

// L'orchestratore

/*
Le parti da saper spiegare
L'orchestratore non è @Transactional.
Ogni passo apre e chiude la sua transazione locale dentro PolizzaTransazioni,
e le chiamate HTTP avvengono tra una transazione e l'altra, mai dentro.
Le compensazioni in ordine inverso. Se fallisce T3, prima si compensa T2 (rimborso) e
poi T1 (annullamento). Si torna indietro nello stesso ordine in cui si era andati avanti.
I log con [SAGA id]. Ogni messaggio porta l'id della polizza, così nel log ricostruisci tutto
il percorso di una singola Saga. In produzione si usa un correlation id, per seguire la stessa operazione anche attraverso
più servizi.
La compensazione che fallisce. È il caso più delicato di tutto il pattern: se anche il rimborso fallisce,
il cliente ha pagato e la polizza è annullata. Non possiamo "compensare la compensazione".
Qui lo registriamo con un log di errore, e la polizza viene comunque annullata.
In un sistema reale si salverebbe lo stato della Saga in una tabella, e un processo ritenterebbe il rimborso finché non riesce,
oppure lo segnalerebbe a un operatore.
 */

@Service
public class EmissionePolizzaSaga {

    private static final Logger log = LoggerFactory.getLogger(EmissionePolizzaSaga.class);

    private final PolizzaTransazioni transazioni;

    private final PagamentiClient pagamentiClient;


    public EmissionePolizzaSaga(PolizzaTransazioni transazioni, PagamentiClient pagamentiClient) {

        this.transazioni = transazioni;

        this.pagamentiClient = pagamentiClient;

    }


    // NESSUN @Transactional: ogni passo ha la sua transazione locale
    public EsitoEmissioneResponse emetti(PolizzaRequest richiesta) {

        // ===== T1: polizza in attesa =====
        Polizza polizza = transazioni.creaInAttesa(richiesta);
        Long polizzaId = polizza.getId();
        log.info("[SAGA {}] T1 completato: polizza creata IN_ATTESA_PAGAMENTO", polizzaId);

        // ===== T2: pagamento =====
        PagamentoDto pagamento;
        try {
            pagamento = pagamentiClient.esegui(polizzaId, richiesta.getPremio());
        } catch (ServizioPagamentiNonDisponibileException ex) {
            log.warn("[SAGA {}] T2 fallito: servizio pagamenti non disponibile. Compenso T1", polizzaId);
            transazioni.annulla(polizzaId);
            throw ex;   // il client riceverà 503
        }

        if (!"ESEGUITO".equals(pagamento.getStato())) {
            log.warn("[SAGA {}] T2 rifiutato: {}. Compenso T1", polizzaId, pagamento.getMotivoRifiuto());
            Polizza annullata = transazioni.annulla(polizzaId);
            return new EsitoEmissioneResponse(PolizzaResponse.from(annullata), false,
                    "Pagamento rifiutato: " + pagamento.getMotivoRifiuto(), pagamento.getId());
        }
        log.info("[SAGA {}] T2 completato: pagamento {} ESEGUITO", polizzaId, pagamento.getId());

        // ===== T3: attivazione =====
        try {
            Polizza attiva = transazioni.attiva(polizzaId);
            log.info("[SAGA {}] T3 completato: polizza ATTIVA. Saga conclusa", polizzaId);
            return new EsitoEmissioneResponse(PolizzaResponse.from(attiva), true, null, pagamento.getId());

        } catch (RuntimeException ex) {
            log.error("[SAGA {}] T3 fallito: {}. Compenso T2 e T1", polizzaId, ex.getMessage());
            compensaPagamento(polizzaId, pagamento.getId());
            Polizza annullata = transazioni.annulla(polizzaId);
            return new EsitoEmissioneResponse(PolizzaResponse.from(annullata), false,
                    "Errore durante l'attivazione: il pagamento è stato rimborsato", pagamento.getId());
        }
    }






    private void compensaPagamento(Long polizzaId, Long pagamentoId) {
        try {
            pagamentiClient.rimborsa(pagamentoId);
            log.info("[SAGA {}] Compensazione T2: pagamento {} RIMBORSATO", polizzaId, pagamentoId);
        } catch (RuntimeException ex) {
            // Caso critico: soldi incassati e non restituiti
            log.error("[SAGA {}] COMPENSAZIONE FALLITA: rimborso del pagamento {} non riuscito. "
                    + "Serve un intervento manuale", polizzaId, pagamentoId, ex);
        }
    }
}