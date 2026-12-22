package com.brightideas.credits;

import com.brightideas.credits.CreditsDtos.*;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

/** Everything here needs a signed-in member (SecurityConfig already protects every route that is not public). */
@RestController @RequestMapping("/api/credits")
public class CreditsController {
    private final CreditsService creditsService;
    public CreditsController(CreditsService creditsService) { this.creditsService = creditsService; }

    @GetMapping("/catalog")
    public CatalogResponse catalog() { return creditsService.catalog(); }

    @GetMapping("/summary")
    public SummaryResponse summary(@AuthenticationPrincipal Jwt jwt) { return creditsService.summary(jwt.getSubject()); }

    @PostMapping("/purchase")
    public SummaryResponse purchase(@Valid @RequestBody PurchaseRequest request, @AuthenticationPrincipal Jwt jwt) {
        return creditsService.purchase(jwt.getSubject(), request.packId());
    }

    @PostMapping("/gifts")
    public GiftResponse gift(@Valid @RequestBody GiftRequest request, @AuthenticationPrincipal Jwt jwt) {
        return creditsService.sendGift(jwt.getSubject(), request);
    }

    @GetMapping("/posts/{postId}/gifts")
    public PostGiftsResponse postGifts(@PathVariable String postId, @AuthenticationPrincipal Jwt jwt) {
        return creditsService.postGifts(postId, jwt.getSubject());
    }
}
