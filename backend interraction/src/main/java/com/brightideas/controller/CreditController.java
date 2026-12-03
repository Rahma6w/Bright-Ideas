package com.brightideas.controller;

import com.brightideas.dto.CreditPackResponse;
import com.brightideas.dto.CreditSummaryResponse;
import com.brightideas.dto.PaymentResponse;
import com.brightideas.dto.PurchaseRequest;
import com.brightideas.dto.SparkRequest;
import com.brightideas.dto.SparkResponse;
import com.brightideas.security.AuthenticatedUser;
import com.brightideas.service.CreditService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CreditController {

    private final CreditService creditService;

    public CreditController(CreditService creditService) {
        this.creditService = creditService;
    }

    /** Credits page: balance and latest transactions. */
    @GetMapping("/api/credits")
    public CreditSummaryResponse summary(@AuthenticationPrincipal AuthenticatedUser user) {
        return creditService.summary(user.id());
    }

    @GetMapping("/api/credits/packs")
    public List<CreditPackResponse> packs() {
        return creditService.packs();
    }

    @GetMapping("/api/credits/payments")
    public List<PaymentResponse> payments(@AuthenticationPrincipal AuthenticatedUser user) {
        return creditService.payments(user.id());
    }

    /** Buy credits. "status" tells whether the payment is already confirmed or still pending. */
    @PostMapping("/api/credits/purchase")
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentResponse purchase(
            @Valid @RequestBody PurchaseRequest request, @AuthenticationPrincipal AuthenticatedUser user) {
        return creditService.purchase(user.id(), request.packId());
    }

    /** "Give a spark": credits go from the signed-in user to the idea's author. */
    @PostMapping("/api/ideas/{ideaId}/spark")
    public SparkResponse spark(
            @PathVariable String ideaId,
            @Valid @RequestBody SparkRequest request,
            @AuthenticationPrincipal AuthenticatedUser user) {
        return creditService.sendSpark(user.id(), ideaId, request.amount());
    }
}
