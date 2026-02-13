package com.sugarfit.starter.controller;

import com.sugarfit.starter.model.HealthResponse;
import com.sugarfit.starter.service.HealthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(HealthController.class)
class HealthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private HealthService healthService;

    @Test
    void health_returnsOkWithHealthStatus() throws Exception {
        HealthResponse mockResponse = HealthResponse.builder()
                .status("UP")
                .version("1.0.0")
                .timestamp(Instant.parse("2024-01-01T00:00:00Z"))
                .build();

        when(healthService.getHealth()).thenReturn(mockResponse);

        mockMvc.perform(get("/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.version").value("1.0.0"));
    }
}
