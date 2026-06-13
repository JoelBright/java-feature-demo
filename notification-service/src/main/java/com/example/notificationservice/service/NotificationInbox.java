package com.example.notificationservice.service;

import org.springframework.stereotype.Component;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

@Component
public class NotificationInbox {

    private final Deque<String> messages = new ArrayDeque<>();

    public synchronized void add(String message) {
        messages.addFirst(message);
        while (messages.size() > 20) {
            messages.removeLast();
        }
    }

    public synchronized List<String> snapshot() {
        return new ArrayList<>(messages);
    }
}
