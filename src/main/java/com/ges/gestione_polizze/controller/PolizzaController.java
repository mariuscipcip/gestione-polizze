package com.ges.gestione_polizze.controller;

import com.ges.gestione_polizze.dto.*;
import com.ges.gestione_polizze.service.EmissionePolizzaSaga;
import com.ges.gestione_polizze.service.PolizzaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/polizze")
@Tag(name = "Polizze", description = "Gestione delle polizze assicurative") //swagger

public class PolizzaController {

    private final PolizzaService service;
    private final EmissionePolizzaSaga saga;


    public PolizzaController(PolizzaService service,EmissionePolizzaSaga saga) {

        this.service = service;
        this.saga = saga;

    }


    @PostMapping("/emissione")
    public ResponseEntity<EsitoEmissioneResponse> emetti(@Valid @RequestBody PolizzaRequest richiesta) {
        EsitoEmissioneResponse esito = saga.emetti(richiesta);
        if (esito.isCompletata()) {
            URI location = URI.create("/polizze/" + esito.getPolizza().getId());
            return ResponseEntity.created(location).body(esito);            // 201
        }
        return ResponseEntity.unprocessableEntity().body(esito);           // 422
    }





    @Operation(summary = "Crea una nuova polizza")
    @ApiResponse(responseCode = "201", description = "Polizza creata")
    @ApiResponse(responseCode = "400", description = "Dati non validi")
    @ApiResponse(responseCode = "409", description = "Numero di polizza già esistente")
    @PostMapping
    public ResponseEntity<PolizzaResponse> crea(@Valid @RequestBody PolizzaRequest richiesta) {
        PolizzaResponse creata = service.crea(richiesta);
        URI location = URI.create("/polizze/" + creata.getId());
        return ResponseEntity.created(location).body(creata);
    }

    @GetMapping
    public List<PolizzaResponse> elenco() {

        return service.elenco();
    }


    @Operation(summary = "Restituisce il dettaglio di una polizza")
    @ApiResponse(responseCode = "200", description = "Polizza trovata")
    @ApiResponse(responseCode = "404", description = "Polizza non trovata")
    @GetMapping("/{id}")
    public PolizzaResponse dettaglio(@PathVariable Long id) {

        return service.trova(id);
    }



    /*
   GET http://localhost:8083/polizze/paginato?page=1&size=5
  Atteso: pagina: 1, dimensione: 5, e totalePagine circa raddoppiato rispetto a prima.

  3. Ordinate per premio, dal più alto
  GET http://localhost:8083/polizze/paginato?sort=premio,desc
  Atteso: i premi in ordine decrescente.

  4. Due criteri di ordinamento
GET http://localhost:8083/polizze/paginato?sort=numero,asc&sort=id,asc

5. L'ultima pagina
Con size=10, chiama page uguale a totalePagine - 1.
Atteso: ultima: true, ed eventualmente meno di 10 elementi.
     */

    @Operation(summary = "Elenco polizze con paginazione a 10 di default")
    @GetMapping("/paginato")
    public PaginaResponse<PolizzaResponse> elencoPaginato(
            @ParameterObject
            @PageableDefault(size = 10, sort = "dataCreazione", direction = Sort.Direction.DESC)
            Pageable pageable) {
        return service.elencoPaginato(pageable);
    }


    @GetMapping("/{id}/dettaglio")
    public DettaglioPolizzaResponse dettaglioCompleto(@PathVariable Long id) {
        return service.dettaglioCompleto(id);
    }





}