package com.github.gabrielsmartins.boletoflow.controller.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;

import java.util.Date;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BoletoPagamentoDuplicadoException.class)
    public ResponseEntity<Object> handleException(BoletoPagamentoDuplicadoException exception, WebRequest request) {

        var response = ErroResponse.builder()
                .erro(exception.getMessage())
                .codigo(HttpStatus.CONFLICT.value())
                .timestamp(new Date())
                .path(request.getDescription(false))
                .build();

        return new ResponseEntity<>(response, HttpStatus.CONFLICT);
    }
}
