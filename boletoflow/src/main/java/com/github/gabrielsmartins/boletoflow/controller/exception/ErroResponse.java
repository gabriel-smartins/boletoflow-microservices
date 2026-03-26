package com.github.gabrielsmartins.boletoflow.controller.exception;

import lombok.*;

import java.util.Date;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ErroResponse {
    private String erro;
    private Integer codigo;
    private Date timestamp;
    private String path;

}
