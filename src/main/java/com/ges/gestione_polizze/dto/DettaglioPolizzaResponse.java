package com.ges.gestione_polizze.dto;


import java.math.BigDecimal;
import java.util.List;

public class DettaglioPolizzaResponse {

    private PolizzaResponse polizza;
    private List<PagamentoDto> pagamenti;
    private BigDecimal totalePagato;
    private boolean pagamentiDisponibili;

    public DettaglioPolizzaResponse() {
    }

    public DettaglioPolizzaResponse(PolizzaResponse polizza, List<PagamentoDto> pagamenti,
                                    BigDecimal totalePagato, boolean pagamentiDisponibili) {
        this.polizza = polizza;
        this.pagamenti = pagamenti;
        this.totalePagato = totalePagato;
        this.pagamentiDisponibili = pagamentiDisponibili;
    }

    public PolizzaResponse getPolizza() { return polizza; }
    public List<PagamentoDto> getPagamenti() { return pagamenti; }
    public BigDecimal getTotalePagato() { return totalePagato; }
    public boolean isPagamentiDisponibili() { return pagamentiDisponibili; }
}