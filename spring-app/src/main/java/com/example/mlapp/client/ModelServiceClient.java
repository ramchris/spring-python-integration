package com.example.mlapp.client;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import com.example.mlapp.config.CacheConfig;
import com.example.mlapp.dto.Dtos.ModelInfo;
import com.example.mlapp.dto.Dtos.PredictRequest;
import com.example.mlapp.dto.Dtos.PredictResponse;
import com.example.mlapp.dto.Dtos.TrainRequest;

import reactor.core.publisher.Mono;

/** Thin HTTP client for the Python FastAPI model service. */
@Component
public class ModelServiceClient {

    private final WebClient client;

    public ModelServiceClient(WebClient modelWebClient) {
        this.client = modelWebClient;
    }

    public Mono<PredictResponse> predict(PredictRequest request) {
        return client.post().uri("/predict")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(PredictResponse.class)
                .onErrorMap(WebClientResponseException.class,
                        e -> new ModelServiceException("Model service call failed: " + e.getMessage(), e));
    }

    @CacheEvict(value = CacheConfig.MODEL_INFO_CACHE, allEntries = true)
    public Mono<ModelInfo> train(TrainRequest request) {
        var body = request == null ? new TrainRequest(null, null) : request;
        return client.post().uri("/train")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(ModelInfo.class)
                .onErrorMap(WebClientResponseException.class,
                        e -> new ModelServiceException("Model service call failed: " + e.getMessage(), e));
    }

    @Cacheable(CacheConfig.MODEL_INFO_CACHE)
    public Mono<ModelInfo> modelInfo() {
        return client.get().uri("/model")
                .retrieve()
                .bodyToMono(ModelInfo.class)
                .onErrorMap(WebClientResponseException.class,
                        e -> new ModelServiceException("Model service call failed: " + e.getMessage(), e));
    }

    public static class ModelServiceException extends RuntimeException {
        public ModelServiceException(String msg, Throwable cause) { super(msg, cause); }
    }
}
