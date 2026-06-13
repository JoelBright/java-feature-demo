package com.example.orderservice.controller;

import com.example.common.api.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/resilience")
public class ResilienceDemoController {

    @GetMapping("/scenarios")
    public ApiResponse<List<String>> scenarios() {
        return new ApiResponse<>("Resilience demo scenarios", List.of(
                "Use customerId=flaky-pay-demo to trigger payment retries before success",
                "Use customerId=fail-pay-demo to trigger repeated payment failures and open the circuit breaker",
                "Stop Kafka temporarily to watch outbox publish retries and FAILED rows"
        ));
    }
}
