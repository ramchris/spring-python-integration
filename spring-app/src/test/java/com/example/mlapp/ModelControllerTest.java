package com.example.mlapp;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.ApplicationContext;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;

import com.example.mlapp.client.ModelServiceClient;
import com.example.mlapp.dto.Dtos.PredictResponse;

import reactor.core.publisher.Mono;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class ModelControllerTest {

    @LocalServerPort int port;
    @MockitoBean ModelServiceClient client;

    WebTestClient webClient;

    @BeforeEach
    void setup() {
        webClient = WebTestClient.bindToServer()
                .baseUrl("http://localhost:" + port)
                .build();
    }

    @Test
    void predictReturnsModelResponse() {
        when(client.predict(any())).thenReturn(
                Mono.just(new PredictResponse("setosa", 0, Map.of("setosa", 1.0))));

        webClient.post().uri("/api/model/predict")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                    {"sepal_length":5.1,"sepal_width":3.5,"petal_length":1.4,"petal_width":0.2}
                    """)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.label").isEqualTo("setosa");
    }

    @Test
    void invalidInputIsRejected() {
        webClient.post().uri("/api/model/predict")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"sepal_length\":-1}")
                .exchange()
                .expectStatus().isBadRequest();
    }
}
