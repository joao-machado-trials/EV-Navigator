package com.chargehub.notification.controller;

import com.chargehub.notification.model.Notification;
import com.chargehub.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationRepository repository;

    @GetMapping("/user/{userId}")
    public List<Notification> findByUser(@PathVariable String userId) {
        return repository.findByUserId(userId);
    }
}
