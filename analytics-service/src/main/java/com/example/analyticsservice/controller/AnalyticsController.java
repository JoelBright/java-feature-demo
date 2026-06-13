package com.example.analyticsservice.controller;

import com.example.analyticsservice.service.AnalyticsProjection;
import com.example.common.api.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/analytics")
public class AnalyticsController {

    private final AnalyticsProjection analyticsProjection;

    public AnalyticsController(AnalyticsProjection analyticsProjection) {
        this.analyticsProjection = analyticsProjection;
    }

    @GetMapping("/summary")
    public ApiResponse<Map<String, Object>> summary() {
        return new ApiResponse<>("Analytics summary", analyticsProjection.summary());
    }
}
