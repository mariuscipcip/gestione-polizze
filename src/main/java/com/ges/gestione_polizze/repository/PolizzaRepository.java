package com.ges.gestione_polizze.repository;

import com.ges.gestione_polizze.entity.Polizza;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PolizzaRepository extends JpaRepository<Polizza, Long> {

    Optional<Polizza> findByNumero(String numero);

    boolean existsByNumero(String numero);
}