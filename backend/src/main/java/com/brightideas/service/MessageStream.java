package com.brightideas.service;

/* Bright Ideas — Service métier (MessageStream) implémentant les règles applicatives et validations. */
import com.brightideas.dto.MessageItem;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import java.io.IOException;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Real-time delivery with Server-Sent Events: each open browser tab keeps one connection to the server, and every new
 * message is pushed to the members of its conversation straight away (no waiting for the next refresh).
 */
@Component
/** Définition de class MessageStream. */
public class MessageStream {
    private final Map<String, List<SseEmitter>> connections = new ConcurrentHashMap<>();

    /** Opens a stream for one member. The connection stays open until the tab closes or the network drops. */
    public SseEmitter subscribe(String userId) {
        SseEmitter emitter = new SseEmitter(0L); // 0 = no timeout
        List<SseEmitter> mine = connections.computeIfAbsent(userId, id -> new CopyOnWriteArrayList<>());
        mine.add(emitter);
        Runnable remove = () -> mine.remove(emitter);
        emitter.onCompletion(remove);
        emitter.onTimeout(remove);
        emitter.onError(error -> remove.run());
        try {
            emitter.send(SseEmitter.event().name("ready").data("ok"));
        } catch (IOException ex) {
            remove.run();
        }
        return emitter;
    }

    /** Sends a new message to every connected tab of the given members (the sender's other tabs included). */
    public void publish(Collection<String> memberIds, MessageItem message) {
        for (String memberId : memberIds) {
            for (SseEmitter emitter : connections.getOrDefault(memberId, List.of())) {
                try {
                    emitter.send(SseEmitter.event().name("message").data(message));
                } catch (IOException | IllegalStateException ex) {
                    connections.get(memberId).remove(emitter);
                }
            }
        }
    }

    /** Pushes any named event (for example a notification) to every open tab of one member. */
    public void publishEvent(String memberId, String eventName, Object data) {
        for (SseEmitter emitter : connections.getOrDefault(memberId, List.of())) {
            try {
                emitter.send(SseEmitter.event().name(eventName).data(data));
            } catch (IOException | IllegalStateException ex) {
                connections.get(memberId).remove(emitter);
            }
        }
    }

    /** Keeps idle connections from being closed by proxies. */
    @org.springframework.scheduling.annotation.Scheduled(fixedRate = 25000)
    /** Méthode heartbeat : exécute cette opération métier. */
    public void heartbeat() {
        connections.forEach((memberId, emitters) -> emitters.forEach(emitter -> {
            try {
                emitter.send(SseEmitter.event().comment("ping"));
            } catch (IOException | IllegalStateException ex) {
                emitters.remove(emitter);
            }
        }));
    }
}
