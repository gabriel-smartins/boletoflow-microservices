package com.github.gabrielsmartins.validator_boletoflow.mapper;

import com.github.gabrielsmartins.validator_boletoflow.entity.Boleto;
import com.github.gabrielsmartins.validator_boletoflow.entity.enums.StatusBoleto;

public class BoletoMapper {

    public static Boleto toEntity(br.com.github.gabrielsmartins.avro.Boleto boleto) {
        return Boleto.builder()
                .codigoBarras(boleto.getCodigoBarras().toString())
                .statusBoleto(StatusBoleto.valueOf(boleto.getStatusBoleto().toString()))
                .build();
    }

    public static br.com.github.gabrielsmartins.avro.Boleto toAvro(Boleto boleto) {
        return br.com.github.gabrielsmartins.avro.Boleto.newBuilder()
                .setCodigoBarras(boleto.getCodigoBarras())
                .setStatusBoleto(boleto.getStatusBoleto().toString())
                .build();
    }
}
