package com.sugarfit.starter.service;

import com.sugarfit.starter.model.ExampleRequest;
import com.sugarfit.starter.model.ExampleResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExampleServiceTest {

    private ExampleService exampleService;
    private IdempotencyService idempotencyService;

    @BeforeEach
    void setUp() {
        idempotencyService = new IdempotencyService();
        exampleService = new ExampleService(idempotencyService);
    }

    @Test
    void process_returnsSuccessWithRequestId() {
        ExampleRequest request = ExampleRequest.builder()
                .userId("123")
                .value(42)
                .build();

        ExampleResponse response = exampleService.process(request);

        assertThat(response.getStatus()).isEqualTo("SUCCESS");
        assertThat(response.getRequestId()).isNotNull();
    }

    @Test
    void process_sameUserIdAndValue_returnsSameRequestId() {
        ExampleRequest request1 = ExampleRequest.builder()
                .userId("123")
                .value(42)
                .build();

        ExampleRequest request2 = ExampleRequest.builder()
                .userId("123")
                .value(42)
                .build();

        ExampleResponse response1 = exampleService.process(request1);
        ExampleResponse response2 = exampleService.process(request2);

        assertThat(response1.getRequestId()).isEqualTo(response2.getRequestId());
        assertThat(response1.getStatus()).isEqualTo("SUCCESS");
        assertThat(response2.getStatus()).isEqualTo("SUCCESS");
    }

    @Test
    void process_sameUserIdDifferentValue_returnsDifferentRequestId() {
        ExampleRequest request1 = ExampleRequest.builder()
                .userId("123")
                .value(42)
                .build();

        ExampleRequest request2 = ExampleRequest.builder()
                .userId("123")
                .value(99)
                .build();

        ExampleResponse response1 = exampleService.process(request1);
        ExampleResponse response2 = exampleService.process(request2);

        assertThat(response1.getRequestId()).isNotEqualTo(response2.getRequestId());
    }

    @Test
    void process_differentUserIdSameValue_returnsDifferentRequestId() {
        ExampleRequest request1 = ExampleRequest.builder()
                .userId("user-a")
                .value(42)
                .build();

        ExampleRequest request2 = ExampleRequest.builder()
                .userId("user-b")
                .value(42)
                .build();

        ExampleResponse response1 = exampleService.process(request1);
        ExampleResponse response2 = exampleService.process(request2);

        assertThat(response1.getRequestId()).isNotEqualTo(response2.getRequestId());
    }

    @Test
    void process_differentUserIdAndValue_returnsDifferentRequestId() {
        ExampleRequest request1 = ExampleRequest.builder()
                .userId("user-a")
                .value(10)
                .build();

        ExampleRequest request2 = ExampleRequest.builder()
                .userId("user-b")
                .value(20)
                .build();

        ExampleResponse response1 = exampleService.process(request1);
        ExampleResponse response2 = exampleService.process(request2);

        assertThat(response1.getRequestId()).isNotEqualTo(response2.getRequestId());
    }

    @Test
    void process_multipleCallsWithSameInput_allReturnSameRequestId() {
        ExampleRequest request = ExampleRequest.builder()
                .userId("user-123")
                .value(100)
                .build();

        ExampleResponse response1 = exampleService.process(request);
        ExampleResponse response2 = exampleService.process(request);
        ExampleResponse response3 = exampleService.process(request);

        assertThat(response1.getRequestId())
                .isEqualTo(response2.getRequestId())
                .isEqualTo(response3.getRequestId());
    }
}
