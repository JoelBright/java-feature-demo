package com.example.notificationservice.controller;

import com.example.common.api.ApiResponse;
import com.example.notificationservice.service.NotificationInbox;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {

    private final NotificationInbox notificationInbox;

    public NotificationController(NotificationInbox notificationInbox) {
        this.notificationInbox = notificationInbox;
    }

    @GetMapping("/health-story")
    public ApiResponse<List<String>> healthStory() {
        return new ApiResponse<>("Notification service flow", List.of(
                "Consumes ORDER_CREATED events from Kafka",
                "Applies retry and dead-letter handling",
                "Stores recent delivery simulations in memory for demo visibility"
        ));
    }

    @GetMapping("/recent")
    public ApiResponse<List<String>> recentNotifications() {
        return new ApiResponse<>("Recent notification simulations", notificationInbox.snapshot());
    }
}
