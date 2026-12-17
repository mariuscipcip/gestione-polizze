package com.ges.gestione_polizze.dto;


import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PagamentoDto {

    private Long id;
    private BigDecimal importo;
    private String stato;
    private String motivoRifiuto;
    private LocalDateTime dataPagamento;

    public PagamentoDto() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public BigDecimal getImporto() { return importo; }
    public void setImporto(BigDecimal importo) { this.importo = importo; }

    public String getStato() { return stato; }
    public void setStato(String stato) { this.stato = stato; }

    public String getMotivoRifiuto() { return motivoRifiuto; }
    public void setMotivoRifiuto(String motivoRifiuto) { this.motivoRifiuto = motivoRifiuto; }

    public LocalDateTime getDataPagamento() { return dataPagamento; }
    public void setDataPagamento(LocalDateTime dataPagamento) { this.dataPagamento = dataPagamento; }
}