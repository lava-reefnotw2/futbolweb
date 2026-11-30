package com.sistemas.crud;

import java.util.List;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;

@Component
public class ClienteCompeticiones {
    private final RestClient cliente;
    public ClienteCompeticiones(@LoadBalanced RestClient.Builder builder) {
        cliente = builder.baseUrl("http://servicio-ligas-equipos").build();
    }
    private <T> T consultar(String ruta, ParameterizedTypeReference<T> tipo) {
        try {
            return cliente.get().uri(ruta).retrieve().body(tipo);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new IllegalArgumentException("La liga o el equipo solicitado no existe.");
        } catch (RestClientException | IllegalStateException ex) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "El servicio de ligas y equipos no está disponible.", ex);
        }
    }
    public Liga liga(Integer id) { return consultar("/api/ligas/" + id, new ParameterizedTypeReference<Liga>() {}); }
    public Equipo equipo(Integer id) { return consultar("/api/equipos/" + id, new ParameterizedTypeReference<Equipo>() {}); }
    public List<Equipo> equipos(Integer id) { return consultar("/api/ligas/" + id + "/equipos", new ParameterizedTypeReference<List<Equipo>>() {}); }
}

@Configuration
class ClienteHttpConfiguracion {
    // Eureka needs an ordinary HTTP builder for its literal localhost URL.
    @Bean @Primary
    RestClient.Builder restClientBuilder() {
        return RestClient.builder();
    }

    @Bean @LoadBalanced
    RestClient.Builder competicionesRestClientBuilder() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(3000);
        factory.setReadTimeout(5000);
        return RestClient.builder().requestFactory(factory);
    }
}
