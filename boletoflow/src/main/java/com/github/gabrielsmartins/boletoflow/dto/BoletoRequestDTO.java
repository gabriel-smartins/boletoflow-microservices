package com.github.gabrielsmartins.boletoflow.dto;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BoletoRequestDTO {
    private String codigoBarras;
}
