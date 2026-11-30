package com.sistemas.crud;

import com.sun.net.httpserver.HttpServer;
import java.net.*;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = {"eureka.client.enabled=false", "spring.cloud.loadbalancer.cache.enabled=false", "spring.cloud.config.enabled=false"})
class GatewayRutasTests {
    static final HttpServer ligas = servidor("ligas");
    static final HttpServer partidos = servidor("partidos");
    @LocalServerPort int port;

    static HttpServer servidor(String servicio) {
        try {
            HttpServer servidor = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
            servidor.createContext("/", exchange -> {
                String cuerpo = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                byte[] respuesta = (servicio + "|" + exchange.getRequestMethod() + "|" + exchange.getRequestURI() + "|" + cuerpo).getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "text/plain;charset=UTF-8");
                exchange.sendResponseHeaders(exchange.getRequestMethod().equals("POST") ? 201 : 200, respuesta.length);
                try (var out = exchange.getResponseBody()) { out.write(respuesta); }
            });
            servidor.start(); return servidor;
        } catch (Exception ex) { throw new IllegalStateException(ex); }
    }

    @DynamicPropertySource
    static void servicios(DynamicPropertyRegistry registro) throws Exception {
        // Spring replaces route lists as a whole when overriding their properties.
        // Load the actual routes before substituting only the test server URLs.
        java.util.Properties properties = new java.util.Properties();
        try (var input = GatewayRutasTests.class.getResourceAsStream("/application.properties")) {
            properties.load(input);
        }
        properties.stringPropertyNames().stream()
                .filter(key -> key.startsWith("spring.cloud.gateway.server.webmvc.routes["))
                .forEach(key -> registro.add(key, () -> properties.getProperty(key)));
        registro.add("spring.cloud.gateway.server.webmvc.routes[0].uri", () -> "http://localhost:" + ligas.getAddress().getPort());
        registro.add("spring.cloud.gateway.server.webmvc.routes[1].uri", () -> "http://localhost:" + partidos.getAddress().getPort());
    }

    @AfterAll static void cerrar() { ligas.stop(0); partidos.stop(0); }

    @Test
    void sirveWebYEnrutaConsultasPorHttp() throws Exception {
        HttpClient cliente = HttpClient.newHttpClient();
        var pagina = cliente.send(HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/")).build(), HttpResponse.BodyHandlers.ofString());
        assertEquals(200, pagina.statusCode());
        assertTrue(pagina.body().contains("<html"));
        for (String ruta : new String[]{"/api/ligas", "/api/ligas/1/equipos", "/api/equipos/1", "/api/partidos/liga/1", "/api/clasificacion/liga/1", "/api/clasificaciones/liga/1"}) {
            var respuesta = cliente.send(HttpRequest.newBuilder(URI.create("http://localhost:" + port + ruta + "?prueba=1")).build(), HttpResponse.BodyHandlers.ofString());
            String servicio = ruta.startsWith("/api/ligas") || ruta.startsWith("/api/equipos") ? "ligas" : "partidos";
            assertEquals(200, respuesta.statusCode(), ruta);
            assertEquals(servicio + "|GET|" + ruta + "?prueba=1|", respuesta.body());
        }
    }

    @Test
    void reenviaPostConCuerpoYConserva201() throws Exception {
        String cuerpo = "{\"idLiga\":1,\"idLocal\":10,\"idVisitante\":20,\"golesLocal\":2,\"golesVisitante\":1}";
        var respuesta = HttpClient.newHttpClient().send(HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/partidos"))
            .header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(cuerpo)).build(), HttpResponse.BodyHandlers.ofString());
        assertEquals(201, respuesta.statusCode());
        assertEquals("partidos|POST|/api/partidos|" + cuerpo, respuesta.body());
    }
}
