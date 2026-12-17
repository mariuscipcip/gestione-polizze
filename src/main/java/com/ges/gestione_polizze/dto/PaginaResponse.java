package com.ges.gestione_polizze.dto;


import org.springframework.data.domain.Page;

import java.util.List;



//Il problema senza T
//Oggi paginiamo le polizze.
// Domani, in gestione-pagamenti, pagineremo i pagamenti,
// e poi magari i clienti o i sinistri. Senza un parametro di tipo hai due strade, entrambe scomode.

public class PaginaResponse<T> {

    private List<T> contenuto;
    private int pagina;
    private int dimensione;
    private long totaleElementi;
    private int totalePagine;
    private boolean ultima;

    // Costruttore vuoto: serve a Jackson se un giorno dovrà leggere questo oggetto da JSON
    public PaginaResponse() {
    }

    public PaginaResponse(List<T> contenuto, int pagina, int dimensione,
                          long totaleElementi, int totalePagine, boolean ultima) {
        this.contenuto = contenuto;
        this.pagina = pagina;
        this.dimensione = dimensione;
        this.totaleElementi = totaleElementi;
        this.totalePagine = totalePagine;
        this.ultima = ultima;
    }

    // Converte un Page di Spring Data nel nostro DTO
    public static <T> PaginaResponse<T> from(Page<T> page) {
        return new PaginaResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast()
        );
    }

    public List<T> getContenuto() {
        return contenuto;
    }

    public int getPagina() {
        return pagina;
    }

    public int getDimensione() {
        return dimensione;
    }

    public long getTotaleElementi() {
        return totaleElementi;
    }

    public int getTotalePagine() {
        return totalePagine;
    }

    public boolean isUltima() {
        return ultima;
    }
}