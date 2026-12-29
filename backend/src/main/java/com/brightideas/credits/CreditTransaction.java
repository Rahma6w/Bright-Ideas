package com.brightideas.credits;

/* Bright Ideas — Module Crédits Sparks & Cadeaux (CreditTransaction) (transactions et catalogue). */
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

/** One line of the Sparks history: a (pretend) purchase or a gift. userId is the person who paid. */
@Document("credit_transactions")
/** Définition de class CreditTransaction. */
public class CreditTransaction {
    @Id private String id;
    @Indexed private String userId;
    private TransactionType type;
    private int sparks;                 // what it cost, or what was bought (always positive)
    private String packId;              // purchases only
    private GiftType gift;              // gifts only
    @Indexed private String postId;     // gift to a post, otherwise null
    @Indexed private String recipientId; // the member who received the gift
    private int boostPoints;
    private String note;
    private String postTitle;           // the idea's title when the gift was sent (kept even if it is renamed or deleted)
    private LocalDateTime createdAt = LocalDateTime.now();

    protected CreditTransaction() {}

    /** Méthode purchase : exécute cette opération métier. */
    public static CreditTransaction purchase(String userId, SparkPack pack) {
        CreditTransaction t = new CreditTransaction();
        t.userId = userId; t.type = TransactionType.PURCHASE; t.sparks = pack.sparks(); t.packId = pack.id();
        return t;
    }

    /** A gift. The free gift gets a fixed id (sender + target) so the database itself refuses a second one. */
    public static CreditTransaction gift(String userId, GiftType gift, String postId, String postTitle, String recipientId, String note) {
        CreditTransaction t = new CreditTransaction();
        t.userId = userId; t.type = postId != null ? TransactionType.GIFT_POST : TransactionType.GIFT_MEMBER;
        t.sparks = gift.price(); t.gift = gift; t.postId = postId; t.postTitle = postTitle; t.recipientId = recipientId;
        t.boostPoints = gift.boostPoints(); t.note = note;
        if (gift.isFree()) t.id = freeGiftId(userId, postId != null ? postId : "member-" + recipientId);
        return t;
    }

    public static String freeGiftId(String userId, String target) { return "free:" + userId + ":" + target; }

    public String getId() { return id; }
    public String getUserId() { return userId; }
    public TransactionType getType() { return type; }
    public int getSparks() { return sparks; }
    public String getPackId() { return packId; }
    public GiftType getGift() { return gift; }
    public String getPostId() { return postId; }
    public String getRecipientId() { return recipientId; }
    public int getBoostPoints() { return boostPoints; }
    public String getNote() { return note; }
    public String getPostTitle() { return postTitle; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
