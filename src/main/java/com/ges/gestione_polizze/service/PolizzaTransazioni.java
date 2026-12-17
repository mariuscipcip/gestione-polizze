package com.ges.gestione_polizze.service;

import com.ges.gestione_polizze.dto.PolizzaRequest;
import com.ges.gestione_polizze.entity.Polizza;
import com.ges.gestione_polizze.exception.PolizzaGiaEsistenteException;
import com.ges.gestione_polizze.exception.PolizzaNonTrovataException;
import com.ges.gestione_polizze.repository.PolizzaRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
public class PolizzaTransazioni {

    private final PolizzaRepository repository;
    private final boolean simulaErroreAttivazione;

    public PolizzaTransazioni(PolizzaRepository repository,
                              @Value("${saga.simula-errore-attivazione:false}") boolean simulaErroreAttivazione) {
        this.repository = repository;
        this.simulaErroreAttivazione = simulaErroreAttivazione;
    }



    // T1: crea la polizza in attesa di pagamento
    @Transactional
    public Polizza creaInAttesa(PolizzaRequest richiesta) {
        if (repository.existsByNumero(richiesta.getNumero())) {
            throw new PolizzaGiaEsistenteException(richiesta.getNumero());
        }
        return repository.save(new Polizza(richiesta.getNumero(), richiesta.getPremio()));
    }


    // T3: attiva la polizza
    @Transactional
    public Polizza attiva(Long id) {
        Polizza polizza = carica(id);
        polizza.attiva();

        if (simulaErroreAttivazione) {
            // Simula un guasto DOPO il pagamento, per provare la compensazione completa
            throw new IllegalStateException("Errore simulato durante l'attivazione della polizza " + id);
        }
        return polizza;
    }

    // Compensazione di T1: annulla la polizza
    @Transactional
    public Polizza annulla(Long id) {
        Polizza polizza = carica(id);
        polizza.annulla();
        return polizza;
    }

    private Polizza carica(Long id) {
        return repository.findById(id).orElseThrow(() -> new PolizzaNonTrovataException(id));
    }


}