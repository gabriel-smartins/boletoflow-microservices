package com.github.gabrielsmartins.boletoflow.mapper;

import com.github.gabrielsmartins.boletoflow.dto.BoletoDTO;
import com.github.gabrielsmartins.boletoflow.entity.Boleto;
import com.github.gabrielsmartins.boletoflow.entity.enums.StatusBoleto;

public class BoletoMapper {

    public static BoletoDTO toDTO(Boleto boleto) {
        return BoletoDTO
                .builder()
                .codigoBarras(boleto.getCodigoBarras())
                .statusBoleto(boleto.getStatusBoleto())
                .dataCriacao(boleto.getDataCriacao())
                .dataAtualizacao(boleto.getDataAtualizacao())
                .build();
    }

    public static br.com.github.gabrielsmartins.avro.Boleto toAvro(Boleto boleto) {
        return br.com.github.gabrielsmartins.avro.Boleto
                .newBuilder()
                .setCodigoBarras(boleto.getCodigoBarras())
                .setStatusBoleto(boleto.getStatusBoleto().toString())
                .build();
    }

    public static Boleto toEntity(br.com.github.gabrielsmartins.avro.Boleto avro) {
        return Boleto
                .builder()
                .codigoBarras(avro.getCodigoBarras().toString())
                .statusBoleto(converterStatus(avro.getStatusBoleto()))
                .build();
    }

    private static StatusBoleto converterStatus(CharSequence statusAvro) {
        if (statusAvro == null || statusAvro.toString().isBlank()) {
            return null;
        }

        try {
            return StatusBoleto.valueOf(statusAvro.toString().toUpperCase());
        } catch (IllegalArgumentException e) {

            throw new IllegalArgumentException("Status de boleto inválido recebido do Kafka: " + statusAvro);
        }
    }
}
