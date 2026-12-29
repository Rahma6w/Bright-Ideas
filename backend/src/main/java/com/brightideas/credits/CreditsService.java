package com.brightideas.credits;

/* Bright Ideas — Module Crédits Sparks & Cadeaux (CreditsService) (transactions et catalogue). */
import com.brightideas.credits.CreditsDtos.*;
import com.brightideas.entity.*;
import com.brightideas.repository.UserRepository;
import com.brightideas.service.BadgeService;
import com.brightideas.service.PostService;
import com.brightideas.service.UserService;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

/**
 * Sparks: the pretend currency of Bright Ideas.
 *  - A purchase just adds Sparks (demo only, no payment).
 *  - A gift costs Sparks, gives the receiver reputation, and (on an idea) boosts it in the feed.
 *  - There is exactly one free gift (Flicker): once per idea per member, and at most FREE_GIFTS_PER_DAY a day.
 *  - Paid gifts can be sent as often as you can afford them.
 */
@Service
/** Définition de class CreditsService. */
public class CreditsService {
    public static final int FREE_GIFTS_PER_DAY = 5;

    private final UserService userService;
    private final PostService postService;
    private final UserRepository userRepository;
    private final CreditTransactionRepository transactions;
    private final CreditsLedger ledger;
    private final BadgeService badgeService;

    @org.springframework.beans.factory.annotation.Autowired(required = false) private com.brightideas.service.NotificationService notifications;
    public CreditsService(UserService userService, PostService postService, UserRepository userRepository,
                          CreditTransactionRepository transactions, CreditsLedger ledger, BadgeService badgeService) {
        this.userService = userService; this.postService = postService; this.userRepository = userRepository;
        this.transactions = transactions; this.ledger = ledger; this.badgeService = badgeService;
    }

    /** Méthode catalog : exécute cette opération métier. */
    public CatalogResponse catalog() {
        return new CatalogResponse(
            SparkPack.ALL.stream().map(p -> new PackInfo(p.id(), p.sparks(), p.priceMillimes(), p.tagline())).toList(),
            Arrays.stream(GiftType.values()).map(g -> new GiftInfo(g.name(), g.label(), g.price(), g.boostPoints())).toList());
    }

    /** Méthode summary : exécute cette opération métier. */
    public SummaryResponse summary(String userId) {
        userService.getActiveUser(userId);
        return new SummaryResponse(ledger.balance(userId), freeGiftsLeftToday(userId), history(userId));
    }

    /** Demo purchase: no payment is collected. */
    public SummaryResponse purchase(String userId, String packId) {
        userService.getActiveUser(userId);
        SparkPack pack = SparkPack.find(packId).orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown pack."));
        ledger.credit(userId, pack.sparks());
        transactions.save(CreditTransaction.purchase(userId, pack));
        return summary(userId);
    }

    /** Méthode sendGift : exécute cette opération métier. */
    public GiftResponse sendGift(String senderId, GiftRequest request) {
        User sender = userService.getActiveUser(senderId);
        boolean toPost = request.postId() != null && !request.postId().isBlank();
        boolean toMember = request.recipientUsername() != null && !request.recipientUsername().isBlank();
        if (toPost == toMember) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose an idea or a member to send the gift to.");

        String postId = null;
        String postTitle = null;
        User recipient;
        if (toPost) {
            Post post = postService.visiblePost(request.postId(), senderId);
            if (post.getStatus() != PostStatus.ACTIVE || post.getVisibility() != Visibility.PUBLIC)
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Gifts can only be sent to published public ideas.");
            postId = post.getPostId();
            postTitle = post.getTitle();
            recipient = userService.getUser(post.getUserId());
        } else {
            String username = request.recipientUsername().trim().replaceFirst("^@", "").toLowerCase(Locale.ROOT);
            recipient = userRepository.findByUsername(username).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No member with that username."));
        }
        if (recipient.getUserId().equals(sender.getUserId())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "You can't send a gift to yourself.");
        if (recipient.getStatus() != AccountStatus.ACTIVE) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This member can't receive gifts right now.");

        GiftType gift = request.gift();
        String note = request.note() == null || request.note().isBlank() ? null : request.note().trim();
        CreditTransaction transaction = CreditTransaction.gift(senderId, gift, postId, postTitle, recipient.getUserId(), note);

        if (gift.isFree()) {
            checkFreeGift(senderId, transaction.getId());
        } else if (!ledger.debit(senderId, gift.price())) {
            // 402: the app opens the shop.
            throw new ResponseStatusException(HttpStatus.PAYMENT_REQUIRED, "You need " + gift.price() + " Sparks for this gift.");
        }
        try {
            transactions.insert(transaction);
        } catch (DuplicateKeyException duplicate) {
            // Two clicks at the same time on the free gift: the second one lands here.
            throw new ResponseStatusException(HttpStatus.CONFLICT, "You already sent the free gift here.");
        }
        ledger.addReputation(recipient.getUserId(), gift.boostPoints());
        if (notifications != null)
            notifications.notify(recipient.getUserId(), senderId, "GIFT", "sent you a " + gift.label() + (postTitle != null ? " on “" + postTitle + "”" : ""), postId);
        // Gift badges: one for the sender, one for the receiver.
        badgeService.refresh(senderId);
        badgeService.refresh(recipient.getUserId());
        Map<String, Integer> postGifts = null;
        Long postBoost = null;
        if (postId != null) {
            PostTotals totals = totalsOf(postId);
            postGifts = totals.counts(); postBoost = totals.boost();
        }
        return new GiftResponse(ledger.balance(senderId), gift.boostPoints(), toResponse(transaction, senderId, nameOf(recipient)), postGifts, postBoost);
    }

    /** For the gift picker on an idea. */
    public PostGiftsResponse postGifts(String postId, String userId) {
        userService.getActiveUser(userId);
        Post post = postService.visiblePost(postId, userId);
        PostTotals totals = totalsOf(post.getPostId());
        Map<String, Integer> counts = totals.counts();
        long boostTotal = totals.boost();
        boolean freeUsed = transactions.existsById(CreditTransaction.freeGiftId(userId, post.getPostId()));
        return new PostGiftsResponse(ledger.balance(userId), freeUsed, freeGiftsLeftToday(userId), boostTotal, counts);
    }

    // ----- helpers -----

    /** Définition de record PostTotals. */
    private record PostTotals(Map<String, Integer> counts, long boost) { }

    /** All the gifts one idea received: how many of each kind, and their boost points together. */
    private PostTotals totalsOf(String postId) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        long boost = 0;
        for (CreditTransaction t : transactions.findByPostId(postId)) {
            counts.merge(t.getGift().name(), 1, Integer::sum);
            boost += t.getBoostPoints();
        }
        return new PostTotals(counts, boost);
    }

    /** Méthode checkFreeGift : exécute cette opération métier. */
    private void checkFreeGift(String userId, String freeGiftId) {
        if (transactions.existsById(freeGiftId)) throw new ResponseStatusException(HttpStatus.CONFLICT, "You already sent the free gift here.");
        if (freeGiftsLeftToday(userId) <= 0)
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "You used your " + FREE_GIFTS_PER_DAY + " free gifts for today. Come back tomorrow!");
    }

    int freeGiftsLeftToday(String userId) {
        LocalDateTime startOfDay = LocalDate.now(ZoneId.systemDefault()).atStartOfDay();
        long used = transactions.countByUserIdAndGiftAndCreatedAtAfter(userId, GiftType.FLICKER, startOfDay);
        return (int) Math.max(0, FREE_GIFTS_PER_DAY - used);
    }

    /** Méthode history : exécute cette opération métier. */
    private List<TransactionResponse> history(String userId) {
        List<CreditTransaction> rows = transactions.findTop50ByUserIdOrRecipientIdOrderByCreatedAtDesc(userId, userId);
        Set<String> otherIds = new HashSet<>();
        rows.forEach(t -> { otherIds.add(t.getUserId()); if (t.getRecipientId() != null) otherIds.add(t.getRecipientId()); });
        Map<String, String> names = new HashMap<>();
        userService.summaries(otherIds).forEach((id, summary) -> names.put(id, summary.name()));
        return rows.stream().map(t -> toResponse(t, userId, names.getOrDefault(t.getUserId().equals(userId) ? t.getRecipientId() : t.getUserId(), "a member"))).toList();
    }

    /** otherName = the person on the other side of the gift. */
    private TransactionResponse toResponse(CreditTransaction t, String viewerId, String otherName) {
        Instant created = t.getCreatedAt().atZone(ZoneId.systemDefault()).toInstant();
        if (t.getType() == TransactionType.PURCHASE)
            return new TransactionResponse(t.getId(), "PURCHASE", t.getSparks(), "Demo Sparks added", null, null, null, created);
        String name = t.getGift().label();
        boolean toPost = t.getPostId() != null;
        String target = toPost ? "POST" : "MEMBER";
        if (t.getUserId().equals(viewerId)) {
            // "Star sent to Maya's idea “Title”"  /  "Star sent to Maya"
            String where = toPost ? otherName + "'s idea “" + shortTitle(t.getPostTitle()) + "”" : otherName;
            return new TransactionResponse(t.getId(), "GIFT_SENT", -t.getSparks(), name + " sent to " + where, t.getGift().name(), target, t.getPostId(), created);
        }
        // "Star received from Sam on “Title”"  /  "Star received from Sam"
        String on = toPost ? " on “" + shortTitle(t.getPostTitle()) + "”" : "";
        return new TransactionResponse(t.getId(), "GIFT_RECEIVED", 0, name + " received from " + otherName + on, t.getGift().name(), target, t.getPostId(), created);
    }

    private String nameOf(User user) { return user.getName(); }

    /** Méthode shortTitle : exécute cette opération métier. */
    private static String shortTitle(String title) {
        if (title == null) return "an idea";
        return title.length() <= 40 ? title : title.substring(0, 39).trim() + "…";
    }
}
