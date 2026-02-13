package com.sugarfit.starter.controller;

import com.sugarfit.starter.model.ExampleRequest;
import com.sugarfit.starter.model.ExampleResponse;
import com.sugarfit.starter.service.ExampleService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ExampleController {

    private final ExampleService exampleService;

    public ExampleController(ExampleService exampleService) {
        this.exampleService = exampleService;
    }

    @PostMapping("/example")
    public ResponseEntity<ExampleResponse> processExample(@Valid @RequestBody ExampleRequest request) {
        ExampleResponse response = exampleService.process(request);
        return ResponseEntity.ok(response);
    }
}
