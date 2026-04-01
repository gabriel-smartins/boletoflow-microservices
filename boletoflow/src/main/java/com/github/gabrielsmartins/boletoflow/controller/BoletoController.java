package com.github.gabrielsmartins.boletoflow.controller;

import com.github.gabrielsmartins.boletoflow.dto.BoletoDTO;
import com.github.gabrielsmartins.boletoflow.dto.BoletoRequestDTO;
import com.github.gabrielsmartins.boletoflow.service.BoletoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/boleto")
@RequiredArgsConstructor
public class BoletoController {

    private final BoletoService boletoService;

    @GetMapping("/{codigoBarras}")
    public ResponseEntity<BoletoDTO> buscarBoletoCodigoBarras(@PathVariable String codigoBarras) {
        BoletoDTO boletoDTO = boletoService.buscarBoletoPorCodigoBarras(codigoBarras);

        return ResponseEntity.ok(boletoDTO);
    }

    @PostMapping
    public ResponseEntity<BoletoDTO> salvar(@Valid @RequestBody BoletoRequestDTO request) {
        BoletoDTO boleto = boletoService.salvar(request.getCodigoBarras());

        return ResponseEntity.status(HttpStatus.CREATED).body(boleto);
    }


}
