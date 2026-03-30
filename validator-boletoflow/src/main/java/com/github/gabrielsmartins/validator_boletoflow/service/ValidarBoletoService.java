package com.github.gabrielsmartins.validator_boletoflow.service;

import com.github.gabrielsmartins.validator_boletoflow.entity.Boleto;
import com.github.gabrielsmartins.validator_boletoflow.entity.enums.StatusBoleto;
import com.github.gabrielsmartins.validator_boletoflow.repository.BoletoRepository;
import com.github.gabrielsmartins.validator_boletoflow.service.kafka.NotificacaoProducer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

import static com.github.gabrielsmartins.validator_boletoflow.mapper.BoletoMapper.toAvro;

@Service
@RequiredArgsConstructor
public class ValidarBoletoService {

    private final BoletoRepository boletoRepository;
    private final NotificacaoProducer notificacaoProducer;
    private final PagarBoletoService pagarBoletoService;

    public void validar(Boleto boleto) {

        var codigo = Integer.parseInt(boleto.getCodigoBarras().substring(0, 1));

        if (codigo % 2 == 0) {
            complementarBoletoErro(boleto);
            boletoRepository.save(boleto);
            notificacaoProducer.enviarNotificacao(toAvro(boleto));
        } else {
            complementarBoletoSucedido(boleto);
            boletoRepository.save(boleto);
            notificacaoProducer.enviarNotificacao(toAvro(boleto));
            pagarBoletoService.pagar(boleto);
        }
    }

    private void complementarBoletoErro(Boleto boleto) {
        boleto.setDataCriacao(LocalDateTime.now());
        boleto.setDataAtualizacao(LocalDateTime.now());
        boleto.setStatusBoleto(StatusBoleto.ERRO_VALIDACAO);
    }

    private void complementarBoletoSucedido(Boleto boleto) {
        boleto.setDataCriacao(LocalDateTime.now());
        boleto.setDataAtualizacao(LocalDateTime.now());
        boleto.setStatusBoleto(StatusBoleto.VALIDADO);
    }
}
