package com.brightideas.controller;

import com.brightideas.dto.*;
import com.brightideas.service.MessageStream;
import com.brightideas.service.MessagingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.List;

import static com.brightideas.controller.CurrentUser.userId;

/** Everything here needs a signed-in member (SecurityConfig: anyRequest().authenticated()). */
@RestController @RequestMapping("/api/conversations")
public class MessagingController {
    private final MessagingService messaging; private final MessageStream stream;
    public MessagingController(MessagingService messaging, MessageStream stream) { this.messaging = messaging; this.stream = stream; }

    /** Real-time channel (Server-Sent Events): new messages for the signed-in member are pushed here as they happen. */
    @GetMapping(value = "/stream", produces = org.springframework.http.MediaType.TEXT_EVENT_STREAM_VALUE)
    public org.springframework.web.servlet.mvc.method.annotation.SseEmitter stream(@AuthenticationPrincipal Jwt jwt) { return stream.subscribe(userId(jwt)); }

    @PostMapping("/groups") @ResponseStatus(HttpStatus.CREATED)
    public ConversationResponse createGroup(@Valid @RequestBody GroupRequest request, @AuthenticationPrincipal Jwt jwt) { return messaging.createGroup(userId(jwt), request); }

    @GetMapping
    public List<ConversationResponse> inbox(@AuthenticationPrincipal Jwt jwt) { return messaging.inbox(userId(jwt)); }

    @PostMapping
    public ConversationResponse open(@Valid @RequestBody ConversationRequest request, @AuthenticationPrincipal Jwt jwt) { return messaging.open(userId(jwt), request.userId()); }

    @GetMapping("/unread-count")
    public UnreadCountResponse unread(@AuthenticationPrincipal Jwt jwt) { return new UnreadCountResponse(messaging.unreadTotal(userId(jwt))); }

    @GetMapping("/contacts")
    public List<UserSummary> contacts(@RequestParam(required = false) String search, @AuthenticationPrincipal Jwt jwt) { return messaging.contacts(userId(jwt), search); }

    @GetMapping("/{conversationId}/messages")
    public List<MessageItem> messages(@PathVariable String conversationId, @RequestParam(required = false) Instant since,
                                      @RequestParam(required = false) Instant before, @RequestParam(required = false) Integer limit,
                                      @AuthenticationPrincipal Jwt jwt) {
        return messaging.messages(conversationId, userId(jwt), since, before, limit);
    }

    @PostMapping("/{conversationId}/messages") @ResponseStatus(HttpStatus.CREATED)
    public MessageItem send(@PathVariable String conversationId, @Valid @RequestBody MessageRequest request, @AuthenticationPrincipal Jwt jwt) {
        return messaging.send(conversationId, userId(jwt), request.body());
    }

    @PostMapping("/{conversationId}/read") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void markRead(@PathVariable String conversationId, @AuthenticationPrincipal Jwt jwt) { messaging.markRead(conversationId, userId(jwt)); }
}
