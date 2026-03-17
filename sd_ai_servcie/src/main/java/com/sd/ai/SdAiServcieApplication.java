package com.sd.ai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SdAiServcieApplication {

	public static void main(String[] args) {
		SpringApplication.run(SdAiServcieApplication.class, args);
	}

}
