package com.github.gabrielsmartins.validator_boletoflow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafka;

@SpringBootApplication
public class ValidatorBoletoflowApplication {

	public static void main(String[] args) {
		SpringApplication.run(ValidatorBoletoflowApplication.class, args);
	}

}
