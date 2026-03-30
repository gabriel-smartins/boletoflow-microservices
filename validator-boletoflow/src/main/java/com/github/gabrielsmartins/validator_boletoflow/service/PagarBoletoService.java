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
public class PagarBoletoService {

    private final BoletoRepository boletoRepository;
    private final NotificacaoProducer  notificacaoProducer;

    public void pagar(Boleto boleto){
        String codigoBarrasNumeros = boleto.getCodigoBarras().replaceAll("[^0-9]", "");

        if(codigoBarrasNumeros.length() > 47){
            complementarBoletoErro(boleto);
        } else {
            complementarBoletoSucedido(boleto);
        }
        boletoRepository.save(boleto);
        notificacaoProducer.enviarNotificacao(toAvro(boleto));
    }

    private void complementarBoletoErro(Boleto boleto){
        boleto.setDataAtualizacao(LocalDateTime.now());
        boleto.setStatusBoleto(StatusBoleto.ERRO_PAGAMENTO);
    }

    private void complementarBoletoSucedido(Boleto boleto){
        boleto.setDataAtualizacao(LocalDateTime.now());
        boleto.setStatusBoleto(StatusBoleto.PAGO);
    }
}
