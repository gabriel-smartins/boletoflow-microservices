package com.github.gabrielsmartins.boletoflow.service.kafka;

import br.com.github.gabrielsmartins.avro.Boleto;
import com.github.gabrielsmartins.boletoflow.service.BoletoService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

import static com.github.gabrielsmartins.boletoflow.mapper.BoletoMapper.toEntity;

@Service
@RequiredArgsConstructor
public class NotificacaoConsumer {

    private final Logger logger = LoggerFactory.getLogger(NotificacaoConsumer.class);

    private final BoletoService boletoService;

    @KafkaListener(topics = "${api.kafka.topico-notificacao}")
    public void consumer(@Payload Boleto boleto) {
        logger.info("Consumer received Boleto: {}", boleto);
        boletoService.atualizar(toEntity(boleto));
    }
}
