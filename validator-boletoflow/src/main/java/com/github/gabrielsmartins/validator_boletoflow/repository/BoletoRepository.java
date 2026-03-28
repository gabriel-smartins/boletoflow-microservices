package com.github.gabrielsmartins.validator_boletoflow.repository;

import com.github.gabrielsmartins.validator_boletoflow.entity.Boleto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BoletoRepository extends JpaRepository<Boleto, Long> {
}
