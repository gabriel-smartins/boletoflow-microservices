package com.github.gabrielsmartins.boletoflow.dto;

import com.github.gabrielsmartins.boletoflow.entity.enums.StatusBoleto;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BoletoDTO {
    private String codigoBarras;

    private StatusBoleto statusBoleto;

    private LocalDateTime dataCriacao;

    private LocalDateTime dataAtualizacao;
}
