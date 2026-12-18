package com.moshiur.tulydigital.shared.notification;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@RestController
public class NotificationController {

    private final ConcurrentMap<String, SseEmitter> emitters = new ConcurrentHashMap<>();

    @GetMapping("/notifications")
    public SseEmitter subscribe(String userId) {
        SseEmitter emitter = new SseEmitter();
        emitters.put(userId, emitter);
        emitter.onCompletion(() -> emitters.remove(userId));
        return emitter;
    }

    public void sendNotification(String userId, String message) {
        SseEmitter emitter = emitters.get(userId);
        if (emitter != null) {
            try {
                emitter.send(message);
            } catch (IOException e) {
                emitters.remove(userId);
            }
        }
    }
}
