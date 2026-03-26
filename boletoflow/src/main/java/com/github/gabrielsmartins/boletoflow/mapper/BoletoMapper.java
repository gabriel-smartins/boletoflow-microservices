package com.github.gabrielsmartins.boletoflow.mapper;

import com.github.gabrielsmartins.boletoflow.dto.BoletoDTO;
import com.github.gabrielsmartins.boletoflow.entity.Boleto;

public class BoletoMapper {

    public static BoletoDTO toDTO(Boleto boleto){
        return BoletoDTO
                .builder()
                .codigoBarras(boleto.getCodigoBarras())
                .statusBoleto(boleto.getStatusBoleto())
                .dataCriacao(boleto.getDataCriacao())
                .dataAtualizacao(boleto.getDataAtualizacao())
                .build();
    }
}
