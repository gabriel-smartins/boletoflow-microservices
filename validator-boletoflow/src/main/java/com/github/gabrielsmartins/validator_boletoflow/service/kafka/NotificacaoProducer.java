package com.github.gabrielsmartins.validator_boletoflow.service.kafka;

import br.com.github.gabrielsmartins.avro.Boleto;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NotificacaoProducer {

    @Value("${api.kafka.topico-notificacao}")
    public String topico;

    private final KafkaTemplate<String, Boleto> kafkaTemplate;

    public void enviarNotificacao(Boleto boleto){
        kafkaTemplate.send(topico, boleto);
    }
}
