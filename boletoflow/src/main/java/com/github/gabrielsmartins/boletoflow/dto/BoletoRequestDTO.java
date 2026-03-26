package com.github.gabrielsmartins.boletoflow.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BoletoRequestDTO {
    @NotNull(message = "precisa ser informado")
    @NotEmpty(message = "não pode estar vazio")
    private String codigoBarras;
}
