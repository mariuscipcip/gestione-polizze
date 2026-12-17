package com.ges.gestione_polizze.client;


import com.ges.gestione_polizze.dto.PagamentoDto;
import com.ges.gestione_polizze.dto.RichiestaPagamentoDto;
import com.ges.gestione_polizze.exception.ServizioPagamentiNonDisponibileException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Component
public class PagamentiClient {

    private static final Logger log = LoggerFactory.getLogger(PagamentiClient.class);

    private final WebClient webClient;

    public PagamentiClient(WebClient pagamentiWebClient) {

        this.webClient = pagamentiWebClient;

    }

    public Optional<List<PagamentoDto>> pagamentiDellaPolizza(Long polizzaId) {
        try {
            List<PagamentoDto> pagamenti = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/pagamenti")
                            .queryParam("polizzaId", polizzaId)
                            .build())
                    .retrieve()
                    .bodyToFlux(PagamentoDto.class)
                    .collectList()
                    .block();

            return Optional.of(pagamenti);

        } catch (WebClientException ex) {
            log.warn("gestione-pagamenti non disponibile per la polizza {}: {}", polizzaId, ex.getMessage());
            return Optional.empty();
        }
    }


    public PagamentoDto esegui(Long polizzaId, BigDecimal importo) {
        try {
            return webClient.post()
                    .uri("/pagamenti")
                    .bodyValue(new RichiestaPagamentoDto(polizzaId, importo))
                    .retrieve()
                    .bodyToMono(PagamentoDto.class)
                    .block();

        } catch (WebClientException ex) {
            throw new ServizioPagamentiNonDisponibileException(
                    "Impossibile eseguire il pagamento per la polizza " + polizzaId, ex);
        }
    }

    public PagamentoDto rimborsa(Long pagamentoId) {
        try {
            return webClient.post()
                    .uri("/pagamenti/{id}/rimborso", pagamentoId)
                    .retrieve() //chiudi la parte dove prepari la chiesta
                    .bodyToMono(PagamentoDto.class) //converti il body Json in un dto con piu elementi c è un bodyToFlux
                    .block(); //fai partire la chiamata e aspetta il risultato

        } catch (WebClientException ex) {
            throw new ServizioPagamentiNonDisponibileException(
                    "Impossibile rimborsare il pagamento " + pagamentoId, ex);
        }
    }

}