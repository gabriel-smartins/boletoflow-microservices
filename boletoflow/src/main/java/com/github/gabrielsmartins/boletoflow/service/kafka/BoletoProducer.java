package com.github.gabrielsmartins.boletoflow.service.kafka;

import br.com.github.gabrielsmartins.avro.Boleto;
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

    public void enviarMensagem(Boleto boleto) {
        kafkaTemplate.send(topico, boleto);
    }
}
