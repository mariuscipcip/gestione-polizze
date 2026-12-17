package com.ges.gestione_polizze.service;


import com.ges.gestione_polizze.client.PagamentiClient;
import com.ges.gestione_polizze.dto.*;
import com.ges.gestione_polizze.entity.Polizza;
import com.ges.gestione_polizze.exception.OrdinamentoNonValidoException;
import com.ges.gestione_polizze.exception.PolizzaGiaEsistenteException;
import com.ges.gestione_polizze.exception.PolizzaNonTrovataException;
import com.ges.gestione_polizze.repository.PolizzaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class PolizzaService {

    private final PolizzaRepository repository;
    private final PagamentiClient pagamentiClient;
    private static final Set<String> CAMPI_ORDINABILI = Set.of("id", "numero", "premio", "dataCreazione");


    public PolizzaService(PolizzaRepository repository, PagamentiClient pagamentiClient) {

        this.repository = repository;
        this.pagamentiClient = pagamentiClient;

    }



    @Transactional
    public PolizzaResponse crea(PolizzaRequest richiesta) {
        if (repository.existsByNumero(richiesta.getNumero())) {
            throw new PolizzaGiaEsistenteException(richiesta.getNumero());
        }
        Polizza polizza = new Polizza(richiesta.getNumero(), richiesta.getPremio());
        return PolizzaResponse.from(repository.save(polizza));
    }

    @Transactional(readOnly = true)
    public List<PolizzaResponse> elenco() {
        List<Polizza> polizze = repository.findAll();          // tutte le entity dal DB
        List<PolizzaResponse> risultato = new ArrayList<>();   // lista vuota da riempire

        for (Polizza polizza : polizze) {
            PolizzaResponse response = PolizzaResponse.from(polizza);  // entity → DTO
            risultato.add(response);
        }

        return risultato;
    }

    @Transactional(readOnly = true)
    public PolizzaResponse trova(Long id) {
        Optional<Polizza> trovata = repository.findById(id);
        if (trovata.isEmpty()) {
            throw new PolizzaNonTrovataException(id);   // non c'è → eccezione
        }
        Polizza polizza = trovata.get();                // c'è → la estraggo
        return PolizzaResponse.from(polizza);           // entity → DTO
    }

    // repository.findAll(pageable):  JpaRepository estende PagingAndSortingRepository, che ha già questo metodo. Riceve un Pageable ("pagina 2, 10 elementi, ordinate per premio") e restituisce un Page<Polizza>: le entità della pagina più i totali.
    //  paginaEntita.map(PolizzaResponse::from): converte ogni entità in DTO, ma mantiene numero di pagina e totali. Funziona come stream().map(...), ma su una pagina.
    //  PaginaResponse.from(paginaDto): trasforma il Page di Spring nel nostro DTO, con il contratto che decidiamo noi.

    @Transactional(readOnly = true)
    public PaginaResponse<PolizzaResponse> elencoPaginato(Pageable pageable) {
        verificaOrdinamento(pageable.getSort());
        Page<Polizza> paginaEntita = repository.findAll(pageable);
        Page<PolizzaResponse> paginaDto = paginaEntita.map(PolizzaResponse::from);
        return PaginaResponse.from(paginaDto);
    }

    private void verificaOrdinamento(Sort sort) {
        for (Sort.Order ordine : sort) {
            if (!CAMPI_ORDINABILI.contains(ordine.getProperty())) {
                throw new OrdinamentoNonValidoException(ordine.getProperty(), CAMPI_ORDINABILI);
            }
        }
    }




    // Nessun @Transactional: vedi spiegazione sotto
    //La regola è: mai chiamate di rete dentro una transazione del database.
    public DettaglioPolizzaResponse dettaglioCompleto(Long id) {

        // 1. Dato principale: la polizza  database di questo microservizio
         PolizzaResponse polizza = repository.findById(id)
                .map(PolizzaResponse::from)
                .orElseThrow(() -> new PolizzaNonTrovataException(id));

        // 2. Dato accessorio: i pagamenti, altro servizio
        Optional<List<PagamentoDto>> risultato = pagamentiClient.pagamentiDellaPolizza(id);

        // 3. Composizione
        if (risultato.isEmpty()) {
            // gestione-pagamenti non ha risposto: risposta parziale
            return new DettaglioPolizzaResponse(polizza, null, null, false);
        }

        List<PagamentoDto> pagamenti = risultato.get();
        BigDecimal totalePagato = pagamenti.stream()
                .filter(p -> "ESEGUITO".equals(p.getStato()))
                .map(PagamentoDto::getImporto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new DettaglioPolizzaResponse(polizza, pagamenti, totalePagato, true);
    }

}