package com.github.gabrielsmartins.validator_boletoflow.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class TopicoConfig {

    @Value("${api.kafka.topico-notificacao}")
    public String notificacaoTopico;

    @Bean
    public NewTopic notificacaoTopico(){
        return TopicBuilder.name(notificacaoTopico).build();
    }
}
