package com.brightideas.credits;

/* Bright Ideas — Module Crédits Sparks & Cadeaux (CreditsController) (transactions et catalogue). */
import com.brightideas.credits.CreditsDtos.*;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

/** Everything here needs a signed-in member (SecurityConfig already protects every route that is not public). */
@RestController @RequestMapping("/api/credits")
/** Définition de class CreditsController. */
public class CreditsController {
    private final CreditsService creditsService;
    public CreditsController(CreditsService creditsService) { this.creditsService = creditsService; }

    /** Endpoint HTTP (@GetMapping) traitant cette requête REST. */
    @GetMapping("/catalog")
    public CatalogResponse catalog() { return creditsService.catalog(); }

    /** Endpoint HTTP (@GetMapping) traitant cette requête REST. */
    @GetMapping("/summary")
    public SummaryResponse summary(@AuthenticationPrincipal Jwt jwt) { return creditsService.summary(jwt.getSubject()); }

    /** Endpoint HTTP (@PostMapping) traitant cette requête REST. */
    @PostMapping("/purchase")
    /** Méthode purchase : exécute cette opération métier. */
    public SummaryResponse purchase(@Valid @RequestBody PurchaseRequest request, @AuthenticationPrincipal Jwt jwt) {
        return creditsService.purchase(jwt.getSubject(), request.packId());
    }

    /** Endpoint HTTP (@PostMapping) traitant cette requête REST. */
    @PostMapping("/gifts")
    /** Méthode gift : exécute cette opération métier. */
    public GiftResponse gift(@Valid @RequestBody GiftRequest request, @AuthenticationPrincipal Jwt jwt) {
        return creditsService.sendGift(jwt.getSubject(), request);
    }

    /** Endpoint HTTP (@GetMapping) traitant cette requête REST. */
    @GetMapping("/posts/{postId}/gifts")
    /** Méthode postGifts : exécute cette opération métier. */
    public PostGiftsResponse postGifts(@PathVariable String postId, @AuthenticationPrincipal Jwt jwt) {
        return creditsService.postGifts(postId, jwt.getSubject());
    }
}
