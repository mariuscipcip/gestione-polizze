package com.ges.gestione_polizze.dto;

import com.ges.gestione_polizze.entity.Polizza;
import com.ges.gestione_polizze.entity.StatoPolizza;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PolizzaResponse {

    private Long id;
    private String numero;
    private BigDecimal premio;
    private LocalDateTime dataCreazione;
    private StatoPolizza stato;

    public static PolizzaResponse from(Polizza polizza) {
        return PolizzaResponse.builder()
                .id(polizza.getId())
                .numero(polizza.getNumero())
                .premio(polizza.getPremio())
                .dataCreazione(polizza.getDataCreazione())
                .stato(polizza.getStato())
                .build();
    }
}