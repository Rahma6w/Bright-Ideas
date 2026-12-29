package com.brightideas.credits;

/* Bright Ideas — Tests unitaires/intégration JUnit (CreditsServiceTest). */
import com.brightideas.credits.CreditsDtos.*;
import com.brightideas.entity.*;
import com.brightideas.repository.UserRepository;
import com.brightideas.service.BadgeService;
import com.brightideas.service.PostService;
import com.brightideas.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests the Sparks rules without MongoDB and without the rest of the app:
 * the users, the idea and the database are all replaced by fakes.
 */
class CreditsServiceTest {
    private UserService userService;
    private PostService postService;
    private UserRepository userRepository;
    private CreditTransactionRepository transactions;
    private CreditsLedger ledger;
    private BadgeService badgeService;
    private CreditsService service;

    private User me;      // the sender
    private User maya;    // the receiver
    private Post post;    // Maya's published idea

    @BeforeEach
    void setUp() {
        userService = mock(UserService.class);
        postService = mock(PostService.class);
        userRepository = mock(UserRepository.class);
        transactions = mock(CreditTransactionRepository.class);
        ledger = mock(CreditsLedger.class);
        badgeService = mock(BadgeService.class);
        service = new CreditsService(userService, postService, userRepository, transactions, ledger, badgeService);

        me = user("me", "Me Member", "me", AccountStatus.ACTIVE);
        maya = user("maya", "Maya Chen", "mayachen", AccountStatus.ACTIVE);
        post = mock(Post.class);
        when(post.getPostId()).thenReturn("p1");
        when(post.getTitle()).thenReturn("A park bench");
        when(post.getUserId()).thenReturn("maya");
        when(post.getStatus()).thenReturn(PostStatus.ACTIVE);
        when(post.getVisibility()).thenReturn(Visibility.PUBLIC);

        when(userService.getActiveUser("me")).thenReturn(me);
        when(userService.getUser("maya")).thenReturn(maya);
        when(postService.visiblePost("p1", "me")).thenReturn(post);
        when(userRepository.findByUsername("mayachen")).thenReturn(Optional.of(maya));
        when(ledger.balance("me")).thenReturn(1_000);
        when(ledger.debit(eq("me"), anyInt())).thenReturn(true);
        when(userService.summaries(any())).thenReturn(Map.of());
    }

    private static User user(String id, String name, String username, AccountStatus status) {
        User user = mock(User.class);
        when(user.getUserId()).thenReturn(id);
        when(user.getName()).thenReturn(name);
        when(user.getUsername()).thenReturn(username);
        when(user.getStatus()).thenReturn(status);
        return user;
    }

    private static GiftRequest toPost(GiftType gift) { return new GiftRequest(gift, "p1", null, null); }

    private static HttpStatus statusOf(ResponseStatusException e) { return HttpStatus.valueOf(e.getStatusCode().value()); }

    // ----- the catalog -----

    @Test void thereAreFourPacksInRoundNumbersAndOneFreeGift() {
        CatalogResponse catalog = service.catalog();
        assertEquals(List.of(5_000, 10_000, 20_000, 50_000), catalog.packs().stream().map(PackInfo::sparks).toList());
        assertEquals(List.of(4_990, 9_990, 19_990, 49_990), catalog.packs().stream().map(PackInfo::priceMillimes).toList());
        assertEquals(7, catalog.gifts().size());
        assertEquals(1, catalog.gifts().stream().filter(g -> g.price() == 0).count());
        assertTrue(catalog.gifts().stream().allMatch(g -> g.price() <= 10_000));
        assertTrue(catalog.gifts().stream().noneMatch(g -> g.name().equalsIgnoreCase("Spark")));
    }

    // ----- purchase -----

    @Test void purchaseAddsTheSparksOfThePackAndWritesHistory() {
        service.purchase("me", "medium");
        verify(ledger).credit("me", 10_000);
        verify(transactions).save(argThat((CreditTransaction t) -> t.getType() == TransactionType.PURCHASE && t.getSparks() == 10_000));
    }

    @Test void unknownPackIsRefused() {
        ResponseStatusException e = assertThrows(ResponseStatusException.class, () -> service.purchase("me", "gold-mine"));
        assertEquals(HttpStatus.BAD_REQUEST, statusOf(e));
        verify(ledger, never()).credit(anyString(), anyInt());
    }

    // ----- gifts to an idea -----

    @Test void paidGiftCostsSparksAndGivesTheAuthorReputation() {
        GiftResponse result = service.sendGift("me", toPost(GiftType.STAR));
        verify(ledger).debit("me", 2_500);
        verify(ledger).addReputation("maya", 50);
        verify(transactions).insert(argThat((CreditTransaction t) -> t.getPostId().equals("p1") && t.getBoostPoints() == 50));
        assertEquals(50, result.boostPoints());
    }

    @Test void aGiftChecksTheGiftBadgesOfBothMembers() {
        service.sendGift("me", toPost(GiftType.CAMPFIRE));
        verify(badgeService).refresh("me");
        verify(badgeService).refresh("maya");
    }

    @Test void aRefusedGiftChecksNoBadges() {
        when(ledger.debit(eq("me"), anyInt())).thenReturn(false);
        assertThrows(ResponseStatusException.class, () -> service.sendGift("me", toPost(GiftType.GALAXY)));
        verify(badgeService, never()).refresh(anyString());
    }

    @Test void freeGiftCostsNothingButStillCounts() {
        service.sendGift("me", toPost(GiftType.FLICKER));
        verify(ledger, never()).debit(anyString(), anyInt());
        verify(ledger).addReputation("maya", 1);
        verify(transactions).insert(argThat((CreditTransaction t) -> t.getId().equals("free:me:p1")));
    }

    @Test void freeGiftOnlyOncePerIdea() {
        when(transactions.existsById("free:me:p1")).thenReturn(true);
        ResponseStatusException e = assertThrows(ResponseStatusException.class, () -> service.sendGift("me", toPost(GiftType.FLICKER)));
        assertEquals(HttpStatus.CONFLICT, statusOf(e));
        verify(transactions, never()).insert(any(CreditTransaction.class));
        verify(ledger, never()).addReputation(anyString(), anyInt());
    }

    @Test void freeGiftTwiceAtTheSameTimeIsStoppedByTheDatabase() {
        when(transactions.insert(any(CreditTransaction.class))).thenThrow(new DuplicateKeyException("dup"));
        ResponseStatusException e = assertThrows(ResponseStatusException.class, () -> service.sendGift("me", toPost(GiftType.FLICKER)));
        assertEquals(HttpStatus.CONFLICT, statusOf(e));
        verify(ledger, never()).addReputation(anyString(), anyInt());
    }

    @Test void freeGiftsHaveADailyLimit() {
        when(transactions.countByUserIdAndGiftAndCreatedAtAfter(eq("me"), eq(GiftType.FLICKER), any())).thenReturn((long) CreditsService.FREE_GIFTS_PER_DAY);
        ResponseStatusException e = assertThrows(ResponseStatusException.class, () -> service.sendGift("me", toPost(GiftType.FLICKER)));
        assertEquals(HttpStatus.TOO_MANY_REQUESTS, statusOf(e));
    }

    @Test void paidGiftCanBeSentManyTimesAndInSeveralTiers() {
        service.sendGift("me", toPost(GiftType.CAMPFIRE));
        service.sendGift("me", toPost(GiftType.CAMPFIRE));
        service.sendGift("me", toPost(GiftType.AURORA));
        verify(ledger, times(2)).debit("me", 200);
        verify(ledger).debit("me", 1_000);
        verify(transactions, times(3)).insert(any(CreditTransaction.class));
    }

    @Test void notEnoughSparksGives402AndChangesNothing() {
        when(ledger.debit("me", 10_000)).thenReturn(false);
        ResponseStatusException e = assertThrows(ResponseStatusException.class, () -> service.sendGift("me", toPost(GiftType.GALAXY)));
        assertEquals(HttpStatus.PAYMENT_REQUIRED, statusOf(e));
        verify(transactions, never()).insert(any(CreditTransaction.class));
        verify(ledger, never()).addReputation(anyString(), anyInt());
    }

    @Test void cannotGiftYourOwnIdea() {
        when(post.getUserId()).thenReturn("me");
        when(userService.getUser("me")).thenReturn(me);
        ResponseStatusException e = assertThrows(ResponseStatusException.class, () -> service.sendGift("me", toPost(GiftType.STAR)));
        assertEquals(HttpStatus.BAD_REQUEST, statusOf(e));
        verify(ledger, never()).debit(anyString(), anyInt());
    }

    @Test void cannotGiftADraftOrPrivateIdea() {
        when(post.getStatus()).thenReturn(PostStatus.DRAFT);
        ResponseStatusException e = assertThrows(ResponseStatusException.class, () -> service.sendGift("me", toPost(GiftType.STAR)));
        assertEquals(HttpStatus.BAD_REQUEST, statusOf(e));
        verify(ledger, never()).debit(anyString(), anyInt());
    }

    @Test void needsExactlyOneTarget() {
        assertThrows(ResponseStatusException.class, () -> service.sendGift("me", new GiftRequest(GiftType.STAR, null, null, null)));
        assertThrows(ResponseStatusException.class, () -> service.sendGift("me", new GiftRequest(GiftType.STAR, "p1", "mayachen", null)));
    }

    // ----- gifts to a member -----

    @Test void memberGiftGivesReputationButHasNoIdea() {
        service.sendGift("me", new GiftRequest(GiftType.SUNRISE, null, "@MayaChen", "Thank you!"));
        verify(ledger).debit("me", 500);
        verify(ledger).addReputation("maya", 10);
        verify(transactions).insert(argThat((CreditTransaction t) -> t.getPostId() == null && t.getRecipientId().equals("maya") && "Thank you!".equals(t.getNote())));
    }

    @Test void unknownUsernameIs404() {
        ResponseStatusException e = assertThrows(ResponseStatusException.class,
            () -> service.sendGift("me", new GiftRequest(GiftType.STAR, null, "nobody", null)));
        assertEquals(HttpStatus.NOT_FOUND, statusOf(e));
    }

    @Test void inactiveMemberCannotReceive() {
        User banned = user("ban", "Banned", "banned", AccountStatus.SUSPENDED);
        when(userRepository.findByUsername("banned")).thenReturn(Optional.of(banned));
        ResponseStatusException e = assertThrows(ResponseStatusException.class,
            () -> service.sendGift("me", new GiftRequest(GiftType.STAR, null, "banned", null)));
        assertEquals(HttpStatus.BAD_REQUEST, statusOf(e));
    }

    @Test void freeMemberGiftIsOncePerMember() {
        when(transactions.existsById("free:me:member-maya")).thenReturn(true);
        ResponseStatusException e = assertThrows(ResponseStatusException.class,
            () -> service.sendGift("me", new GiftRequest(GiftType.FLICKER, null, "mayachen", null)));
        assertEquals(HttpStatus.CONFLICT, statusOf(e));
    }

    // ----- the picker on an idea -----

    @Test void pickerShowsBalanceBoostAndWhetherTheFreeGiftIsUsed() {
        CreditTransaction a = CreditTransaction.gift("x", GiftType.STAR, "p1", "Title", "maya", null);
        CreditTransaction b = CreditTransaction.gift("y", GiftType.STAR, "p1", "Title", "maya", null);
        CreditTransaction c = CreditTransaction.gift("z", GiftType.FLICKER, "p1", "Title", "maya", null);
        when(transactions.findByPostId("p1")).thenReturn(List.of(a, b, c));
        when(transactions.existsById("free:me:p1")).thenReturn(true);
        PostGiftsResponse picker = service.postGifts("p1", "me");
        assertEquals(1_000, picker.balance());
        assertTrue(picker.freeGiftUsed());
        assertEquals(101, picker.boostTotal());
        assertEquals(2, picker.giftCounts().get("STAR"));
    }

    @Test void giftPricesAndBoostsFollowTheRuleOfThumb() {
        for (GiftType gift : GiftType.values()) {
            int expected = gift.isFree() ? 1 : gift.price() / 50;
            assertEquals(expected, gift.boostPoints(), gift.name());
        }
    }

    // ----- history wording: an idea and a profile are different -----

    @Test void historyNamesTheIdeaForPostGiftsAndOnlyThePersonForProfileGifts() {
        CreditTransaction toPost = CreditTransaction.gift("me", GiftType.STAR, "p1", "A park bench", "maya", null);
        CreditTransaction toMember = CreditTransaction.gift("me", GiftType.AURORA, null, null, "maya", null);
        CreditTransaction received = CreditTransaction.gift("sam", GiftType.CAMPFIRE, "p9", "My idea", "me", null);
        when(transactions.findTop50ByUserIdOrRecipientIdOrderByCreatedAtDesc("me", "me")).thenReturn(List.of(toPost, toMember, received));
        com.brightideas.dto.UserSummary mayaSummary = new com.brightideas.dto.UserSummary("maya", "Maya Chen", "mayachen", null, "", 0);
        com.brightideas.dto.UserSummary samSummary = new com.brightideas.dto.UserSummary("sam", "Sam Rivera", "samrivera", null, "", 0);
        when(userService.summaries(any())).thenReturn(Map.of("maya", mayaSummary, "sam", samSummary, "me", new com.brightideas.dto.UserSummary("me", "Me Member", "me", null, "", 0)));

        List<TransactionResponse> history = service.summary("me").history();
        assertEquals("Star sent to Maya Chen's idea “A park bench”", history.get(0).description());
        assertEquals("POST", history.get(0).target());
        assertEquals("Aurora sent to Maya Chen", history.get(1).description());
        assertEquals("MEMBER", history.get(1).target());
        assertEquals("Campfire received from Sam Rivera on “My idea”", history.get(2).description());
        assertEquals(0, history.get(2).amount());
    }

    @Test void sendingToAnIdeaAnswersWithTheIdeasNewTotals() {
        CreditTransaction a = CreditTransaction.gift("x", GiftType.STAR, "p1", "A park bench", "maya", null);
        when(transactions.findByPostId("p1")).thenReturn(List.of(a));
        GiftResponse result = service.sendGift("me", toPost(GiftType.STAR));
        assertEquals(50L, result.postBoost());
        assertEquals(1, result.postGifts().get("STAR"));
        GiftResponse toMember = service.sendGift("me", new GiftRequest(GiftType.STAR, null, "mayachen", null));
        assertNull(toMember.postGifts());
    }
}
