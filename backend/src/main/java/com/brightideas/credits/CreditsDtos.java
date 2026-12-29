package com.brightideas.credits;

/* Bright Ideas — Module Crédits Sparks & Cadeaux (CreditsDtos) (transactions et catalogue). */
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;
import java.util.Map;

/** Everything that goes in and out of /api/credits, in one place. */
public final class CreditsDtos {
    private CreditsDtos() {}

    // ----- requests -----
    public record PurchaseRequest(@NotBlank String packId) { }

    /** Exactly one of postId / recipientUsername. */
    public record GiftRequest(@NotNull GiftType gift, String postId, String recipientUsername,
                              @Size(max = 140, message = "The note can have at most 140 characters.") String note) { }

    // ----- responses -----
    public record PackInfo(String id, int sparks, int priceMillimes, String tagline) { }
    /** Définition de record GiftInfo. */
    public record GiftInfo(String id, String name, int price, int boostPoints) { }
    /** Définition de record CatalogResponse. */
    public record CatalogResponse(List<PackInfo> packs, List<GiftInfo> gifts) { }

    /**
     * kind: PURCHASE, GIFT_SENT or GIFT_RECEIVED. amount is what it did to MY balance (+ bought, - spent, 0 received).
     * target: "POST" for a gift to an idea, "MEMBER" for a gift to a profile, null for purchases.
     */
    public record TransactionResponse(String id, String kind, int amount, String description, String gift, String target, String postId, Instant createdAt) { }
    /** Définition de record SummaryResponse. */
    public record SummaryResponse(int balance, int freeGiftsLeftToday, List<TransactionResponse> history) { }
    /** postGifts / postBoost: the idea's new totals (null for a gift sent to a member). */
    public record GiftResponse(int balance, int boostPoints, TransactionResponse transaction, Map<String, Integer> postGifts, Long postBoost) { }

    /** What the gift picker on an idea needs: can I afford things, and which free gift did I already use. */
    public record PostGiftsResponse(int balance, boolean freeGiftUsed, int freeGiftsLeftToday, long boostTotal, Map<String, Integer> giftCounts) { }
}
