package com.github.gabrielsmartins.validator_boletoflow.service.kafka;

import br.com.github.gabrielsmartins.avro.Boleto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;

@Service
public class BoletoConsumer {

    private static final Logger LOG = LoggerFactory.getLogger(BoletoConsumer.class);

    @KafkaListener(topics = "${api.kafka.topico-boleto}", groupId = "${spring.kafka.consumer.group-id}" )
    public void consomeBoleto(Boleto boleto, Acknowledgment acknowledgment) {
        LOG.info("Console Boleto: {}", boleto);
        acknowledgment.acknowledge();
    }
}
