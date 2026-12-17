package com.ges.gestione_polizze.dto;

public class EsitoEmissioneResponse {

    private PolizzaResponse polizza;
    private boolean completata;
    private String motivo;
    private Long pagamentoId;

    public EsitoEmissioneResponse() {
    }

    public EsitoEmissioneResponse(PolizzaResponse polizza, boolean completata,
                                  String motivo, Long pagamentoId) {
        this.polizza = polizza;
        this.completata = completata;
        this.motivo = motivo;
        this.pagamentoId = pagamentoId;
    }

    public PolizzaResponse getPolizza() {
        return polizza;
    }

    public boolean isCompletata() {
        return completata;
    }

    public String getMotivo() {
        return motivo;
    }

    public Long getPagamentoId() {
        return pagamentoId;
    }
}