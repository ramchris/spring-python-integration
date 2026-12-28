package com.example.mlapp.controller;

import java.util.concurrent.TimeUnit;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.support.WebExchangeBindException;

import com.example.mlapp.client.ModelServiceClient;
import com.example.mlapp.client.ModelServiceClient.ModelServiceException;
import com.example.mlapp.dto.Dtos.ModelInfo;
import com.example.mlapp.dto.Dtos.PredictRequest;
import com.example.mlapp.dto.Dtos.PredictResponse;
import com.example.mlapp.dto.Dtos.TrainRequest;

import io.github.resilience4j.ratelimiter.RequestNotPermitted;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import jakarta.validation.Valid;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/model")
public class ModelController {

    private final ModelServiceClient modelService;

    public ModelController(ModelServiceClient modelService) {
        this.modelService = modelService;
    }

    @PostMapping("/predict")
    public Mono<ResponseEntity<PredictResponse>> predict(@Valid @RequestBody PredictRequest request) {
        return modelService.predict(request)
                .map(r -> ResponseEntity.ok()
                        .cacheControl(CacheControl.noStore())
                        .body(r));
    }

    @PostMapping("/train")
    @RateLimiter(name = "train")
    public Mono<ResponseEntity<ModelInfo>> train(@Valid @RequestBody(required = false) TrainRequest request) {
        return modelService.train(request)
                .map(r -> ResponseEntity.ok()
                        .cacheControl(CacheControl.noStore())
                        .body(r));
    }

    @GetMapping
    public Mono<ResponseEntity<ModelInfo>> info() {
        return modelService.modelInfo()
                .map(r -> ResponseEntity.ok()
                        .cacheControl(CacheControl.maxAge(60, TimeUnit.SECONDS).cachePublic())
                        .body(r));
    }

    @ExceptionHandler(ModelServiceException.class)
    ProblemDetail handleModelServiceError(ModelServiceException e) {
        var pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY, e.getMessage());
        pd.setTitle("Model service unavailable");
        return pd;
    }

    @ExceptionHandler(RequestNotPermitted.class)
    ProblemDetail handleRateLimited(RequestNotPermitted e) {
        var pd = ProblemDetail.forStatusAndDetail(HttpStatus.TOO_MANY_REQUESTS, e.getMessage());
        pd.setTitle("Too many training requests");
        return pd;
    }

    @ExceptionHandler(WebExchangeBindException.class)
    public ResponseEntity<String> handleValidationException(WebExchangeBindException ex) {
        FieldError error = ex.getBindingResult().getFieldError("quantity");
        if (error != null) {
            String field = error.getField();
            String code = error.getCode();
            return ResponseEntity.badRequest().body(field + " validation failed: " + code);
        }
        return ResponseEntity.badRequest().body("Validation failed");
    }
}
