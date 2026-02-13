package com.sugarfit.starter.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sugarfit.starter.model.ExampleRequest;
import com.sugarfit.starter.model.ExampleResponse;
import com.sugarfit.starter.service.ExampleService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ExampleController.class)
class ExampleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ExampleService exampleService;

    @Test
    void processExample_withValidRequest_returnsSuccess() throws Exception {
        ExampleRequest request = ExampleRequest.builder()
                .userId("123")
                .value(42)
                .build();

        ExampleResponse mockResponse = ExampleResponse.builder()
                .status("SUCCESS")
                .requestId("test-request-id")
                .build();

        when(exampleService.process(any(ExampleRequest.class))).thenReturn(mockResponse);

        mockMvc.perform(post("/example")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.requestId").value("test-request-id"));
    }

    @Test
    void processExample_withMissingUserId_returnsBadRequest() throws Exception {
        String invalidJson = "{\"value\": 42}";

        mockMvc.perform(post("/example")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"));
    }

    @Test
    void processExample_withMissingValue_returnsBadRequest() throws Exception {
        String invalidJson = "{\"userId\": \"123\"}";

        mockMvc.perform(post("/example")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"));
    }

    @Test
    void processExample_withMalformedJson_returnsBadRequest() throws Exception {
        String malformedJson = "{invalid json}";

        mockMvc.perform(post("/example")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(malformedJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INVALID_REQUEST"));
    }
}
