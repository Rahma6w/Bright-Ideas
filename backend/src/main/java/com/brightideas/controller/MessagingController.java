package com.brightideas.controller;

import com.brightideas.dto.*;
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
    private final MessagingService messaging;
    public MessagingController(MessagingService messaging) { this.messaging = messaging; }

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
