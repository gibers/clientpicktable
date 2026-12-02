package com.hackpicktable.clientpicktable.restcall;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class PublicIpClient {

	private final RestClient restClient;

	public PublicIpClient(RestClient.Builder restClientBuilder) {
		this.restClient = restClientBuilder.build();
	}

	public String getPublicIp() {
		try {
			String publicIp = restClient.get()
					.uri("https://api.ipify.org")
					.retrieve()
					.body(String.class);
			String publicIP = publicIp == null ? "indisponible" : publicIp.trim();
			log.debug("Adresse IP publique de l'hôte Spring Boot: {}", publicIP);
			return publicIP;
		} catch (RestClientException exception) {
			log.debug("Impossible de récupérer l'adresse IP publique de l'hôte Spring Boot", exception);
		}
		return "indisponible";
	}
}
