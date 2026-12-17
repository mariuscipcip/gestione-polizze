package com.ges.gestione_polizze.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PolizzaRequest {

    @NotBlank(message = "Il numero di polizza è obbligatorio")
    @Pattern(regexp = "^(AUTO|CASA|VITA)-\\d{4}-\\d{3}$",
            message = "Formato non valido: atteso TIPO-AAAA-NNN, es. AUTO-2026-001")
    private String numero;

    @NotNull(message = "Il premio è obbligatorio")
    @Positive(message = "Il premio deve essere maggiore di zero")
    private BigDecimal premio;
}
