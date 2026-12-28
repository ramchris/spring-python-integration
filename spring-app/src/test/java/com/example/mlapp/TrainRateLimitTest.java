package com.example.mlapp;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;

import com.example.mlapp.client.ModelServiceClient;
import com.example.mlapp.dto.Dtos.ModelInfo;

import reactor.core.publisher.Mono;

/** Full context so the Resilience4j aspect is active; limit lowered to 2 calls per window. */
@SpringBootTest(
        webEnvironment = WebEnvironment.RANDOM_PORT,
        properties = {
                "resilience4j.ratelimiter.instances.train.limit-for-period=2",
                "resilience4j.ratelimiter.instances.train.limit-refresh-period=1h"
        })
class TrainRateLimitTest {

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
    void trainIsRejectedWith429OnceLimitIsExceeded() {
        when(client.train(any())).thenReturn(Mono.just(
                new ModelInfo("rf", "iris", null, null, 100, 5, 0.95, "2024-01-01")));

        webClient.post().uri("/api/model/train").exchange().expectStatus().isOk();
        webClient.post().uri("/api/model/train").exchange().expectStatus().isOk();
        webClient.post().uri("/api/model/train")
                .exchange()
                .expectStatus().isEqualTo(429)
                .expectBody()
                .jsonPath("$.title").isEqualTo("Too many training requests");
    }
}
