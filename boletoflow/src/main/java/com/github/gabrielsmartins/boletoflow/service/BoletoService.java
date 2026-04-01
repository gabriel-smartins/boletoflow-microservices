package com.github.gabrielsmartins.boletoflow.service;

import com.github.gabrielsmartins.boletoflow.controller.exception.BoletoPagamentoDuplicadoException;
import com.github.gabrielsmartins.boletoflow.controller.exception.ResourceNotFoundException;
import com.github.gabrielsmartins.boletoflow.dto.BoletoDTO;
import com.github.gabrielsmartins.boletoflow.entity.Boleto;
import com.github.gabrielsmartins.boletoflow.entity.enums.StatusBoleto;
import com.github.gabrielsmartins.boletoflow.repository.BoletoRepository;
import com.github.gabrielsmartins.boletoflow.service.kafka.BoletoProducer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

import static com.github.gabrielsmartins.boletoflow.mapper.BoletoMapper.toAvro;
import static com.github.gabrielsmartins.boletoflow.mapper.BoletoMapper.toDTO;

@Service
@RequiredArgsConstructor
public class BoletoService {
    private final BoletoRepository boletoRepository;

    private final BoletoProducer boletoProducer;

    public BoletoDTO salvar(String codigoBarras) {
        var boleto = boletoRepository.findByCodigoBarras(codigoBarras);

        if (boleto.isPresent()) {
            throw new BoletoPagamentoDuplicadoException("Já existe uma solicitação de pagamento para esse boleto.");
        }

        var boletoEntity = Boleto
                .builder()
                .codigoBarras(codigoBarras)
                .statusBoleto(StatusBoleto.INICIALIZADO)
                .dataCriacao(LocalDateTime.now())
                .dataAtualizacao(LocalDateTime.now())
                .build();

        boletoRepository.save(boletoEntity);
        boletoProducer.enviarMensagem(toAvro(boletoEntity));

        return toDTO(boletoEntity);
    }

    public void atualizar(Boleto boleto) {
        Boleto boletoAtual = recuperarBoleto(boleto.getCodigoBarras());

        boletoAtual.setStatusBoleto(boleto.getStatusBoleto());
        boletoAtual.setDataAtualizacao(LocalDateTime.now());

        boletoRepository.save(boletoAtual);
    }

    public BoletoDTO buscarBoletoPorCodigoBarras(String codigoBarras) {
        return toDTO(recuperarBoleto(codigoBarras));
    }

    private Boleto recuperarBoleto(String codigoBarras) {
        return boletoRepository.findByCodigoBarras(codigoBarras)
                .orElseThrow(() -> new ResourceNotFoundException("Boleto não encontrado"));
    }

}
