package com.github.gabrielsmartins.boletoflow.service.kafka;

import com.github.gabrielsmartins.boletoflow.dto.BoletoDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BoletoProducer {
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${api.kafka.topico-boleto}")
    private String topico;

    public void enviarMensagem(BoletoDTO boleto) {
        kafkaTemplate.send(topico, boleto);
    }
}
