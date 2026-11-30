package com.sistemas.crud;

import com.sun.net.httpserver.HttpServer;
import java.net.*;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.client.RestClient;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
    "spring.datasource.url=jdbc:h2:mem:partidos;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver", "spring.datasource.username=sa",
    "spring.datasource.password=", "spring.jpa.hibernate.ddl-auto=create-drop",
    "eureka.client.enabled=false", "spring.cloud.config.enabled=false"
})
class PartidosApiTests {
    static final String LIGA = "{\"id\":1,\"nombre\":\"Liga\",\"pais\":\"Perú\"}";
    static final String LOCAL = "{\"id\":10,\"nombre\":\"Local\",\"liga\":" + LIGA + "}";
    static final String VISITANTE = "{\"id\":20,\"nombre\":\"Visitante\",\"liga\":" + LIGA + "}";
    static final HttpServer competiciones = servidor();
    @LocalServerPort int port;
    @Autowired RestClient.Builder builderSinBalanceo;

    static HttpServer servidor() {
        try {
            HttpServer servidor = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
            servidor.createContext("/", exchange -> {
                String ruta = exchange.getRequestURI().getPath();
                String json = switch (ruta) {
                    case "/api/ligas/1" -> LIGA;
                    case "/api/equipos/10" -> LOCAL;
                    case "/api/equipos/20" -> VISITANTE;
                    case "/api/ligas/1/equipos" -> "[" + LOCAL + "," + VISITANTE + "]";
                    default -> "{}";
                };
                byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "application/json;charset=UTF-8");
                exchange.sendResponseHeaders(200, bytes.length);
                try (var out = exchange.getResponseBody()) { out.write(bytes); }
            });
            servidor.start(); return servidor;
        } catch (Exception ex) { throw new IllegalStateException(ex); }
    }

    @DynamicPropertySource static void discovery(DynamicPropertyRegistry registry) {
        registry.add("spring.cloud.discovery.client.simple.instances.servicio-ligas-equipos[0].uri",
            () -> "http://localhost:" + competiciones.getAddress().getPort());
    }
    @AfterAll static void cerrar() { competiciones.stop(0); }

    @Test void registraConsultaYCalculaConHttpYBaseRealDePrueba() throws Exception {
        HttpClient cliente = HttpClient.newHttpClient();
        String json = "{\"idLiga\":1,\"idLocal\":10,\"idVisitante\":20,\"golesLocal\":2,\"golesVisitante\":1,\"fecha\":\"2026-10-20\"}";
        var creado = cliente.send(HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/partidos"))
            .header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(json)).build(), HttpResponse.BodyHandlers.ofString());
        assertEquals(201, creado.statusCode(), creado.body());
        assertTrue(creado.body().contains("\"nombre\":\"Local\""), creado.body());
        var partidos = cliente.send(HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/partidos/liga/1")).build(), HttpResponse.BodyHandlers.ofString());
        assertEquals(200, partidos.statusCode());
        assertTrue(partidos.body().contains("\"golesLocal\":2"));
        var tabla = cliente.send(HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/clasificacion/liga/1")).build(), HttpResponse.BodyHandlers.ofString());
        assertEquals(200, tabla.statusCode());
        assertTrue(tabla.body().contains("\"puntos\":3"), tabla.body());
    }

    @Test void builderPredeterminadoAdmiteLocalhostSinDescubrimiento() {
        String body = builderSinBalanceo.build().get().uri("http://localhost:" + competiciones.getAddress().getPort() + "/api/ligas/1").retrieve().body(String.class);
        assertEquals(LIGA, body);
    }
}
