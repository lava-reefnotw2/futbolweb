package com.sistemas.crud;

import java.net.URI;
import java.net.http.*;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
    "spring.datasource.url=jdbc:h2:mem:competiciones;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver", "spring.datasource.username=sa",
    "spring.datasource.password=", "spring.jpa.hibernate.ddl-auto=create-drop",
    "eureka.client.enabled=false", "spring.cloud.config.enabled=false"
})
class CompeticionesTests {
    @LocalServerPort int port;
    @Test
    void publicaLigasEquiposYErrores404() throws Exception {
        HttpClient cliente = HttpClient.newHttpClient();
        for (String ruta : new String[]{"/api/ligas", "/api/ligas/1", "/api/ligas/1/equipos", "/api/equipos/1"}) {
            var respuesta = cliente.send(HttpRequest.newBuilder(URI.create("http://localhost:" + port + ruta)).build(), HttpResponse.BodyHandlers.ofString());
            assertEquals(200, respuesta.statusCode(), ruta);
            assertTrue(respuesta.body().contains("nombre"));
        }
        var ausente = cliente.send(HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/ligas/99999")).build(), HttpResponse.BodyHandlers.ofString());
        assertEquals(404, ausente.statusCode());
    }
}
