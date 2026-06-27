package com.mikels.citasaludservice.adapter.in.rest;

import com.mikels.citasaludservice.adapter.in.rest.generated.model.DisponibilidadResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.NoOpResponseErrorHandler;
import org.springframework.web.client.RestTemplate;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class DisponibilidadControllerIT {

    @LocalServerPort
    private int port;

    private RestTemplate restTemplate;

    @BeforeEach
    void setUp() {
        restTemplate = new RestTemplate();
        // Never throw on HTTP error status codes — mimics TestRestTemplate behaviour
        restTemplate.setErrorHandler(new NoOpResponseErrorHandler());
    }

    private String url(String path) {
        return "http://localhost:" + port + "/api/v1" + path;
    }

    @Test
    void should_return_200_with_franjas_when_slots_exist() {
        // When (seed data has franjas for next 5 days)
        ResponseEntity<DisponibilidadResponse> response =
                restTemplate.getForEntity(url("/disponibilidad"), DisponibilidadResponse.class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getFranjas()).isNotEmpty();
        assertThat(response.getBody().getMensaje()).isNull();
        assertThat(response.getBody().getFechaDesde()).isNotNull();
        assertThat(response.getBody().getFechaHasta()).isNotNull();
    }

    @Test
    void should_return_200_with_empty_franjas_and_message_when_no_slots() {
        // When — far future range with no seed data
        ResponseEntity<DisponibilidadResponse> response = restTemplate.getForEntity(
                url("/disponibilidad?fechaDesde=2030-01-01&fechaHasta=2030-01-07"),
                DisponibilidadResponse.class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getFranjas()).isEmpty();
        assertThat(response.getBody().getMensaje()).isNotNull().isNotBlank();
    }

    @Test
    void should_return_200_without_authentication() {
        // When — no auth header sent
        ResponseEntity<DisponibilidadResponse> response =
                restTemplate.getForEntity(url("/disponibilidad"), DisponibilidadResponse.class);

        // Then — must not be 401 or 403
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void should_return_400_when_fechaHasta_is_before_fechaDesde() {
        // When
        ResponseEntity<String> response = restTemplate.getForEntity(
                url("/disponibilidad?fechaDesde=2026-07-10&fechaHasta=2026-07-05"),
                String.class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void should_respond_within_5_seconds_for_7_day_window() {
        // Given
        long start = System.currentTimeMillis();

        // When
        restTemplate.getForEntity(url("/disponibilidad"), DisponibilidadResponse.class);

        // Then (SC-001)
        long elapsed = System.currentTimeMillis() - start;
        assertThat(elapsed).isLessThan(5_000L);
    }
}
