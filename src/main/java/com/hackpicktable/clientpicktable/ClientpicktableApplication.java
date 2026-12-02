package com.hackpicktable.clientpicktable;

import static java.util.Arrays.stream;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

import io.github.cdimascio.dotenv.Dotenv;
import lombok.extern.slf4j.Slf4j;

@SpringBootApplication
@ConfigurationPropertiesScan
@Slf4j
public class ClientpicktableApplication {

	enum DotEnv {
		SPRING_AI_OPENAI_APIKEY,
		LOG_LEVEL_ROOT
	}

	static void main(String[] args) {
		dotEnvSafeCheck();
		SpringApplication.run(ClientpicktableApplication.class, args);
	}

	private static void dotEnvSafeCheck() {
		final var dotenv = Dotenv.configure()
				.ignoreIfMissing()
				.load();

		stream(DotEnv.values())
				.map(DotEnv::name)
				.filter(varName -> dotenv.get(varName, "").isEmpty())
				.findFirst()
				.ifPresent(varName -> {
					log.error("[Fatal] Missing or empty environment variable: {}", varName);
					System.exit(1);
				});
	}

}
