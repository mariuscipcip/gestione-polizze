package com.ges.gestione_polizze.entity;


import com.ges.gestione_polizze.exception.TransizioneNonValidaException;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "POLIZZA")
public class Polizza {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "polizza_seq")
    @SequenceGenerator(name = "polizza_seq", sequenceName = "POLIZZA_SEQ", allocationSize = 1)
    private Long id;

    @Column(name = "NUMERO", nullable = false, unique = true, length = 20)
    private String numero;

    @Column(name = "PREMIO", nullable = false, precision = 12, scale = 2)
    private BigDecimal premio;

    @CreationTimestamp
    @Column(name = "DATA_CREAZIONE", nullable = false, updatable = false)
    private LocalDateTime dataCreazione;

    @Enumerated(EnumType.STRING)
    @Column(name = "STATO", nullable = false, length = 30)
    private StatoPolizza stato;


    protected Polizza() {
        // richiesto da JPA
    }

    public Polizza(String numero, BigDecimal premio) {
        this.numero = numero;
        this.premio = premio;
        this.stato = StatoPolizza.IN_ATTESA_PAGAMENTO;
    }

    public void attiva() {
        if (this.stato != StatoPolizza.IN_ATTESA_PAGAMENTO) {
            throw new TransizioneNonValidaException(
                    "Impossibile attivare una polizza in stato " + this.stato);
        }
        this.stato = StatoPolizza.ATTIVA;
    }

    public void annulla() {
        if (this.stato != StatoPolizza.IN_ATTESA_PAGAMENTO) {
            throw new TransizioneNonValidaException(
                    "Impossibile annullare una polizza in stato " + this.stato);
        }
        this.stato = StatoPolizza.ANNULLATA;
    }



    public StatoPolizza getStato() { return stato; }
    public Long getId() { return id; }
    public String getNumero() { return numero; }
    public BigDecimal getPremio() { return premio; }
    public LocalDateTime getDataCreazione() { return dataCreazione; }

    public void setPremio(BigDecimal premio) { this.premio = premio; }
}