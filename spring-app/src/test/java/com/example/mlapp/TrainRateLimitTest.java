package com.example.mlapp;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.mlapp.client.ModelServiceClient;

/** Full context so the Resilience4j aspect is active; limit lowered to 2 calls per window. */
@SpringBootTest(properties = {
        "resilience4j.ratelimiter.instances.train.limit-for-period=2",
        "resilience4j.ratelimiter.instances.train.limit-refresh-period=1h"
})
@AutoConfigureMockMvc
class TrainRateLimitTest {

    @Autowired MockMvc mvc;
    @MockitoBean ModelServiceClient client;

    @Test
    void trainIsRejectedWith429OnceLimitIsExceeded() throws Exception {
        when(client.train(any())).thenReturn(null);

        mvc.perform(post("/api/model/train")).andExpect(status().isOk());
        mvc.perform(post("/api/model/train")).andExpect(status().isOk());
        mvc.perform(post("/api/model/train"))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.title").value("Too many training requests"));
    }
}
