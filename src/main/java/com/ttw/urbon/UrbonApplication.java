package com.ttw.urbon;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.EnableAsync;


@EnableAsync
@SpringBootApplication
@EnableScheduling
public class UrbonApplication {

	public static void main(String[] args) {
		SpringApplication.run(UrbonApplication.class, args);
	}

}
