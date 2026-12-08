package com.bisontx;

import com.bisontx.common.service.AlmacenamientoImagenService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BisonTxApplication implements CommandLineRunner {

	private final AlmacenamientoImagenService almacenamientoImagenService;

	public BisonTxApplication(AlmacenamientoImagenService almacenamientoImagenService) {
		this.almacenamientoImagenService = almacenamientoImagenService;
	}

	public static void main(String[] args) {
		SpringApplication.run(BisonTxApplication.class, args);
	}

	@Override
	public void run(String... args) {
		almacenamientoImagenService.asegurarDirectorios();
	}

}
