package com.futbol.config;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
	webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
	properties = {
		"spring.profiles.active=native",
		"spring.cloud.config.server.native.search-locations=file:../config-repo"
	}
)
class ConfigServerApplicationTests {

	@LocalServerPort
	int port;

	@Test
	void sirveConfiguracionDeLosMicroservicios() throws Exception {
		HttpClient cliente = HttpClient.newHttpClient();
		var respuesta = cliente.send(
			HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/servicio-partidos/default")).build(),
			HttpResponse.BodyHandlers.ofString()
		);
		assertEquals(200, respuesta.statusCode(), respuesta.body());
		assertTrue(respuesta.body().contains("futbol.clasificacion.puntos-victoria"), respuesta.body());
	}

}
