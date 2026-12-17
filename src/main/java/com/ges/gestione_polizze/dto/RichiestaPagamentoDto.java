package com.ges.gestione_polizze.dto;

import java.math.BigDecimal;

public class RichiestaPagamentoDto {

    private Long polizzaId;
    private BigDecimal importo;

    public RichiestaPagamentoDto() {
    }

    public RichiestaPagamentoDto(Long polizzaId, BigDecimal importo) {
        this.polizzaId = polizzaId;
        this.importo = importo;
    }

    public Long getPolizzaId() { return polizzaId; }
    public BigDecimal getImporto() { return importo; }
}