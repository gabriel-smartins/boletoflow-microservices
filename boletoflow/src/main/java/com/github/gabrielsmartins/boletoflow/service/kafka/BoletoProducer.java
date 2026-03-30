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
        kafkaTemplate.send(topico, getKey(boleto), boleto);
    }

    private String getKey(Boleto boleto) {
        if (boleto.getCodigoBarras().toString().charAt(0) == '2') {
            return "chave1";
        }
        return "chave2";
    }
}
